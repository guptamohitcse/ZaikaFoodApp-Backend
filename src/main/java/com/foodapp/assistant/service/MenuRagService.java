package com.foodapp.assistant.service;

import com.foodapp.assistant.dto.AssistantSourceDto;
import com.foodapp.product.entity.Product;
import com.foodapp.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class MenuRagService {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("[a-z0-9]+");
    private static final Pattern PRICE_LIMIT_PATTERN = Pattern.compile("(?:under|below|less than|within|max|rs\\.?|₹)\\s*(\\d{2,4})");
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "is", "are", "was", "were", "in", "on", "at", "for", "to", "of",
            "and", "or", "with", "me", "my", "i", "you", "your", "can", "do", "does", "what",
            "which", "show", "give", "find", "recommend", "best", "good", "please", "want", "need", "have"
    );

    private final ProductRepository productRepository;

    public MenuRagService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private record KnowledgeDoc(
            Long id,
            String type,
            String title,
            String category,
            BigDecimal price,
            Boolean veg,
            Boolean inStock,
            String text,
            Map<String, Integer> termFreq
    ) {}

    @Transactional(readOnly = true)
    public List<AssistantSourceDto> retrieveRelevantContext(String query, int topK) {
        String normalizedQuery = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        List<String> queryTokens = tokenize(normalizedQuery);

        List<KnowledgeDoc> corpus = buildCorpus();
        if (corpus.isEmpty()) {
            return List.of();
        }

        // Compute inverse document frequency (IDF) across corpus
        Map<String, Integer> docFreq = new HashMap<>();
        for (KnowledgeDoc doc : corpus) {
            for (String term : doc.termFreq().keySet()) {
                docFreq.merge(term, 1, Integer::sum);
            }
        }

        int nDocs = corpus.size();
        Map<String, Double> queryVec = toTfIdfVector(countTerms(queryTokens), docFreq, nDocs);

        boolean wantsVeg = normalizedQuery.contains("veg") && !normalizedQuery.contains("non-veg") && !normalizedQuery.contains("non veg");
        boolean wantsNonVeg = normalizedQuery.contains("non-veg") || normalizedQuery.contains("non veg")
                || normalizedQuery.contains("chicken") || normalizedQuery.contains("mutton")
                || normalizedQuery.contains("fish") || normalizedQuery.contains("prawn") || normalizedQuery.contains("egg");
        BigDecimal maxPrice = extractMaxPrice(normalizedQuery);

        List<AssistantSourceDto> scored = new ArrayList<>();
        for (KnowledgeDoc doc : corpus) {
            Map<String, Double> docVec = toTfIdfVector(doc.termFreq(), docFreq, nDocs);
            double sim = cosineSimilarity(queryVec, docVec);

            // Domain-aware boosting for food RAG accuracy
            String lowerTitle = doc.title().toLowerCase(Locale.ROOT);
            String lowerCat = doc.category().toLowerCase(Locale.ROOT);
            for (String token : queryTokens) {
                if (lowerTitle.contains(token)) sim += 0.35;
                if (lowerCat.contains(token)) sim += 0.25;
            }

            if (wantsVeg && Boolean.TRUE.equals(doc.veg())) sim += 0.22;
            if (wantsVeg && Boolean.FALSE.equals(doc.veg())) sim -= 0.25;
            if (wantsNonVeg && Boolean.FALSE.equals(doc.veg())) sim += 0.22;

            if (maxPrice != null && doc.price() != null) {
                if (doc.price().compareTo(maxPrice) <= 0) {
                    sim += 0.30;
                } else {
                    sim -= 0.30;
                }
            }

            if (sim > 0.05) {
                scored.add(new AssistantSourceDto(
                        doc.id(),
                        doc.type(),
                        doc.title(),
                        doc.category(),
                        doc.price(),
                        doc.veg(),
                        doc.inStock(),
                        doc.text(),
                        Math.round(sim * 1000.0) / 1000.0
                ));
            }
        }

        scored.sort(Comparator.comparingDouble(AssistantSourceDto::getScore).reversed());

        // Fallback to top active items if query was very generic (e.g., "hi" or "menu")
        if (scored.isEmpty()) {
            return corpus.stream()
                    .limit(topK)
                    .map(d -> new AssistantSourceDto(
                            d.id(), d.type(), d.title(), d.category(),
                            d.price(), d.veg(), d.inStock(), d.text(), 0.1
                    ))
                    .collect(Collectors.toList());
        }

        return scored.stream().limit(topK).collect(Collectors.toList());
    }

    private List<KnowledgeDoc> buildCorpus() {
        List<KnowledgeDoc> docs = new ArrayList<>();

        // 1. Live menu items from MySQL
        List<Product> products = productRepository.findByActiveTrue();
        for (Product p : products) {
            String catName = p.getCategory() != null ? p.getCategory().getName() : "Menu";
            String diet = Boolean.TRUE.equals(p.getVeg()) ? "Vegetarian (Veg)" : "Non-Vegetarian (Non-Veg)";
            String stockNote = (p.getStock() != null && p.getStock() > 0) ? "Available in stock" : "Currently out of stock";
            String text = String.format(
                    "%s (%s) — Category: %s | Price: ₹%s | %s | %s. %s",
                    p.getName(), diet, catName, p.getPrice(), stockNote, catName,
                    p.getDescription() != null ? p.getDescription() : ""
            );
            docs.add(new KnowledgeDoc(
                    p.getId(),
                    "MENU_ITEM",
                    p.getName(),
                    catName,
                    p.getPrice(),
                    p.getVeg(),
                    p.getStock() != null && p.getStock() > 0,
                    text,
                    countTerms(tokenize(text))
            ));
        }

        // 2. Restaurant policy & operations knowledge chunks
        List<String[]> policies = List.of(
                new String[]{
                        "Delivery & Express SLA",
                        "Delivery Policy",
                        "Zaika Foods delivers piping hot food in 30 minutes on average. Free delivery is available on orders above ₹499."
                },
                new String[]{
                        "Live Order & Kitchen Tracking",
                        "Order Tracking",
                        "Orders move through live stages: COOKING -> READY (updated by our cook dashboard in real time) -> OUT_FOR_DELIVERY -> DELIVERED with email notifications."
                },
                new String[]{
                        "Payment & Checkout Options",
                        "Payments",
                        "Customers can pay online via Razorpay (UPI, cards, netbanking) or Cash on Delivery, and apply active discount coupons at checkout."
                },
                new String[]{
                        "Support & Contact",
                        "Customer Care",
                        "For order assistance or feedback, reach Zaika Foods support at zaikafoods.support@gmail.com or rate dishes directly in your Orders page."
                }
        );

        long policyId = -1;
        for (String[] pol : policies) {
            String text = pol[0] + " (" + pol[1] + "): " + pol[2];
            docs.add(new KnowledgeDoc(
                    policyId--,
                    "POLICY",
                    pol[0],
                    pol[1],
                    null,
                    null,
                    true,
                    text,
                    countTerms(tokenize(text))
            ));
        }

        return docs;
    }

    private BigDecimal extractMaxPrice(String q) {
        Matcher m = PRICE_LIMIT_PATTERN.matcher(q);
        if (m.find()) {
            try {
                return new BigDecimal(m.group(1));
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null) return tokens;
        Matcher m = TOKEN_PATTERN.matcher(text.toLowerCase(Locale.ROOT));
        while (m.find()) {
            String t = m.group();
            if (t.length() > 1 && !STOP_WORDS.contains(t)) {
                tokens.add(t);
            }
        }
        return tokens;
    }

    private Map<String, Integer> countTerms(List<String> tokens) {
        Map<String, Integer> freq = new HashMap<>();
        for (String t : tokens) {
            freq.merge(t, 1, Integer::sum);
        }
        return freq;
    }

    private Map<String, Double> toTfIdfVector(Map<String, Integer> tf, Map<String, Integer> docFreq, int nDocs) {
        Map<String, Double> vec = new HashMap<>();
        int totalTerms = tf.values().stream().mapToInt(Integer::intValue).sum();
        if (totalTerms == 0) return vec;
        for (Map.Entry<String, Integer> entry : tf.entrySet()) {
            double termFreqWeight = (double) entry.getValue() / totalTerms;
            int df = docFreq.getOrDefault(entry.getKey(), 1);
            double idf = Math.log((double) (nDocs + 1) / (df + 1)) + 1.0;
            vec.put(entry.getKey(), termFreqWeight * idf);
        }
        return vec;
    }

    private double cosineSimilarity(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            normA += e.getValue() * e.getValue();
            Double bVal = b.get(e.getKey());
            if (bVal != null) dot += e.getValue() * bVal;
        }
        for (double v : b.values()) {
            normB += v * v;
        }
        if (normA == 0.0 || normB == 0.0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
