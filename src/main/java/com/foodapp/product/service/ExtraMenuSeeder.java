package com.foodapp.product.service;

import com.foodapp.product.entity.Category;
import com.foodapp.product.entity.Product;
import com.foodapp.product.entity.ProductImage;
import com.foodapp.product.repository.CategoryRepository;
import com.foodapp.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds 50 additional food items spread across the existing 6 core categories
 * plus 2 brand-new categories (Wraps & Rolls, Indian Curries).
 * Runs after ProductDataSeeder (Order 2) and AdditionalProductDataSeeder (Order 3).
 * Uses the food-placeholder.svg fallback for images, same as the rest of the app.
 */
@Component
@Order(4)
public class ExtraMenuSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ExtraMenuSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ExtraMenuSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Existing categories
        Category burgers    = getOrCreateCat("Burgers");
        Category pizza      = getOrCreateCat("Pizza");
        Category biryani    = getOrCreateCat("Biryani and Rice");
        Category starters   = getOrCreateCat("Starters");
        Category desserts   = getOrCreateCat("Desserts");
        Category beverages  = getOrCreateCat("Beverages");
        // New categories
        Category wraps      = getOrCreateCat("Wraps & Rolls");
        Category curries    = getOrCreateCat("Indian Curries");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Burgers (5 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(burgers, "Lamb Kofta Burger",
             "Spiced lamb kofta patty with tzatziki, pickled red onion, and arugula.",
             "259.00", 30, false, "/images/products/dish-extra-1-lamb-kofta-burger.jpg");
        seed(burgers, "Nashville Hot Chicken Burger",
             "Buttermilk-fried chicken coated in fiery Nashville spice blend with coleslaw.",
             "219.00", 35, false, "/images/products/dish-extra-2-nashville-hot-chicken-burger.jpg");
        seed(burgers, "Black Bean Veggie Burger",
             "Smoky black bean and corn patty with chipotle aioli and avocado.",
             "149.00", 50, true, "/images/products/dish-extra-3-black-bean-veggie-burger.jpg");
        seed(burgers, "Teriyaki Glazed Burger",
             "Juicy beef patty brushed with sweet teriyaki glaze, topped with grilled pineapple.",
             "239.00", 30, false, "/images/products/dish-extra-4-teriyaki-glazed-burger.jpg");
        seed(burgers, "Mushroom Melt Burger",
             "SautÃ©ed portobello and button mushrooms with Swiss cheese on a brioche bun.",
             "199.00", 40, true, "/images/products/dish-extra-5-mushroom-melt-burger.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Pizza (5 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(pizza, "Truffle Mushroom Pizza",
             "Creamy truffle sauce base with sautÃ©ed wild mushrooms, mozzarella, and thyme.",
             "349.00", 25, true, "/images/products/dish-extra-6-truffle-mushroom-pizza.jpg");
        seed(pizza, "Prawn Pesto Pizza",
             "Juicy garlic prawns with fresh basil pesto and sun-dried tomatoes.",
             "379.00", 20, false, "/images/products/dish-extra-7-prawn-pesto-pizza.jpg");
        seed(pizza, "Spicy Jalapeno Chicken Pizza",
             "Shredded chicken, jalapenos, red onion, and mozzarella with sriracha drizzle.",
             "299.00", 30, false, "/images/products/dish-extra-8-spicy-jalapeno-chicken-pizza.jpg");
        seed(pizza, "Paneer Makhani Pizza",
             "Creamy makhani sauce topped with paneer cubes, capsicum, and fresh coriander.",
             "269.00", 35, true, "/images/products/dish-extra-9-paneer-makhani-pizza.jpg");
        seed(pizza, "Mediterranean Olive Pizza",
             "Kalamata olives, feta cheese, roasted peppers, and oregano on thin crust.",
             "259.00", 30, true, "/images/products/dish-extra-10-mediterranean-olive-pizza.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Biryani and Rice (5 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(biryani, "Prawn Biryani",
             "Juicy marinated prawns layered with fragrant basmati and caramelized onions.",
             "329.00", 25, false, "/images/products/dish-extra-11-prawn-biryani.jpg");
        seed(biryani, "Mushroom Peas Pulao",
             "Fluffy basmati rice tossed with button mushrooms, green peas, and mild spices.",
             "179.00", 50, true, "/images/products/dish-extra-12-mushroom-peas-pulao.jpg");
        seed(biryani, "Schezwan Fried Rice",
             "Wok-tossed rice with crunchy veggies and fiery Schezwan sauce.",
             "189.00", 45, true, "/images/products/dish-extra-13-schezwan-fried-rice.jpg");
        seed(biryani, "Keema Biryani",
             "Spiced minced mutton layered with saffron rice and fried onions.",
             "299.00", 30, false, "/images/products/dish-extra-14-keema-biryani.jpg");
        seed(biryani, "Lemon Rice",
             "South Indian tempered rice with curry leaves, peanuts, and tangy lemon.",
             "149.00", 60, true, "/images/products/dish-extra-15-lemon-rice.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Starters (5 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(starters, "Crispy Corn Kernels",
             "Golden fried sweet corn tossed in spicy masala and curry leaves.",
             "139.00", 55, true, "/images/products/dish-extra-16-crispy-corn-kernels.jpg");
        seed(starters, "Chicken Popcorn",
             "Bite-size boneless chicken nuggets coated in crunchy herbed breadcrumbs.",
             "189.00", 45, false, "/images/products/dish-extra-17-chicken-popcorn.jpg");
        seed(starters, "Mushroom Manchurian Dry",
             "Crispy battered mushrooms tossed in Indo-Chinese Manchurian sauce.",
             "169.00", 40, true, "/images/products/dish-extra-18-mushroom-manchurian-dry.jpg");
        seed(starters, "Fish Fingers",
             "Golden crumbed fish strips served with tartare sauce and lemon.",
             "219.00", 35, false, "/images/products/dish-extra-19-fish-fingers.jpg");
        seed(starters, "Aloo Tikki Chaat",
             "Crispy potato patties topped with yogurt, tamarind chutney, and sev.",
             "129.00", 60, true, "/images/products/dish-extra-20-aloo-tikki-chaat.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Desserts (5 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(desserts, "Rasmalai",
             "Soft paneer discs soaked in saffron-cardamom sweetened milk.",
             "119.00", 40, true, "/images/products/dish-extra-21-rasmalai.jpg");
        seed(desserts, "Mango Mousse Cup",
             "Light and airy Alphonso mango mousse topped with fresh mango chunks.",
             "139.00", 35, true, "/images/products/dish-extra-22-mango-mousse-cup.jpg");
        seed(desserts, "Churros with Chocolate Dip",
             "Crispy fried dough sticks coated in cinnamon sugar with warm chocolate sauce.",
             "149.00", 30, true, "/images/products/dish-extra-23-churros-with-chocolate-dip.jpg");
        seed(desserts, "Pista Kulfi",
             "Traditional Indian frozen dessert infused with pistachio and cardamom.",
             "99.00", 50, true, "/images/products/dish-extra-24-pista-kulfi.jpg");
        seed(desserts, "Fruit Cream",
             "Mixed seasonal fruits folded into whipped cream with nuts.",
             "109.00", 45, true, "/images/products/dish-extra-25-fruit-cream.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Beverages (5 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(beverages, "Butterscotch Shake",
             "Rich butterscotch milkshake topped with crushed praline and whipped cream.",
             "139.00", 45, true, "/images/products/dish-extra-26-butterscotch-shake.jpg");
        seed(beverages, "Watermelon Mint Cooler",
             "Freshly blended watermelon juice with crushed mint and a splash of lime.",
             "89.00", 60, true, "/images/products/dish-extra-27-watermelon-mint-cooler.jpg");
        seed(beverages, "Filter Coffee",
             "Strong South Indian decoction coffee brewed in traditional brass filter.",
             "69.00", 70, true, "/images/products/dish-extra-28-filter-coffee.jpg");
        seed(beverages, "Thandai",
             "Chilled spiced milk drink with almonds, fennel, rose petals, and saffron.",
             "109.00", 40, true, "/images/products/dish-extra-29-thandai.jpg");
        seed(beverages, "Blue Lagoon Mocktail",
             "Vibrant blue curacao fizz with lemon and crushed ice.",
             "129.00", 50, true, "/images/products/dish-extra-30-blue-lagoon-mocktail.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Wraps & Rolls (10 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(wraps, "Chicken Shawarma Roll",
             "Juicy spiced chicken shavings wrapped in warm pita with garlic sauce.",
             "179.00", 45, false, "/images/products/dish-extra-31-chicken-shawarma-roll.jpg");
        seed(wraps, "Paneer Tikka Wrap",
             "Smoky tandoori paneer chunks with onion, mint chutney in a flour tortilla.",
             "159.00", 50, true, "/images/products/dish-extra-32-paneer-tikka-wrap.jpg");
        seed(wraps, "Egg Roll Kolkata Style",
             "Flaky paratha wrapped around spiced egg omelette with onions and green chutney.",
             "109.00", 55, false, "/images/products/dish-extra-33-egg-roll-kolkata-style.jpg");
        seed(wraps, "Falafel Wrap",
             "Crispy chickpea falafel with hummus, pickled turnip, and tahini in a wrap.",
             "149.00", 50, true, "/images/products/dish-extra-34-falafel-wrap.jpg");
        seed(wraps, "Chicken Kathi Roll",
             "Tender chicken tikka rolled in flaky layered paratha with onions and lime.",
             "169.00", 40, false, "/images/products/dish-extra-35-chicken-kathi-roll.jpg");
        seed(wraps, "Veg Spring Roll Wrap",
             "Crispy spring roll filling wrapped in a soft tortilla with sweet chili drizzle.",
             "129.00", 55, true, "/images/products/dish-extra-36-veg-spring-roll-wrap.jpg");
        seed(wraps, "Seekh Kebab Roll",
             "Smoky minced lamb seekh kebabs wrapped with salad and raita.",
             "199.00", 30, false, "/images/products/dish-extra-37-seekh-kebab-roll.jpg");
        seed(wraps, "Mushroom Cheese Wrap",
             "SautÃ©ed garlic mushrooms with melted mozzarella in a whole wheat wrap.",
             "149.00", 45, true, "/images/products/dish-extra-38-mushroom-cheese-wrap.jpg");
        seed(wraps, "Aloo Paratha Roll",
             "Stuffed potato paratha rolled with pickled onions and butter.",
             "119.00", 60, true, "/images/products/dish-extra-39-aloo-paratha-roll.jpg");
        seed(wraps, "Spicy Fish Wrap",
             "Crispy battered fish fillet with sriracha mayo and crunchy slaw.",
             "189.00", 35, false, "/images/products/dish-extra-40-spicy-fish-wrap.jpg");

        // â”€â”€â”€â”€â”€â”€â”€â”€â”€ Indian Curries (10 new) â”€â”€â”€â”€â”€â”€â”€â”€â”€
        seed(curries, "Butter Chicken",
             "Tender tandoori chicken in rich tomato-butter gravy with cream and fenugreek.",
             "269.00", 40, false, "/images/products/dish-extra-41-butter-chicken.jpg");
        seed(curries, "Paneer Butter Masala",
             "Soft paneer cubes in velvety tomato cashew gravy with a touch of cream.",
             "229.00", 45, true, "/images/products/dish-extra-42-paneer-butter-masala.jpg");
        seed(curries, "Dal Makhani",
             "Slow-simmered black lentils and kidney beans in buttery creamy gravy.",
             "189.00", 50, true, "/images/products/dish-extra-43-dal-makhani.jpg");
        seed(curries, "Chicken Tikka Masala",
             "Charred chicken tikka pieces simmered in spiced onion-tomato masala.",
             "259.00", 35, false, "/images/products/dish-extra-44-chicken-tikka-masala.jpg");
        seed(curries, "Palak Paneer",
             "Cottage cheese cubes in smooth purÃ©ed spinach gravy with garlic and cumin.",
             "209.00", 45, true, "/images/products/dish-extra-45-palak-paneer.jpg");
        seed(curries, "Chole Masala",
             "Punjabi-style spiced chickpea curry with onion-tomato base and amchur.",
             "179.00", 55, true, "/images/products/dish-extra-46-chole-masala.jpg");
        seed(curries, "Egg Curry",
             "Boiled eggs simmered in aromatic onion-tomato gravy with garam masala.",
             "169.00", 50, false, "/images/products/dish-extra-47-egg-curry.jpg");
        seed(curries, "Mutton Rogan Josh",
             "Kashmiri-style slow-cooked mutton in rich red chili and yogurt gravy.",
             "349.00", 25, false, "/images/products/dish-extra-48-mutton-rogan-josh.jpg");
        seed(curries, "Kadai Paneer",
             "Paneer with capsicum and onion in a dry spicy kadai masala.",
             "219.00", 40, true, "/images/products/dish-extra-49-kadai-paneer.jpg");
        seed(curries, "Malai Kofta",
             "Deep-fried paneer-potato dumplings in creamy cashew tomato gravy.",
             "239.00", 35, true, "/images/products/dish-extra-50-malai-kofta.jpg");

        log.info("ExtraMenuSeeder: 50 additional food items seeded across 8 categories.");
    }

    private Category getOrCreateCat(String name) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new Category(name)));
    }

    private void seed(Category cat, String name, String desc, String priceStr,
                      int stock, boolean veg, String imgUrl) {
        List<Product> existing = productRepository.findAll().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .toList();
        if (!existing.isEmpty()) {
            Product p = existing.get(0);
            if (p.getImages() != null && !p.getImages().isEmpty()) {
                p.getImages().get(0).setImageUrl(imgUrl);
            } else {
                p.addImage(new ProductImage(imgUrl));
            }
            productRepository.save(p);
            return;
        }
        Product p = new Product();
        p.setCategory(cat);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(priceStr));
        p.setStock(stock);
        p.setVeg(veg);
        p.setActive(true);
        p.addImage(new ProductImage(imgUrl));
        productRepository.save(p);
    }
}

