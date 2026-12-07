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
 * Seeds 100 additional food items across core and new categories
 * (Noodles & Pasta, Soups, Tandoor & Kebabs) with local food images.
 */
@Component
@Order(5)
public class HundredMoreMenuSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(HundredMoreMenuSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public HundredMoreMenuSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Category noodles   = getOrCreateCat("Noodles & Pasta");
        Category soups     = getOrCreateCat("Soups");
        Category tandoor   = getOrCreateCat("Tandoor & Kebabs");
        Category burgers   = getOrCreateCat("Burgers");
        Category pizza     = getOrCreateCat("Pizza");
        Category biryani   = getOrCreateCat("Biryani and Rice");
        Category starters  = getOrCreateCat("Starters");
        Category desserts  = getOrCreateCat("Desserts");
        Category beverages = getOrCreateCat("Beverages");
        Category curries   = getOrCreateCat("Indian Curries");

        // ───────── Noodles & Pasta (15) ─────────
        upsert(noodles, "Veg Hakka Noodles", "Wok-tossed noodles with cabbage, carrots, bell peppers, and soy sauce.", "169.00", 55, true, "/images/products/dish-100-veg-hakka-noodles.jpg");
        upsert(noodles, "Chicken Hakka Noodles", "Street-style wok-tossed noodles with shredded chicken and spring onions.", "199.00", 45, false, "/images/products/dish-101-chicken-hakka-noodles.jpg");
        upsert(noodles, "Schezwan Veg Noodles", "Fiery Schezwan pepper tossed noodles with crunchy garden vegetables.", "179.00", 50, true, "/images/products/dish-102-schezwan-veg-noodles.jpg");
        upsert(noodles, "Chilli Garlic Noodles", "Aromatic burnt garlic and red chilli tossed noodles with bok choy.", "189.00", 45, true, "/images/products/dish-103-chilli-garlic-noodles.jpg");
        upsert(noodles, "Penne Arrabbiata", "Al dente penne tossed in spicy crushed tomato, garlic, and basil sauce.", "219.00", 40, true, "/images/products/dish-104-penne-arrabbiata.jpg");
        upsert(noodles, "Creamy Alfredo Pasta", "Penne in rich parmesan garlic cream sauce with sweet corn and olives.", "239.00", 40, true, "/images/products/dish-105-creamy-alfredo-pasta.jpg");
        upsert(noodles, "Pink Sauce Veg Pasta", "Best of tomato marinara and creamy white sauce with Italian herbs.", "229.00", 45, true, "/images/products/dish-106-pink-sauce-veg-pasta.jpg");
        upsert(noodles, "Chicken Alfredo Pasta", "Grilled herb chicken tossed with penne in velvety parmesan cream.", "269.00", 35, false, "/images/products/dish-107-chicken-alfredo-pasta.jpg");
        upsert(noodles, "Pesto Spaghetti", "Classic basil pine-nut pesto tossed with spaghetti and cherry tomatoes.", "249.00", 35, true, "/images/products/dish-108-pesto-spaghetti.jpg");
        upsert(noodles, "Mac and Cheese Bake", "Elbow macaroni baked in bubbling three-cheese sauce with herb crust.", "229.00", 40, true, "/images/products/dish-109-mac-and-cheese-bake.jpg");
        upsert(noodles, "Singapore Rice Noodles", "Curry-spiced thin vermicelli noodles with veggies and sesame.", "199.00", 40, true, "/images/products/dish-110-singapore-rice-noodles.jpg");
        upsert(noodles, "Pan-Tossed Chowmein", "Crispy golden noodles with stir-fried mushrooms, beans, and dark soy.", "179.00", 50, true, "/images/products/dish-111-pan-tossed-chowmein.jpg");
        upsert(noodles, "Egg Schezwan Noodles", "Scrambled egg and spicy Schezwan noodles finished with spring onion.", "199.00", 45, false, "/images/products/dish-112-egg-schezwan-noodles.jpg");
        upsert(noodles, "Prawn Garlic Spaghetti", "Juicy prawns sautéed in olive oil, chilli flakes, and garlic spaghetti.", "299.00", 25, false, "/images/products/dish-113-prawn-garlic-spaghetti.jpg");
        upsert(noodles, "Baked Veg Lasagna", "Layered pasta sheets with roasted veggies, marinara, and mozzarella.", "279.00", 30, true, "/images/products/dish-114-baked-veg-lasagna.jpg");

        // ───────── Soups (10) ─────────
        upsert(soups, "Cream of Tomato Soup", "Velvety roasted tomato soup topped with fresh cream and butter croutons.", "119.00", 60, true, "/images/products/dish-115-cream-of-tomato-soup.jpg");
        upsert(soups, "Veg Manchow Soup", "Spicy Indo-Chinese vegetable broth topped with crispy fried noodles.", "129.00", 55, true, "/images/products/dish-116-veg-manchow-soup.jpg");
        upsert(soups, "Chicken Manchow Soup", "Hearty spiced chicken and vegetable soup with crunchy noodle topping.", "149.00", 50, false, "/images/products/dish-117-chicken-manchow-soup.jpg");
        upsert(soups, "Sweet Corn Veg Soup", "Comforting creamy sweet corn soup with finely diced carrots and beans.", "119.00", 60, true, "/images/products/dish-118-sweet-corn-veg-soup.jpg");
        upsert(soups, "Hot and Sour Veg Soup", "Tangy peppery broth packed with mushrooms, bamboo shoots, and tofu.", "129.00", 50, true, "/images/products/dish-119-hot-and-sour-veg-soup.jpg");
        upsert(soups, "Chicken Clear Soup", "Light aromatic chicken broth with shredded chicken, ginger, and herbs.", "139.00", 45, false, "/images/products/dish-120-chicken-clear-soup.jpg");
        upsert(soups, "Cream of Mushroom Soup", "Earthy button mushrooms simmered in silky garlic herb cream.", "149.00", 45, true, "/images/products/dish-121-cream-of-mushroom-soup.jpg");
        upsert(soups, "Lemon Coriander Soup", "Refreshing zesty lemon and fresh coriander vegetable clear soup.", "119.00", 55, true, "/images/products/dish-122-lemon-coriander-soup.jpg");
        upsert(soups, "Thai Tom Yum Veg Soup", "Fragrant lemongrass, galangal, and kaffir lime spicy Thai broth.", "159.00", 40, true, "/images/products/dish-123-thai-tom-yum-veg-soup.jpg");
        upsert(soups, "Roasted Pumpkin Soup", "Silky caramelized pumpkin soup finished with toasted pumpkin seeds.", "139.00", 40, true, "/images/products/dish-124-roasted-pumpkin-soup.jpg");

        // ───────── Tandoor & Kebabs (15) ─────────
        upsert(tandoor, "Chicken Seekh Kebab", "Charcoal-grilled minced chicken skewers spiced with mint and ginger.", "249.00", 40, false, "/images/products/dish-125-chicken-seekh-kebab.jpg");
        upsert(tandoor, "Mutton Seekh Kebab", "Juicy spiced minced lamb skewers roasted in clay tandoor.", "299.00", 30, false, "/images/products/dish-126-mutton-seekh-kebab.jpg");
        upsert(tandoor, "Hara Bhara Kebab", "Pan-seared spinach, green pea, and potato patties stuffed with cashews.", "179.00", 50, true, "/images/products/dish-127-hara-bhara-kebab.jpg");
        upsert(tandoor, "Malai Chicken Tikka", "Creamy cashew-yogurt marinated chicken morsels roasted over charcoal.", "269.00", 35, false, "/images/products/dish-128-malai-chicken-tikka.jpg");
        upsert(tandoor, "Achari Paneer Tikka", "Cottage cheese cubes marinated in tangy pickling spices and char-grilled.", "229.00", 40, true, "/images/products/dish-129-achari-paneer-tikka.jpg");
        upsert(tandoor, "Tandoori Chicken Half", "Classic bone-in chicken marinated overnight in spiced yogurt, tandoor roasted.", "289.00", 30, false, "/images/products/dish-130-tandoori-chicken-half.jpg");
        upsert(tandoor, "Tandoori Chicken Full", "Whole spring chicken char-grilled in clay oven with chaat masala and lime.", "529.00", 20, false, "/images/products/dish-131-tandoori-chicken-full.jpg");
        upsert(tandoor, "Dahi Ke Kebab", "Melt-in-mouth hung curd patties spiced with cardamom and green chilli.", "199.00", 45, true, "/images/products/dish-132-dahi-ke-kebab.jpg");
        upsert(tandoor, "Tandoori Mushroom", "Juicy whole button mushrooms stuffed with cheese and roasted in tandoor.", "209.00", 40, true, "/images/products/dish-133-tandoori-mushroom.jpg");
        upsert(tandoor, "Reshmi Kebab", "Silky cream-marinated boneless chicken kebabs grilled to perfection.", "259.00", 35, false, "/images/products/dish-134-reshmi-kebab.jpg");
        upsert(tandoor, "Afghani Tangdi Kebab", "Marinated chicken drumsticks in rich cream, cheese, and white pepper.", "279.00", 30, false, "/images/products/dish-135-afghani-tangdi-kebab.jpg");
        upsert(tandoor, "Veg Galouti Kebab", "Soft smoked lentil and mushroom patties served on mini ulta tawa paratha.", "219.00", 35, true, "/images/products/dish-136-veg-galouti-kebab.jpg");
        upsert(tandoor, "Paneer Malai Tikka", "Delicate creamy paneer cubes grilled with bell peppers and onions.", "239.00", 40, true, "/images/products/dish-137-paneer-malai-tikka.jpg");
        upsert(tandoor, "Fish Amritsari Tikka", "Ajwain-spiced boneless fish chunks char-grilled with lemon and mint dip.", "289.00", 30, false, "/images/products/dish-138-fish-amritsari-tikka.jpg");
        upsert(tandoor, "Tandoori Platter Veg", "Assortment of Paneer Tikka, Hara Bhara Kebab, and Tandoori Mushroom.", "399.00", 25, true, "/images/products/dish-139-tandoori-platter-veg.jpg");

        // ───────── Burgers (10) ─────────
        upsert(burgers, "Aloo Tikki Crunch Burger", "Spiced crispy potato patty with tangy tamarind mayo and crunchy onions.", "99.00", 70, true, "/images/products/dish-140-aloo-tikki-crunch-burger.jpg");
        upsert(burgers, "Mexican Chipotle Burger", "Zesty chipotle bean patty topped with jalapenos, salsa, and cheddar.", "169.00", 45, true, "/images/products/dish-141-mexican-chipotle-burger.jpg");
        upsert(burgers, "Butter Chicken Burger", "Crispy chicken fillet drenched in creamy makhani gravy and slaw.", "209.00", 40, false, "/images/products/dish-142-butter-chicken-burger.jpg");
        upsert(burgers, "Cheesy Corn & Spinach Burger", "Golden corn-spinach patty oozing with melted mozzarella and herb mayo.", "159.00", 50, true, "/images/products/dish-143-cheesy-corn-spinach-burger.jpg");
        upsert(burgers, "Triple Decker Smash Burger", "Three seared patties layered with triple cheddar and secret burger sauce.", "299.00", 25, false, "/images/products/dish-144-triple-decker-smash-burger.jpg");
        upsert(burgers, "Grilled Chicken Pesto Burger", "Herb-grilled chicken breast with basil pesto, tomato, and provolone.", "219.00", 35, false, "/images/products/dish-145-grilled-chicken-pesto-burger.jpg");
        upsert(burgers, "Crispy Fish Tartare Burger", "Golden fried fish fillet with zesty tartare sauce and iceberg lettuce.", "229.00", 30, false, "/images/products/dish-146-crispy-fish-tartare-burger.jpg");
        upsert(burgers, "Caramelized Onion Cheese Burger", "Juicy patty topped with sweet balsamic onions and aged cheddar.", "189.00", 40, false, "/images/products/dish-147-caramelized-onion-cheese-bur.jpg");
        upsert(burgers, "Tandoori Aloo Burger", "Smoky tandoori spiced potato patty with mint chutney and cheese.", "119.00", 60, true, "/images/products/dish-148-tandoori-aloo-burger.jpg");
        upsert(burgers, "Korean Gochujang Chicken Burger", "Crispy fried chicken glazed in sweet-spicy gochujang sauce with slaw.", "229.00", 35, false, "/images/products/dish-149-korean-gochujang-chicken-bur.jpg");

        // ───────── Pizza (10) ─────────
        upsert(pizza, "Peri-Peri Chicken Pizza", "Spicy peri-peri chicken, red onions, jalapenos, and mozzarella.", "309.00", 30, false, "/images/products/dish-150-peri-peri-chicken-pizza.jpg");
        upsert(pizza, "Corn & Cheese Pizza", "Sweet golden corn kernels over rich tomato sauce and extra mozzarella.", "219.00", 45, true, "/images/products/dish-151-corn-cheese-pizza.jpg");
        upsert(pizza, "Mexican Green Wave Pizza", "Crunchy onions, capsicum, jalapenos, and spicy Mexican herbs.", "269.00", 35, true, "/images/products/dish-152-mexican-green-wave-pizza.jpg");
        upsert(pizza, "Double Cheese Margherita", "Extra layer of bubbling mozzarella and cheddar on classic Margherita.", "249.00", 40, true, "/images/products/dish-153-double-cheese-margherita.jpg");
        upsert(pizza, "Chicken Keema Pizza", "Spiced Indian chicken keema, green chillies, onions, and mozzarella.", "329.00", 25, false, "/images/products/dish-154-chicken-keema-pizza.jpg");
        upsert(pizza, "Veggie Paradise Pizza", "Baby corn, black olives, red paprika, and crisp capsicum.", "279.00", 35, true, "/images/products/dish-155-veggie-paradise-pizza.jpg");
        upsert(pizza, "Smoked Chicken Sausage Pizza", "Sliced smoked chicken sausages with caramelized onions and cheddar.", "319.00", 30, false, "/images/products/dish-156-smoked-chicken-sausage-pizza.jpg");
        upsert(pizza, "Spinach Ricotta Pizza", "Creamy spinach, garlic ricotta, and mozzarella on thin artisan crust.", "289.00", 30, true, "/images/products/dish-157-spinach-ricotta-pizza.jpg");
        upsert(pizza, "Peri-Peri Paneer Pizza", "Fiery peri-peri paneer cubes, red bell peppers, and melted cheese.", "289.00", 35, true, "/images/products/dish-158-peri-peri-paneer-pizza.jpg");
        upsert(pizza, "Meat Lovers Feast Pizza", "Pepperoni, BBQ chicken, chicken sausage, and extra mozzarella.", "369.00", 25, false, "/images/products/dish-159-meat-lovers-feast-pizza.jpg");

        // ───────── Biryani and Rice (10) ─────────
        upsert(biryani, "Lucknowi Awadi Biryani", "Delicate saffron and rose-water scented basmati rice with tender chicken.", "289.00", 35, false, "/images/products/dish-160-lucknowi-awadi-biryani.jpg");
        upsert(biryani, "Kolkata Chicken Biryani", "Fragrant biryani with spiced chicken, golden potato, and boiled egg.", "269.00", 40, false, "/images/products/dish-161-kolkata-chicken-biryani.jpg");
        upsert(biryani, "Subz Dum Biryani", "Slow-cooked mixed vegetables and paneer in aromatic sealed pot.", "209.00", 45, true, "/images/products/dish-162-subz-dum-biryani.jpg");
        upsert(biryani, "Jeera Rice", "Fluffy long-grain basmati rice tempered with roasted cumin and ghee.", "139.00", 70, true, "/images/products/dish-163-jeera-rice.jpg");
        upsert(biryani, "Chicken Fried Rice", "Wok-tossed basmati rice with chicken strips, egg, and soy sauce.", "199.00", 50, false, "/images/products/dish-164-chicken-fried-rice.jpg");
        upsert(biryani, "Egg Fried Rice", "Fluffy scrambled eggs wok-tossed with rice, spring onion, and pepper.", "169.00", 55, false, "/images/products/dish-165-egg-fried-rice.jpg");
        upsert(biryani, "Curd Rice", "Cooling South Indian yogurt rice tempered with mustard, curry leaves, and pomegranate.", "139.00", 60, true, "/images/products/dish-166-curd-rice.jpg");
        upsert(biryani, "Rajma Chawal Bowl", "Comforting Punjabi red kidney bean curry served over steamed basmati.", "179.00", 50, true, "/images/products/dish-167-rajma-chawal-bowl.jpg");
        upsert(biryani, "Dal Khichdi Tadka", "Wholesome lentil-rice khichdi finished with smoky garlic ghee tadka.", "169.00", 55, true, "/images/products/dish-168-dal-khichdi-tadka.jpg");
        upsert(biryani, "Mutton Keema Pulao", "Fragrant basmati rice cooked with spiced minced mutton and green peas.", "319.00", 25, false, "/images/products/dish-169-mutton-keema-pulao.jpg");

        // ───────── Starters (10) ─────────
        upsert(starters, "Chilli Paneer Dry", "Crispy cottage cheese tossed with bell peppers, onions, and chilli soy.", "209.00", 45, true, "/images/products/dish-170-chilli-paneer-dry.jpg");
        upsert(starters, "Chilli Chicken Dry", "Crispy fried chicken chunks wok-tossed in spicy garlic chilli sauce.", "229.00", 40, false, "/images/products/dish-171-chilli-chicken-dry.jpg");
        upsert(starters, "Veg Manchurian Dry", "Crispy vegetable balls tossed in tangy ginger-garlic Manchurian glaze.", "169.00", 50, true, "/images/products/dish-172-veg-manchurian-dry.jpg");
        upsert(starters, "Peri-Peri French Fries", "Crispy fries dusted with zesty African peri-peri spice and cheese dip.", "119.00", 70, true, "/images/products/dish-173-peri-peri-french-fries.jpg");
        upsert(starters, "Cheese Garlic Bread", "Toasted baguette slices loaded with melted mozzarella and herb butter.", "149.00", 55, true, "/images/products/dish-174-cheese-garlic-bread.jpg");
        upsert(starters, "Crispy Baby Corn", "Golden batter-fried baby corn tossed in sweet and spicy schezwan glaze.", "179.00", 45, true, "/images/products/dish-175-crispy-baby-corn.jpg");
        upsert(starters, "Chicken Lollipop", "Frenched chicken wings marinated and fried crisp, served with schezwan dip.", "239.00", 40, false, "/images/products/dish-176-chicken-lollipop.jpg");
        upsert(starters, "Onion Rings", "Golden beer-battered crispy onion rings served with smoky ranch dip.", "129.00", 60, true, "/images/products/dish-177-onion-rings.jpg");
        upsert(starters, "Jalapeno Cheese Poppers", "Crispy crumb-coated molten cheddar and jalapeno bites.", "159.00", 50, true, "/images/products/dish-178-jalapeno-cheese-poppers.jpg");
        upsert(starters, "Prawn Tempura", "Lightly battered crispy golden prawns served with sweet chilli sauce.", "279.00", 30, false, "/images/products/dish-179-prawn-tempura.jpg");

        // ───────── Desserts (10) ─────────
        upsert(desserts, "Gajar Ka Halwa", "Warm slow-cooked carrot pudding enriched with khoya, ghee, and almonds.", "139.00", 40, true, "/images/products/dish-180-gajar-ka-halwa.jpg");
        upsert(desserts, "Moong Dal Halwa", "Rich roasted lentil dessert simmered in pure ghee and saffron.", "149.00", 35, true, "/images/products/dish-181-moong-dal-halwa.jpg");
        upsert(desserts, "Matka Kulfi", "Creamy traditional malai kulfi served in an earthen clay pot with pistachios.", "109.00", 50, true, "/images/products/dish-182-matka-kulfi.jpg");
        upsert(desserts, "Jalebi with Rabri", "Crisp golden saffron jalebis paired with chilled thickened sweet rabri.", "129.00", 45, true, "/images/products/dish-183-jalebi-with-rabri.jpg");
        upsert(desserts, "Belgian Waffle", "Crispy golden waffle drizzled with melted Nutella and vanilla ice cream.", "169.00", 40, true, "/images/products/dish-184-belgian-waffle.jpg");
        upsert(desserts, "Biscoff Cheesecake", "Creamy no-bake cheesecake topped with Lotus Biscoff spread and crumbs.", "199.00", 30, true, "/images/products/dish-185-biscoff-cheesecake.jpg");
        upsert(desserts, "Sizzling Brownie", "Hot chocolate brownie on a sizzler plate with vanilla scoop and fudge.", "189.00", 30, true, "/images/products/dish-186-sizzling-brownie.jpg");
        upsert(desserts, "Blueberry Cheesecake", "Velvety baked cheesecake crowned with tangy wild blueberry compote.", "189.00", 30, true, "/images/products/dish-187-blueberry-cheesecake.jpg");
        upsert(desserts, "Mango Falooda", "Chilled rose-mango milk layered with vermicelli, sabja seeds, and ice cream.", "149.00", 40, true, "/images/products/dish-188-mango-falooda.jpg");
        upsert(desserts, "Shahi Tukda", "Crisp ghee-fried bread soaked in saffron syrup and topped with rabri.", "139.00", 35, true, "/images/products/dish-189-shahi-tukda.jpg");

        // ───────── Beverages (5) ─────────
        upsert(beverages, "KitKat Thick Shake", "Creamy chocolate shake blended with crunchy KitKat wafers.", "149.00", 45, true, "/images/products/dish-190-kitkat-thick-shake.jpg");
        upsert(beverages, "Strawberry Milkshake", "Fresh strawberry puree blended with chilled milk and vanilla ice cream.", "139.00", 50, true, "/images/products/dish-191-strawberry-milkshake.jpg");
        upsert(beverages, "Aam Panna Cooler", "Tangy roasted raw mango cooler spiced with black salt and cumin.", "79.00", 65, true, "/images/products/dish-192-aam-panna-cooler.jpg");
        upsert(beverages, "Masala Chaas", "Refreshing spiced buttermilk tempered with mint, cumin, and ginger.", "59.00", 75, true, "/images/products/dish-193-masala-chaas.jpg");
        upsert(beverages, "Hazelnut Cold Coffee", "Rich espresso blended with roasted hazelnut syrup and chilled milk.", "139.00", 55, true, "/images/products/dish-194-hazelnut-cold-coffee.jpg");

        // ───────── Indian Curries (5) ─────────
        upsert(curries, "Shahi Paneer", "Royal Mughlai cottage cheese curry in rich saffron cashew cream gravy.", "239.00", 40, true, "/images/products/dish-195-shahi-paneer.jpg");
        upsert(curries, "Dal Tadka", "Comforting yellow lentils tempered with cumin, garlic, and red chillies.", "159.00", 60, true, "/images/products/dish-196-dal-tadka.jpg");
        upsert(curries, "Chicken Korma", "Mildly spiced creamy chicken curry cooked with yogurt and fried onions.", "269.00", 35, false, "/images/products/dish-197-chicken-korma.jpg");
        upsert(curries, "Matar Paneer", "Soft paneer and sweet green peas simmered in homestyle tomato gravy.", "209.00", 45, true, "/images/products/dish-198-matar-paneer.jpg");
        upsert(curries, "Aloo Gobi Masala", "Cauliflower florets and potatoes sautéed with turmeric, ginger, and spices.", "169.00", 55, true, "/images/products/dish-199-aloo-gobi-masala.jpg");

        log.info("HundredMoreMenuSeeder: 100 additional food items verified and seeded.");
    }

    private Category getOrCreateCat(String name) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new Category(name)));
    }

    private void upsert(Category cat, String name, String desc, String priceStr,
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
