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
@Order(3)
public class AdditionalProductDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdditionalProductDataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public AdditionalProductDataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // New categories
        Category salads = getOrCreateCat("Salads");
        Category sandwiches = getOrCreateCat("Sandwiches");
        Category desserts2 = getOrCreateCat("Desserts2");
        Category beverages2 = getOrCreateCat("Beverages2");
        Category snacks = getOrCreateCat("Snacks");

        // ---------- Salads (20) ----------
        upsert(salads, "Greek Salad", "Crisp lettuce, olives, feta cheese, and oregano dressing.", "149.00", 70, true, "/images/products/dish-1-greek-salad.jpg");
        upsert(salads, "Caesar Salad", "Romaine lettuce with creamy Caesar dressing and croutons.", "139.00", 65, false, "/images/products/dish-2-caesar-salad.jpg");
        upsert(salads, "Quinoa Veggie Salad", "Proteinâ€‘rich quinoa mixed with fresh vegetables.", "159.00", 60, true, "/images/products/dish-3-quinoa-veggie-salad.jpg");
        upsert(salads, "Fruit Salad Mix", "Seasonal fruits tossed together with a honeyâ€‘lime drizzle.", "129.00", 80, true, "/images/products/dish-4-fruit-salad-mix.jpg");
        upsert(salads, "Thai Peanut Noodle Salad", "Rice noodles, peanuts, and spicy peanut sauce.", "169.00", 55, true, "/images/products/dish-5-thai-peanut-noodle-salad.jpg");
        upsert(salads, "Caprese Salad", "Mozzarella, tomato, basil, and balsamic glaze.", "149.00", 50, true, "/images/products/dish-6-caprese-salad.jpg");
        upsert(salads, "Asian Sesame Salad", "Mixed greens, sesame dressing, and toasted almonds.", "139.00", 60, true, "/images/products/dish-7-asian-sesame-salad.jpg");
        upsert(salads, "Mediterranean Chickpea Salad", "Chickpeas, cucumber, feta, olives, lemon.", "149.00", 70, true, "/images/products/dish-8-mediterranean-chickpea-salad.jpg");
        upsert(salads, "Spinach Strawberry Salad", "Fresh spinach, strawberries, nuts, vinaigrette.", "159.00", 55, true, "/images/products/dish-9-spinach-strawberry-salad.jpg");
        upsert(salads, "Watermelon Feta Salad", "Cubed watermelon, feta, mint, balsamic drizzle.", "139.00", 45, true, "/images/products/dish-10-watermelon-feta-salad.jpg");
        upsert(salads, "Cobb Salad", "Chicken, avocado, bacon, egg, blue cheese.", "199.00", 50, false, "/images/products/dish-11-cobb-salad.jpg");
        upsert(salads, "Kale Apple Salad", "Massaged kale, apple slices, walnuts, honey.", "149.00", 65, true, "/images/products/dish-12-kale-apple-salad.jpg");
        upsert(salads, "Mango Avocado Salad", "Mango, avocado, lime, cilantro.", "159.00", 55, true, "/images/products/dish-13-mango-avocado-salad.jpg");
        upsert(salads, "Pasta Salad", "Rotini, veggies, vinaigrette, parmesan.", "139.00", 70, true, "/images/products/dish-14-pasta-salad.jpg");
        upsert(salads, "Beetroot Goat Cheese Salad", "Roasted beetroot, goat cheese, arugula.", "169.00", 45, true, "/images/products/dish-15-beetroot-goat-cheese-salad.jpg");
        upsert(salads, "Mexican Corn Salad", "Grilled corn, jalapeno, cilantro, lime.", "149.00", 60, true, "/images/products/dish-16-mexican-corn-salad.jpg");
        upsert(salads, "Lentil Salad", "Cooked lentils, veggies, vinaigrette.", "129.00", 75, true, "/images/products/dish-17-lentil-salad.jpg");
        upsert(salads, "Tabbouleh", "Parsley, bulgur, tomatoes, lemon.", "149.00", 65, true, "/images/products/dish-18-tabbouleh.jpg");
        upsert(salads, "Ramen Salad", "Cold ramen noodles, veggies, soyâ€‘sesame dressing.", "159.00", 55, true, "/images/products/dish-19-ramen-salad.jpg");
        upsert(salads, "Shaved Brussels Sprout Salad", "Shaved sprouts, parmesan, lemon.", "149.00", 50, true, "/images/products/dish-20-shaved-brussels-sprout-salad.jpg");

        // ---------- Sandwiches (20) ----------
        upsert(sandwiches, "Club Sandwich", "Tripleâ€‘layer sandwich with turkey, bacon, lettuce, and mayo.", "199.00", 50, false, "/images/products/dish-21-club-sandwich.jpg");
        upsert(sandwiches, "Paneer Tikka Sandwich", "Grilled paneer tikka with chutney and veggies.", "179.00", 45, true, "/images/products/dish-22-paneer-tikka-sandwich.jpg");
        upsert(sandwiches, "Chicken Avocado Wrap", "Grilled chicken strips with avocado and salsa.", "189.00", 40, false, "/images/products/dish-23-chicken-avocado-wrap.jpg");
        upsert(sandwiches, "Veggie Hummus Wrap", "Whole wheat wrap filled with hummus and fresh veggies.", "149.00", 55, true, "/images/products/dish-24-veggie-hummus-wrap.jpg");
        upsert(sandwiches, "Spicy Beef Slider", "Mini beef patty with pepper jack cheese.", "169.00", 35, false, "/images/products/dish-25-spicy-beef-slider.jpg");
        upsert(sandwiches, "Mediterranean Veggie Panini", "Grilled panini with roasted veg, feta, pesto.", "179.00", 45, true, "/images/products/dish-26-mediterranean-veggie-panini.jpg");
        upsert(sandwiches, "Smoked Salmon Bagel", "Bagel with smoked salmon, cream cheese, capers.", "199.00", 40, false, "/images/products/dish-27-smoked-salmon-bagel.jpg");
        upsert(sandwiches, "Pulled Pork Slider", "Slowâ€‘cooked pork with coleslaw.", "189.00", 35, false, "/images/products/dish-28-pulled-pork-slider.jpg");
        upsert(sandwiches, "Falafel Pita", "Pita stuffed with falafel, tahini, veggies.", "149.00", 60, true, "/images/products/dish-29-falafel-pita.jpg");
        upsert(sandwiches, "Egg Salad Croissant", "Croissant with creamy egg salad.", "159.00", 55, true, "/images/products/dish-30-egg-salad-croissant.jpg");
        upsert(sandwiches, "BBQ Chicken Sandwich", "Grilled chicken, BBQ sauce, onions.", "179.00", 45, false, "/images/products/dish-31-bbq-chicken-sandwich.jpg");
        upsert(sandwiches, "Caprese Baguette", "Baguette with mozzarella, tomato, basil.", "149.00", 50, true, "/images/products/dish-32-caprese-baguette.jpg");
        upsert(sandwiches, "Turkey Cranberry Wrap", "Turkey, cranberry sauce, lettuce.", "159.00", 45, false, "/images/products/dish-33-turkey-cranberry-wrap.jpg");
        upsert(sandwiches, "Spicy Tofu Banh Mi", "Marinated tofu, pickled veg, sriracha.", "149.00", 55, true, "/images/products/dish-34-spicy-tofu-banh-mi.jpg");
        upsert(sandwiches, "Roast Beef Horseradish Sandwich", "Thin roast beef with horseradish mayo.", "199.00", 40, false, "/images/products/dish-35-roast-beef-horseradish-sandw.jpg");
        upsert(sandwiches, "Cheese & Apple Melt", "Melted cheddar with thin apple slices.", "149.00", 60, true, "/images/products/dish-36-cheese-apple-melt.jpg");
        upsert(sandwiches, "Grilled Veggie Panini", "Zucchini, bell pepper, mozzarella, pesto.", "159.00", 55, true, "/images/products/dish-37-grilled-veggie-panini.jpg");
        upsert(sandwiches, "Thai Chicken Satay Wrap", "Chicken satay strips, peanut sauce.", "169.00", 45, false, "/images/products/dish-38-thai-chicken-satay-wrap.jpg");
        upsert(sandwiches, "Mushroom & Swiss Melt", "Mushrooms, Swiss cheese, caramelized onions.", "179.00", 40, true, "/images/products/dish-39-mushroom-swiss-melt.jpg");
        upsert(sandwiches, "Bacon Avocado Club", "Bacon, avocado, lettuce, tomato, mayo.", "199.00", 50, false, "/images/products/dish-40-bacon-avocado-club.jpg");

        // ---------- Desserts2 (20) ----------
        upsert(desserts2, "Mango Cheesecake", "Creamy cheesecake with mango glaze.", "199.00", 30, true, "/images/products/dish-41-mango-cheesecake.jpg");
        upsert(desserts2, "Pistachio Baklava", "Layers of filo pastry with pistachio nuts.", "159.00", 40, true, "/images/products/dish-42-pistachio-baklava.jpg");
        upsert(desserts2, "Lemon Tart", "Tangy lemon curd in a buttery crust.", "149.00", 35, true, "/images/products/dish-43-lemon-tart.jpg");
        upsert(desserts2, "Red Bean Ice Cream", "Smooth red bean flavored ice cream.", "139.00", 45, true, "/images/products/dish-44-red-bean-ice-cream.jpg");
        upsert(desserts2, "Chocolate Mousse", "Light and fluffy chocolate mousse.", "179.00", 30, true, "/images/products/dish-45-chocolate-mousse.jpg");
        upsert(desserts2, "Tiramisu Cup", "Espressoâ€‘soaked sponge with mascarpone.", "169.00", 35, true, "/images/products/dish-46-tiramisu-cup.jpg");
        upsert(desserts2, "Apple Crumble", "Warm apple filling with crumbly topping.", "149.00", 40, true, "/images/products/dish-47-apple-crumble.jpg");
        upsert(desserts2, "Caramel Flan", "Silky caramel custard.", "139.00", 45, true, "/images/products/dish-48-caramel-flan.jpg");
        upsert(desserts2, "Panna Cotta Berry", "Creamy panna cotta with mixed berries.", "159.00", 35, true, "/images/products/dish-49-panna-cotta-berry.jpg");
        upsert(desserts2, "Nutella Crepe", "Thin crepe filled with Nutella.", "149.00", 50, true, "/images/products/dish-50-nutella-crepe.jpg");
        upsert(desserts2, "Chocolate Fondant", "Molten chocolate cake center.", "179.00", 30, true, "/images/products/dish-51-chocolate-fondant.jpg");
        upsert(desserts2, "Raspberry Cheesecake Brownie", "Cheesecake swirl in brownie.", "169.00", 35, true, "/images/products/dish-52-raspberry-cheesecake-brownie.jpg");
        upsert(desserts2, "Matcha Green Tea Ice Cream", "Smooth matchaâ€‘flavored ice cream.", "159.00", 40, true, "/images/products/dish-53-matcha-green-tea-ice-cream.jpg");
        upsert(desserts2, "Coconut Lime Panna Cotta", "Coconut cream with lime zest.", "149.00", 45, true, "/images/products/dish-54-coconut-lime-panna-cotta.jpg");
        upsert(desserts2, "Black Forest Tart", "Chocolate cake with cherries and cream.", "179.00", 30, true, "/images/products/dish-55-black-forest-tart.jpg");
        upsert(desserts2, "Banana Split", "Banana with three iceâ€‘cream scoops and toppings.", "149.00", 55, true, "/images/products/dish-56-banana-split.jpg");
        upsert(desserts2, "Blueberry Muffin", "Moist muffin loaded with blueberries.", "139.00", 60, true, "/images/products/dish-57-blueberry-muffin.jpg");
        upsert(desserts2, "Sticky Toffee Pudding", "Date cake drenched in toffee sauce.", "169.00", 35, true, "/images/products/dish-58-sticky-toffee-pudding.jpg");
        upsert(desserts2, "Chocolate Truffle Cake", "Rich chocolate cake with truffle ganache.", "179.00", 30, true, "/images/products/dish-59-chocolate-truffle-cake.jpg");

        // ---------- Beverages2 (20) ----------
        upsert(beverages2, "Iced Matcha Latte", "Cold matcha green tea with milk.", "119.00", 70, true, "/images/products/dish-60-iced-matcha-latte.jpg");
        upsert(beverages2, "Cold Brew Coffee", "Smooth cold brew served over ice.", "129.00", 65, false, "/images/products/dish-61-cold-brew-coffee.jpg");
        upsert(beverages2, "Strawberry Lemonade", "Fresh strawberries blended with lemonade.", "109.00", 80, true, "/images/products/dish-62-strawberry-lemonade.jpg");
        upsert(beverages2, "Coconut Water", "Pure coconut water straight from the palm.", "99.00", 90, true, "/images/products/dish-63-coconut-water.jpg");
        upsert(beverages2, "Masala Chai", "Spiced Indian tea with milk.", "89.00", 85, true, "/images/products/dish-64-masala-chai.jpg");
        upsert(beverages2, "Mango Lassi", "Thick sweet yogurt drink blended with mango.", "109.00", 75, true, "/images/products/dish-65-mango-lassi.jpg");
        upsert(beverages2, "Berry Blast Smoothie", "Mixed berries blended with yogurt.", "119.00", 70, true, "/images/products/dish-66-berry-blast-smoothie.jpg");
        upsert(beverages2, "Pineapple Mint Cooler", "Pineapple juice with fresh mint.", "99.00", 80, true, "/images/products/dish-67-pineapple-mint-cooler.jpg");
        upsert(beverages2, "Peach Iced Tea", "Sweet peach flavor iced tea.", "109.00", 85, true, "/images/products/dish-68-peach-iced-tea.jpg");
        upsert(beverages2, "Vanilla Bean FrappÃ©", "Blended vanilla coffee with ice.", "129.00", 65, false, "/images/products/dish-69-vanilla-bean-frapp.jpg");
        upsert(beverages2, "Chocolate Milkshake", "Classic chocolate shake with whipped cream.", "119.00", 70, true, "/images/products/dish-70-chocolate-milkshake.jpg");
        upsert(beverages2, "Kesar Badam Milk", "Saffron almond milk, chilled.", "119.00", 60, true, "/images/products/dish-71-kesar-badam-milk.jpg");
        upsert(beverages2, "Lemon Ginger Spritz", "Lemon, ginger, sparkling water.", "99.00", 80, true, "/images/products/dish-72-lemon-ginger-spritz.jpg");
        upsert(beverages2, "Espresso Martini Mocktail", "Nonâ€‘alcoholic espresso drink.", "129.00", 55, false, "/images/products/dish-73-espresso-martini-mocktail.jpg");
        upsert(beverages2, "Tropical Fruit Punch", "Blend of mango, papaya, orange.", "109.00", 85, true, "/images/products/dish-74-tropical-fruit-punch.jpg");
        upsert(beverages2, "Ginger Turmeric Latte", "Warm latte with ginger and turmeric.", "119.00", 70, true, "/images/products/dish-75-ginger-turmeric-latte.jpg");
        upsert(beverages2, "Blueberry Basil Lemonade", "Blueberries, basil, lemon.", "109.00", 80, true, "/images/products/dish-76-blueberry-basil-lemonade.jpg");
        upsert(beverages2, "Iced Caramel Macchiato", "Cold espresso with caramel.", "129.00", 65, false, "/images/products/dish-77-iced-caramel-macchiato.jpg");
        upsert(beverages2, "Rose Milk", "Rose flavored chilled milk.", "99.00", 90, true, "/images/products/dish-78-rose-milk.jpg");
        upsert(beverages2, "Citrus Honey Water", "Warm water with honey and citrus.", "89.00", 95, true, "/images/products/dish-79-citrus-honey-water.jpg");

        // ---------- Snacks (20) ----------
        upsert(snacks, "Nacho Cheese Bites", "Crispy bites smothered in cheese.", "149.00", 60, true, "/images/products/dish-80-nacho-cheese-bites.jpg");
        upsert(snacks, "Spicy Samosa", "Deepâ€‘fried pastry with spiced potato filling.", "119.00", 70, true, "/images/products/dish-81-spicy-samosa.jpg");
        upsert(snacks, "Garlic Parmesan Fries", "Fries tossed with garlic and parmesan.", "129.00", 65, true, "/images/products/dish-82-garlic-parmesan-fries.jpg");
        upsert(snacks, "Chili Cheese Toast", "Toasted bread topped with chili cheese spread.", "139.00", 55, true, "/images/products/dish-83-chili-cheese-toast.jpg");
        upsert(snacks, "Sweet Potato Chips", "Crispy baked sweet potato slices.", "119.00", 80, true, "/images/products/dish-84-sweet-potato-chips.jpg");
        upsert(snacks, "Maple Glazed Bacon Bites", "Bacon cubes glazed with maple syrup.", "149.00", 55, false, "/images/products/dish-85-maple-glazed-bacon-bites.jpg");
        upsert(snacks, "Chocolate Covered Pretzels", "Salted pretzels dipped in chocolate.", "129.00", 70, true, "/images/products/dish-86-chocolate-covered-pretzels.jpg");
        upsert(snacks, "Herbed Popcorn", "Popcorn tossed with herbs and butter.", "99.00", 85, true, "/images/products/dish-87-herbed-popcorn.jpg");
        upsert(snacks, "Mini Cheese Quesadilla", "Small quesadilla with melted cheese.", "119.00", 60, true, "/images/products/dish-88-mini-cheese-quesadilla.jpg");
        upsert(snacks, "Fruit Yogurt Parfait", "Layers of yogurt, granola, fresh fruit.", "129.00", 75, true, "/images/products/dish-89-fruit-yogurt-parfait.jpg");
        upsert(snacks, "Cinnamon Sugar Donut Holes", "Biteâ€‘size donut holes coated in cinnamon sugar.", "149.00", 55, true, "/images/products/dish-90-cinnamon-sugar-donut-holes.jpg");
        upsert(snacks, "Spicy Peanut Trail Mix", "Nuts, seeds, dried fruit with chili.", "119.00", 80, true, "/images/products/dish-91-spicy-peanut-trail-mix.jpg");
        upsert(snacks, "Cheddar Gouda Bites", "Small cubes of aged cheddar and gouda.", "139.00", 65, true, "/images/products/dish-92-cheddar-gouda-bites.jpg");
        upsert(snacks, "Apple Cinnamon Slices", "Baked apple slices with cinnamon.", "99.00", 90, true, "/images/products/dish-93-apple-cinnamon-slices.jpg");
        upsert(snacks, "Mango Chili Chips", "Tropical mango chips with chili dust.", "119.00", 70, true, "/images/products/dish-94-mango-chili-chips.jpg");
        upsert(snacks, "Roasted Chickpeas", "Crispy chickpeas with sea salt.", "109.00", 85, true, "/images/products/dish-95-roasted-chickpeas.jpg");
        upsert(snacks, "Peanut Butter Energy Balls", "Noâ€‘bake balls with oats and PB.", "129.00", 60, true, "/images/products/dish-96-peanut-butter-energy-balls.jpg");
        upsert(snacks, "Chocolate Avocado Mousse", "Silky mousse made with avocado.", "149.00", 45, true, "/images/products/dish-97-chocolate-avocado-mousse.jpg");
        upsert(snacks, "Pistachio Baklava Bites", "Mini baklava pieces with pistachios.", "139.00", 55, true, "/images/products/dish-98-pistachio-baklava-bites.jpg");
        upsert(snacks, "Berry Granola Bars", "Homemade granola bars with berries.", "119.00", 70, true, "/images/products/dish-99-berry-granola-bars.jpg");

        log.info("Additional 100 products seeded successfully.");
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
