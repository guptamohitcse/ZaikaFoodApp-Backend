-- Seed Zaika Categories, 24 Realistic Products (Pizza, Burgers, Mains/Pasta), Images, Variants, Add-ons, and Coupons

INSERT IGNORE INTO catalog_categories (id, name, slug, description, display_order) VALUES
(1, 'Pizza', 'pizza', '48-hour cold-fermented sourdough pizzas baked at 850F.', 1),
(2, 'Burgers', 'burgers', 'Dry-aged smash patties and crisp brioche stacks.', 2),
(3, 'Mains & Pasta', 'mains-pasta', 'Hand-rolled pasta, coastal plates, and slow-simmered mains.', 3);

INSERT IGNORE INTO catalog_products (
    id, category_id, name, slug, short_descriptor, description, ingredients, allergens,
    calories, protein_g, carbs_g, fat_g, prep_time_min, spice_level, is_veg, price, compare_at_price,
    stock_qty, is_available, rating_avg, rating_count
) VALUES
-- PIZZAS (8)
(1, 1, 'Truffle Diavola Sourdough', 'truffle-diavola-sourdough', 'Wild honey, spicy salami & charred crust',
 'Wood-fired sourdough pizza topped with San Marzano DOP tomato, fior di latte, Calabrian salami, and wildflower chilli honey.',
 'Sourdough flour, San Marzano tomato, fior di latte, Calabrian salami, chilli honey, basil', 'Gluten, Dairy',
 780, 32, 82, 34, 22, 'MEDIUM', 0, 549.00, 629.00, 40, 1, 4.90, 48),
(2, 1, 'Burrata Margherita Classica', 'burrata-margherita-classica', 'Creamy Pugliese burrata & sweet basil',
 'Hand-stretched 48-hour dough finished tableside with a whole fresh burrata, cold-pressed olive oil, and torn basil leaves.',
 'Sourdough flour, San Marzano tomato, Pugliese burrata, extra virgin olive oil, basil', 'Gluten, Dairy',
 690, 26, 78, 28, 18, 'MILD', 1, 479.00, NULL, 55, 1, 4.85, 62),
(3, 1, 'Wild Mushroom & Thyme Bianca', 'wild-mushroom-thyme-bianca', 'Roasted porcini, fontina & garlic confit',
 'White-sauce sourdough pie layered with roasted cremini and porcini mushrooms, aged fontina, thyme, and black truffle oil.',
 'Sourdough flour, fontina, mozzarella, porcini mushrooms, garlic confit, thyme, truffle oil', 'Gluten, Dairy',
 710, 25, 74, 31, 20, 'MILD', 1, 529.00, 589.00, 35, 1, 4.80, 39),
(4, 1, 'Smoked Paneer Makhani Pie', 'smoked-paneer-makhani-pie', 'Tandoor-charred paneer & spiced makhani',
 'Charred cottage cheese cubes over slow-simmered tomato makhani reduction, pickled red onions, and coriander.',
 'Sourdough flour, paneer, tomato makhani gravy, mozzarella, red onion, coriander', 'Gluten, Dairy',
 760, 29, 80, 33, 22, 'MEDIUM', 1, 499.00, NULL, 45, 1, 4.75, 51),
(5, 1, 'Prawn Pesto & Charred Lemon', 'prawn-pesto-charred-lemon', 'Tiger prawns, basil pesto & pine nuts',
 'Coastal tiger prawns seared in garlic butter over genovese basil pesto, blistered cherry tomatoes, and aged parmesan.',
 'Sourdough flour, tiger prawns, basil pesto, pine nuts, cherry tomatoes, parmesan', 'Gluten, Dairy, Shellfish, Tree Nuts',
 720, 36, 72, 29, 24, 'MILD', 0, 629.00, 699.00, 28, 1, 4.88, 27),
(6, 1, 'Jalapeno Chicken Firebrand', 'jalapeno-chicken-firebrand', 'Roasted chicken, pickled jalapeno & smoked gouda',
 'Fiery wood-fired pie with harissa-glazed chicken, pickled jalapenos, red paprika, and smoked gouda.',
 'Sourdough flour, harissa chicken, smoked gouda, jalapenos, red onion, tomato base', 'Gluten, Dairy',
 790, 38, 76, 32, 22, 'HOT', 0, 569.00, NULL, 42, 1, 4.78, 34),
(7, 1, 'Four Cheese & Roasted Garlic', 'four-cheese-roasted-garlic', 'Mozzarella, gorgonzola, fontina & parmigiano',
 'Rich quartet of Italian cheeses balanced with sweet roasted garlic cloves, cracked black pepper, and oregano.',
 'Sourdough flour, mozzarella, gorgonzola, fontina, parmigiano, roasted garlic', 'Gluten, Dairy',
 820, 34, 75, 40, 19, 'MILD', 1, 539.00, NULL, 38, 1, 4.82, 44),
(8, 1, 'Pepperoni Hot Honey Crunch', 'pepperoni-hot-honey-crunch', 'Double-cup pepperoni & sesame crust',
 'Crisp cupped pepperoni layered generously over aged mozzarella with a toasted sesame rim and hot honey drizzle.',
 'Sourdough flour, pork pepperoni, mozzarella, sesame seeds, chilli honey', 'Gluten, Dairy, Sesame',
 840, 35, 79, 41, 20, 'MEDIUM', 0, 589.00, 649.00, 50, 1, 4.92, 71),

-- BURGERS (8)
(9, 2, 'Zaika Double Smash', 'zaika-double-smash', 'Two seared patties, aged cheddar & house sauce',
 'Two lace-edged smashed patties seared on cast iron with double aged cheddar, crisp butterhead lettuce, and pickled relish.',
 'Brioche bun, double patty, aged cheddar, lettuce, tomato, house sauce', 'Gluten, Dairy, Egg',
 740, 42, 48, 41, 16, 'MILD', 0, 389.00, 439.00, 60, 1, 4.91, 84),
(10, 2, 'Truffle Swiss Mushroom Melt', 'truffle-swiss-mushroom-melt', 'Caramelized porcini, Swiss emmental & aioli',
 'Juicy seared patty crowned with thyme-butter mushrooms, melted Swiss emmental, and black truffle garlic aioli.',
 'Brioche bun, patty, Swiss cheese, cremini mushrooms, truffle aioli, rocket', 'Gluten, Dairy, Egg',
 710, 37, 46, 39, 18, 'MILD', 0, 429.00, NULL, 40, 1, 4.84, 38),
(11, 2, 'Crispy Peri-Peri Chicken Stack', 'crispy-peri-peri-chicken-stack', 'Buttermilk fried thigh, slaw & smoky mayo',
 '24-hour buttermilk-brined chicken thigh fried golden, tossed in African bird-eye peri-peri glaze with crunchy slaw.',
 'Brioche bun, buttermilk chicken, peri-peri glaze, cabbage slaw, pickled gherkins', 'Gluten, Dairy, Egg',
 680, 35, 54, 33, 17, 'HOT', 0, 359.00, 399.00, 52, 1, 4.80, 57),
(12, 2, 'Black Bean & Avocado Brioche', 'black-bean-avocado-brioche', 'Smoky bean patty, smashed avocado & chipotle',
 'Char-grilled black bean and roasted corn patty topped with smashed Hass avocado, cheddar, and smoky chipotle crema.',
 'Brioche bun, black bean patty, avocado, cheddar, chipotle crema, lettuce', 'Gluten, Dairy',
 560, 21, 58, 24, 16, 'MEDIUM', 1, 329.00, NULL, 48, 1, 4.72, 29),
(13, 2, 'Teriyaki Glazed Umami Burger', 'teriyaki-glazed-umami-burger', 'Soy-mirin glaze, charred pineapple & sesame',
 'Seared patty lacquered with house-reduced teriyaki, charred pineapple ring, crispy shallots, and wasabi mayo.',
 'Sesame brioche, patty, teriyaki glaze, pineapple, crispy shallots, wasabi mayo', 'Gluten, Soy, Sesame, Egg',
 670, 34, 56, 31, 18, 'MILD', 0, 399.00, NULL, 36, 1, 4.76, 33),
(14, 2, 'Paneer Tikka Crunch Burger', 'paneer-tikka-crunch-burger', 'Tandoori paneer slab & mint-tamarind slaw',
 'Thick-cut paneer marinated in Kashmiri chilli and yogurt, crisped on the plancha with mint-coriander chutney.',
 'Brioche bun, paneer slab, mint chutney, red onion, cheddar, lettuce', 'Gluten, Dairy',
 620, 26, 52, 32, 17, 'MEDIUM', 1, 349.00, 389.00, 44, 1, 4.79, 46),
(15, 2, 'Nashville Hot Chicken Brioche', 'nashville-hot-chicken-brioche', 'Cayenne-dipped crunch & bread-and-butter pickles',
 'Extra-crispy chicken breast basted in warm cayenne chili oil, served with cool dill pickles and honey-mustard.',
 'Brioche bun, fried chicken, cayenne oil, dill pickles, honey mustard', 'Gluten, Dairy, Egg',
 730, 38, 55, 36, 19, 'HOT', 0, 379.00, NULL, 38, 1, 4.86, 61),
(16, 2, 'Portobello & Halloumi Stack', 'portobello-halloumi-stack', 'Grilled halloumi, balsamic portobello & pesto',
 'Meaty balsamic-roasted portobello cap paired with golden grilled halloumi, roasted red pepper, and basil pesto.',
 'Brioche bun, portobello mushroom, halloumi, roasted pepper, basil pesto', 'Gluten, Dairy, Tree Nuts',
 590, 24, 49, 30, 16, 'MILD', 1, 369.00, NULL, 32, 1, 4.74, 25),

-- MAINS & PASTA (8)
(17, 3, 'Saffron Prawn Garlic Linguine', 'saffron-prawn-garlic-linguine', 'Wild tiger prawns, confit garlic & saffron butter',
 'Bronze-die linguine tossed in white wine saffron emulsion with seared tiger prawns, cherry tomatoes, and parsley.',
 'Linguine pasta, tiger prawns, saffron butter, garlic, cherry tomatoes, parsley', 'Gluten, Shellfish, Dairy',
 640, 34, 68, 22, 22, 'MEDIUM', 0, 599.00, 669.00, 35, 1, 4.93, 64),
(18, 3, 'Penne Arrabbiata Classica', 'penne-arrabbiata-classica', 'Slow-simmered San Marzano & Calabrian chilli',
 'Al dente penne rigate coated in fiery garlic-infused tomato sauce, fresh basil, and 24-month aged Parmigiano.',
 'Penne pasta, San Marzano tomato, garlic, Calabrian chilli, olive oil, parmesan', 'Gluten, Dairy',
 540, 18, 76, 16, 18, 'HOT', 1, 399.00, NULL, 55, 1, 4.77, 49),
(19, 3, 'Creamy Truffle Alfredo', 'creamy-truffle-alfredo', 'Velvety parmesan cream & cracked pepper',
 'Silky fettuccine folded into a rich butter-parmesan emulsion with roasted garlic, nutmeg, and black truffle aroma.',
 'Fettuccine, heavy cream, parmigiano reggiano, butter, black truffle oil', 'Gluten, Dairy',
 720, 22, 69, 38, 18, 'MILD', 1, 449.00, 499.00, 46, 1, 4.83, 53),
(20, 3, 'Genovese Pesto Spaghetti', 'genovese-pesto-spaghetti', 'Toasted pine nuts, sweet basil & pecorino',
 'Stone-ground basil pesto emulsified with pasta water, toasted pine nuts, blistered tomatoes, and pecorino.',
 'Spaghetti, fresh basil, pine nuts, pecorino, olive oil, cherry tomatoes', 'Gluten, Dairy, Tree Nuts',
 580, 19, 66, 26, 17, 'MILD', 1, 429.00, NULL, 42, 1, 4.79, 37),
(21, 3, 'Baked Four-Cheese Lasagna', 'baked-four-cheese-lasagna', 'Layered pasta sheets, roasted veggies & bechamel',
 'Oven-baked sheets of fresh pasta layered with herbed marinara, roasted zucchini, ricotta, mozzarella, and bechamel.',
 'Pasta sheets, ricotta, mozzarella, bechamel, marinara, zucchini, spinach', 'Gluten, Dairy',
 760, 31, 72, 36, 26, 'MILD', 1, 489.00, NULL, 30, 1, 4.86, 41),
(22, 3, 'Chicken Alfredo & Herb Roast', 'chicken-alfredo-herb-roast', 'Char-grilled rosemary chicken & parmesan cream',
 'Rosemary-marinated grilled chicken breast sliced over velvety garlic Alfredo fettuccine with cracked pepper.',
 'Fettuccine, grilled chicken, cream, parmigiano, rosemary, garlic', 'Gluten, Dairy',
 750, 44, 64, 34, 21, 'MILD', 0, 519.00, NULL, 40, 1, 4.84, 58),
(23, 3, 'Chilli Garlic Hakka Noodles', 'chilli-garlic-hakka-noodles', 'Wok-tossed noodles, crisp bell peppers & burnt garlic',
 'High-flame wok-tossed noodles with julienned vegetables, smoky burnt garlic, spring onions, and dark soy.',
 'Noodles, bell peppers, cabbage, burnt garlic, spring onion, soy sauce', 'Gluten, Soy',
 510, 14, 78, 15, 16, 'HOT', 1, 329.00, NULL, 60, 1, 4.71, 66),
(24, 3, 'Royal Dum Chicken Biryani', 'royal-dum-chicken-biryani', 'Aged basmati, saffron, caramelized onion & raita',
 'Slow-cooked dum biryani layered with saffron-infused basmati rice, spiced chicken, mint, and burani raita.',
 'Basmati rice, chicken, saffron, yogurt, caramelized onions, whole spices', 'Dairy',
 780, 39, 86, 28, 25, 'MEDIUM', 0, 449.00, 499.00, 50, 1, 4.94, 112);

-- 3+ Images per product using real food photography in /images/
INSERT IGNORE INTO catalog_product_images (product_id, image_url, alt_text, sort_order) VALUES
(1, '/images/products/pizza-1.webp', 'Truffle Diavola Sourdough overhead view', 0),
(1, '/images/products/pizza-2.webp', 'Truffle Diavola blistered crust detail', 1),
(1, '/images/products/pizza-3.webp', 'Truffle Diavola served on dark slate', 2),
(2, '/images/products/pizza-2.webp', 'Burrata Margherita Classica', 0),
(2, '/images/products/pizza-4.webp', 'Burrata Margherita fresh basil', 1),
(2, '/images/products/pizza-1.webp', 'Burrata Margherita wood-fired', 2),
(3, '/images/products/dish-extra-6-truffle-mushroom-pizza.jpg', 'Wild Mushroom & Thyme Bianca', 0),
(3, '/images/products/pizza-5.webp', 'Wild Mushroom Bianca slice', 1),
(3, '/images/products/pizza-6.webp', 'Wild Mushroom Bianca crust', 2),
(4, '/images/products/dish-extra-9-paneer-makhani-pizza.jpg', 'Smoked Paneer Makhani Pie', 0),
(4, '/images/products/pizza-7.webp', 'Smoked Paneer Makhani detail', 1),
(4, '/images/products/pizza-8.webp', 'Smoked Paneer Makhani baked', 2),
(5, '/images/products/dish-extra-7-prawn-pesto-pizza.jpg', 'Prawn Pesto & Charred Lemon', 0),
(5, '/images/products/pizza-3.webp', 'Prawn Pesto close-up', 1),
(5, '/images/products/pizza-4.webp', 'Prawn Pesto wood-fired', 2),
(6, '/images/products/dish-extra-8-spicy-jalapeno-chicken-pizza.jpg', 'Jalapeno Chicken Firebrand', 0),
(6, '/images/products/pizza-5.webp', 'Jalapeno Chicken slice', 1),
(6, '/images/products/pizza-1.webp', 'Jalapeno Chicken crust', 2),
(7, '/images/products/pizza-6.webp', 'Four Cheese & Roasted Garlic', 0),
(7, '/images/products/pizza-2.webp', 'Four Cheese molten', 1),
(7, '/images/products/pizza-7.webp', 'Four Cheese baked', 2),
(8, '/images/products/pizza-8.webp', 'Pepperoni Hot Honey Crunch', 0),
(8, '/images/hero/pizza.png', 'Pepperoni Hot Honey whole pie', 1),
(8, '/images/products/pizza-1.webp', 'Pepperoni Hot Honey slice', 2),

(9, '/images/products/burger-1.webp', 'Zaika Double Smash Burger', 0),
(9, '/images/hero/burger.png', 'Zaika Double Smash cut-out', 1),
(9, '/images/products/burger-2.webp', 'Zaika Double Smash plated', 2),
(10, '/images/products/dish-extra-5-mushroom-melt-burger.jpg', 'Truffle Swiss Mushroom Melt', 0),
(10, '/images/products/burger-3.webp', 'Truffle Swiss Mushroom Melt side', 1),
(10, '/images/products/burger-4.webp', 'Truffle Swiss Mushroom Melt bun', 2),
(11, '/images/products/burger-3.webp', 'Crispy Peri-Peri Chicken Stack', 0),
(11, '/images/products/burger-5.webp', 'Crispy Peri-Peri Chicken close-up', 1),
(11, '/images/products/burger-6.webp', 'Crispy Peri-Peri Chicken slaw', 2),
(12, '/images/products/dish-extra-3-black-bean-veggie-burger.jpg', 'Black Bean & Avocado Brioche', 0),
(12, '/images/products/burger-7.webp', 'Black Bean & Avocado side', 1),
(12, '/images/products/burger-8.webp', 'Black Bean & Avocado detail', 2),
(13, '/images/products/dish-extra-4-teriyaki-glazed-burger.jpg', 'Teriyaki Glazed Umami Burger', 0),
(13, '/images/products/burger-2.webp', 'Teriyaki Glazed Umami side', 1),
(13, '/images/products/burger-4.webp', 'Teriyaki Glazed Umami close-up', 2),
(14, '/images/products/burger-5.webp', 'Paneer Tikka Crunch Burger', 0),
(14, '/images/products/burger-6.webp', 'Paneer Tikka Crunch side', 1),
(14, '/images/products/burger-1.webp', 'Paneer Tikka Crunch plated', 2),
(15, '/images/products/burger-7.webp', 'Nashville Hot Chicken Brioche', 0),
(15, '/images/products/burger-3.webp', 'Nashville Hot Chicken close-up', 1),
(15, '/images/products/burger-8.webp', 'Nashville Hot Chicken plated', 2),
(16, '/images/products/burger-8.webp', 'Portobello & Halloumi Stack', 0),
(16, '/images/products/burger-4.webp', 'Portobello & Halloumi side', 1),
(16, '/images/products/burger-6.webp', 'Portobello & Halloumi detail', 2),

(17, '/images/products/dish-113-prawn-garlic-spaghetti.jpg', 'Saffron Prawn Garlic Linguine', 0),
(17, '/images/products/dish-108-pesto-spaghetti.jpg', 'Saffron Prawn Linguine plated', 1),
(17, '/images/products/noodles-1.jpg', 'Saffron Prawn Linguine twirl', 2),
(18, '/images/products/dish-104-penne-arrabbiata.jpg', 'Penne Arrabbiata Classica', 0),
(18, '/images/products/dish-106-pink-sauce-veg-pasta.jpg', 'Penne Arrabbiata close-up', 1),
(18, '/images/products/dish-105-creamy-alfredo-pasta.jpg', 'Penne Arrabbiata bowl', 2),
(19, '/images/products/dish-105-creamy-alfredo-pasta.jpg', 'Creamy Truffle Alfredo', 0),
(19, '/images/products/dish-109-mac-and-cheese-bake.jpg', 'Creamy Truffle Alfredo detail', 1),
(19, '/images/products/dish-107-chicken-alfredo-pasta.jpg', 'Creamy Truffle Alfredo bowl', 2),
(20, '/images/products/dish-108-pesto-spaghetti.jpg', 'Genovese Pesto Spaghetti', 0),
(20, '/images/products/dish-113-prawn-garlic-spaghetti.jpg', 'Genovese Pesto Spaghetti close-up', 1),
(20, '/images/products/dish-104-penne-arrabbiata.jpg', 'Genovese Pesto Spaghetti plated', 2),
(21, '/images/products/dish-114-baked-veg-lasagna.jpg', 'Baked Four-Cheese Lasagna', 0),
(21, '/images/products/dish-109-mac-and-cheese-bake.jpg', 'Baked Lasagna golden top', 1),
(21, '/images/products/dish-106-pink-sauce-veg-pasta.jpg', 'Baked Lasagna slice', 2),
(22, '/images/products/dish-107-chicken-alfredo-pasta.jpg', 'Chicken Alfredo & Herb Roast', 0),
(22, '/images/products/dish-105-creamy-alfredo-pasta.jpg', 'Chicken Alfredo close-up', 1),
(22, '/images/products/dish-108-pesto-spaghetti.jpg', 'Chicken Alfredo plated', 2),
(23, '/images/products/dish-103-chilli-garlic-noodles.jpg', 'Chilli Garlic Hakka Noodles', 0),
(23, '/images/products/dish-100-veg-hakka-noodles.jpg', 'Chilli Garlic Hakka bowl', 1),
(23, '/images/products/noodles-1.jpg', 'Chilli Garlic Hakka close-up', 2),
(24, '/images/products/biryani-1.webp', 'Royal Dum Chicken Biryani', 0),
(24, '/images/products/biryani-2.webp', 'Royal Dum Chicken Biryani pot', 1),
(24, '/images/products/biryani-3.webp', 'Royal Dum Chicken Biryani served', 2);

-- Variants for Pizzas (Regular / Medium / Large) & Burgers/Mains (Single / Combo)
INSERT IGNORE INTO catalog_variants (product_id, name, price_delta, is_default)
SELECT id, 'Regular (10")', 0.00, 1 FROM catalog_products WHERE category_id = 1;
INSERT IGNORE INTO catalog_variants (product_id, name, price_delta, is_default)
SELECT id, 'Medium (12")', 140.00, 0 FROM catalog_products WHERE category_id = 1;
INSERT IGNORE INTO catalog_variants (product_id, name, price_delta, is_default)
SELECT id, 'Large (14")', 260.00, 0 FROM catalog_products WHERE category_id = 1;

INSERT IGNORE INTO catalog_variants (product_id, name, price_delta, is_default)
SELECT id, 'Standard', 0.00, 1 FROM catalog_products WHERE category_id IN (2, 3);
INSERT IGNORE INTO catalog_variants (product_id, name, price_delta, is_default)
SELECT id, 'Chef Meal (+Drink & Side)', 120.00, 0 FROM catalog_products WHERE category_id IN (2, 3);

-- Add-ons
INSERT IGNORE INTO catalog_addons (product_id, name, price, is_veg)
SELECT id, 'Extra Burrata / Aged Cheddar', 89.00, 1 FROM catalog_products WHERE category_id IN (1, 2);
INSERT IGNORE INTO catalog_addons (product_id, name, price, is_veg)
SELECT id, 'Black Truffle Oil Drizzle', 69.00, 1 FROM catalog_products;
INSERT IGNORE INTO catalog_addons (product_id, name, price, is_veg)
SELECT id, 'Garlic Herb Dip', 39.00, 1 FROM catalog_products;

-- Coupons
INSERT IGNORE INTO catalog_coupons (code, discount_type, discount_value, min_order_amount, max_discount, active) VALUES
('ZAIKA20', 'PERCENT', 20.00, 399.00, 150.00, 1),
('FIRST50', 'FLAT', 50.00, 299.00, 50.00, 1);
