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

@Component
@Order(2)
public class ProductDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductDataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ProductDataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Category burgers = getOrCreateCat("Burgers");
        Category pizza = getOrCreateCat("Pizza");
        Category biryani = getOrCreateCat("Biryani and Rice");
        Category starters = getOrCreateCat("Starters");
        Category desserts = getOrCreateCat("Desserts");
        Category beverages = getOrCreateCat("Beverages");

        // Burgers (6)
        upsert(burgers, "Classic Cheese Burger", "Juicy grilled patty with melted cheddar, crisp lettuce, and signature sauce.", "149.00", 50, false, "/images/products/burger-1.webp");
        upsert(burgers, "Double Patty Beast", "Two succulent grilled patties loaded with double cheese and caramelized onions.", "229.00", 40, false, "/images/products/burger-2.webp");
        upsert(burgers, "Crispy Chicken Burger", "Golden fried chicken breast fillet with zesty mayo and pickles.", "179.00", 45, false, "/images/products/burger-3.webp");
        upsert(burgers, "Veggie Delight Burger", "Crispy spiced potato and vegetable patty with fresh tomato and mint mayo.", "129.00", 60, true, "/images/products/burger-4.webp");
        upsert(burgers, "Spicy Paneer Burger", "Char-grilled cottage cheese slab tossed in peri-peri glaze and melted cheese.", "159.00", 45, true, "/images/products/burger-5.webp");
        upsert(burgers, "Smoky BBQ Smash Burger", "Crispy smashed patty drenched in smoky hickory BBQ sauce and cheddar.", "199.00", 35, false, "/images/products/burger-6.webp");
        upsert(burgers, "Peri-Peri Crispy Burger", "Fiery peri-peri dusted chicken fillet with jalapeno slaw and garlic aioli.", "189.00", 40, false, "/images/products/burger-7.webp");
        upsert(burgers, "Truffle Mushroom Swiss Burger", "Sauteed garlic mushrooms and melted Swiss cheese over a seared patty.", "239.00", 30, true, "/images/products/burger-8.webp");

        // Pizza (8)
        upsert(pizza, "Margherita", "Classic Italian crust with rich tomato sauce, fresh mozzarella, and aromatic basil.", "199.00", 35, true, "/images/products/pizza-1.webp");
        upsert(pizza, "Pepperoni Feast", "Loaded with spicy pepperoni slices and bubbling mozzarella cheese.", "299.00", 30, false, "/images/products/pizza-2.webp");
        upsert(pizza, "Veg Supreme", "Crisp capsicum, red onions, mushrooms, black olives, and sweet corn.", "259.00", 40, true, "/images/products/pizza-3.webp");
        upsert(pizza, "Cheese Burst", "Stuffed crust oozing with molten cheese, topped with herbs and extra cheese.", "329.00", 25, true, "/images/products/pizza-4.webp");
        upsert(pizza, "Tandoori Paneer Pizza", "Smoky tandoori paneer cubes, red paprika, onions, and mint drizzle.", "279.00", 30, true, "/images/products/pizza-5.webp");
        upsert(pizza, "Farmhouse Fiesta Pizza", "Wood-fired crust loaded with roasted peppers, jalapenos, and mozzarella.", "249.00", 35, true, "/images/products/pizza-6.webp");
        upsert(pizza, "BBQ Chicken Supreme Pizza", "Charred BBQ chicken chunks, red onions, and smoky cheddar mozzarella blend.", "319.00", 30, false, "/images/products/pizza-7.webp");
        upsert(pizza, "Four Cheese Overload Pizza", "Mozzarella, cheddar, parmesan, and gouda baked crisp on hand-tossed dough.", "289.00", 30, true, "/images/products/pizza-8.webp");

        // Biryani and Rice (8)
        upsert(biryani, "Chicken Biryani", "Fragrant long-grain basmati rice with marinated chicken leg piece and saffron.", "249.00", 50, false, "/images/products/biryani-1.webp");
        upsert(biryani, "Mutton Biryani", "Slow-cooked tender mutton chunks dum-style with aromatic spices.", "349.00", 30, false, "/images/products/biryani-2.webp");
        upsert(biryani, "Veg Biryani", "Fresh seasonal vegetables and paneer layered with fragrant spiced rice.", "199.00", 45, true, "/images/products/biryani-3.webp");
        upsert(biryani, "Veg Fried Rice", "Wok-tossed rice with crisp vegetables, spring onions, and soy seasoning.", "169.00", 50, true, "/images/products/biryani-4.webp");
        upsert(biryani, "Hyderabadi Dum Biryani", "Authentic slow-sealed dum biryani with caramelized onions and mint raita.", "279.00", 40, false, "/images/products/biryani-5.webp");
        upsert(biryani, "Egg Masala Biryani", "Spiced boiled eggs layered with saffron basmati rice and roasted cashews.", "189.00", 45, false, "/images/products/biryani-6.webp");
        upsert(biryani, "Paneer Tikka Biryani", "Charcoal-grilled paneer tikka folded into fragrant saffron basmati rice.", "229.00", 40, true, "/images/products/biryani-7.webp");
        upsert(biryani, "Kashmiri Zafrani Pulao", "Delicate aromatic rice studded with cashews, raisins, and saffron strands.", "209.00", 35, true, "/images/products/biryani-8.webp");

        // Starters (8)
        upsert(starters, "French Fries", "Golden crisp salted potato fries served with tangy dip.", "99.00", 80, true, "/images/products/starter-1.webp");
        upsert(starters, "Chicken Wings", "Tender spicy glazed chicken wings tossed in barbecue sauce.", "229.00", 40, false, "/images/products/starter-2.webp");
        upsert(starters, "Paneer Tikka", "Clay-oven roasted cottage cheese cubes marinated in spiced yogurt.", "219.00", 35, true, "/images/products/starter-3.webp");
        upsert(starters, "Garlic Bread", "Toasted baguette slices brushed with garlic herb butter and melted cheese.", "129.00", 60, true, "/images/products/starter-4.webp");
        upsert(starters, "Crispy Spring Rolls", "Golden crunchy rolls stuffed with spiced julienne veggies and sweet chili dip.", "149.00", 50, true, "/images/products/starter-5.webp");
        upsert(starters, "Loaded Cheese Nachos", "Crunchy tortilla chips topped with molten cheddar, jalapenos, and salsa.", "169.00", 45, true, "/images/products/starter-6.webp");
        upsert(starters, "Honey Chilli Potato", "Crispy potato fingers glazed in sweet-spicy honey chili sesame sauce.", "159.00", 50, true, "/images/products/starter-7.webp");
        upsert(starters, "Tandoori Chicken Tikka", "Succulent boneless chicken morsels char-grilled with smoky spices.", "259.00", 35, false, "/images/products/starter-8.webp");

        // Desserts (8)
        upsert(desserts, "Chocolate Brownie", "Warm fudgy dark chocolate brownie topped with chocolate syrup.", "119.00", 40, true, "/images/products/dessert-1.webp");
        upsert(desserts, "Gulab Jamun", "Soft fried milk dumplings soaked in cardamom sugar syrup (2 pcs).", "89.00", 50, true, "/images/products/dessert-2.webp");
        upsert(desserts, "Ice Cream Sundae", "Triple scoop vanilla, strawberry, and chocolate ice cream with fudge.", "139.00", 35, true, "/images/products/dessert-3.webp");
        upsert(desserts, "Lava Cake", "Rich molten chocolate cake with gooey chocolate flowing from the center.", "149.00", 30, true, "/images/products/dessert-4.webp");
        upsert(desserts, "Classic Cheesecake", "Velvety baked cheesecake slice with berry compote and biscuit crust.", "179.00", 25, true, "/images/products/dessert-5.webp");
        upsert(desserts, "Choco Truffle Pastry", "Rich layered Belgian chocolate sponge with silky ganache.", "129.00", 35, true, "/images/products/dessert-6.webp");
        upsert(desserts, "Classic Tiramisu Cup", "Espresso-soaked sponge layered with whipped mascarpone and cocoa.", "169.00", 30, true, "/images/products/dessert-7.webp");
        upsert(desserts, "Red Velvet Pastry", "Moist crimson cocoa sponge layered with silky cream cheese frosting.", "149.00", 30, true, "/images/products/dessert-8.webp");

        // Beverages (8)
        upsert(beverages, "Cold Coffee", "Chilled whipped coffee blended with fresh milk and chocolate drizzle.", "99.00", 60, true, "/images/products/drink-1.webp");
        upsert(beverages, "Fresh Lime Soda", "Refreshing sparkling soda with fresh squeezed lime juice and mint.", "69.00", 70, true, "/images/products/drink-2.webp");
        upsert(beverages, "Mango Lassi", "Thick sweet yogurt drink blended with Alphonso mango pulp.", "89.00", 50, true, "/images/products/drink-3.webp");
        upsert(beverages, "Chocolate Shake", "Creamy chocolate milkshake topped with whipped cream and choco chips.", "129.00", 45, true, "/images/products/drink-4.webp");
        upsert(beverages, "Mint Virgin Mojito", "Crushed mint leaves, zesty lime, and chilled sparkling fizz.", "109.00", 55, true, "/images/products/drink-5.webp");
        upsert(beverages, "Berry Blast Smoothie", "Fresh strawberries and blueberries blended with chilled yogurt.", "139.00", 40, true, "/images/products/drink-6.webp");
        upsert(beverages, "Oreo Thick Shake", "Velvety cookies-and-cream milkshake topped with crushed Oreos.", "149.00", 45, true, "/images/products/drink-7.webp");
        upsert(beverages, "Masala Chai Kulhad", "Aromatic cardamom and ginger milk tea brewed fresh.", "59.00", 80, true, "/images/products/drink-8.webp");

        log.info("Zaika menu catalog verified and seeded (48 products across 6 categories).");
    }

    private Category getOrCreateCat(String name) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new Category(name)));
    }

    private void upsert(Category cat, String name, String desc, String priceStr, int stock, boolean veg, String imgUrl) {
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
