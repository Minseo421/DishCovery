package com.example.dishcovery;

import android.app.Activity;
import android.app.ListActivity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.dishcovery.adaptors.RecipeAdaptor;
import com.example.dishcovery.databinding.ActivityMainBinding;
import com.example.dishcovery.models.Category;
import com.example.dishcovery.models.Recipe;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private RecipeAdaptor adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.main, (v, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                });

        /*
        * FOLLOWING IS JUST DUMMY DATA FOR TESTING
        * TODO: replace with firestore data
        * */
        List<Recipe> dummy = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            dummy.add(new Recipe(
                    "name"+i,
                    "A yummy sample dish #" + i,
                    Collections.singletonList(""),  // placeholder ingredients
                    Collections.singletonList(""),  // placeholder steps
                    Collections.singletonList(""),  // placeholder imageUrl
                    "category"+i,
                    "easy",
                    30,
                    i
            ));
        }
        adapter = new RecipeAdaptor(dummy);

        binding.rvTopPicks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTopPicks.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        seedRecipesIfEmpty();
    }

    public void onCategoryClicked(View view) {
        String categoryName = view.getTag().toString();
        onCategorySelected(new Category(categoryName));
    }

    private void onCategorySelected(Category category) {
        // TODO: launch ListActivity with this category
        Toast.makeText(this, category.getName().toUpperCase(), Toast.LENGTH_SHORT).show();

        // 1. Create an Intent to start ListActivity
        Intent intent = new Intent(this, CategoryActivity.class);

        // 2. Put the Category’s ID (or name) as an extra
        //    For example, if Category has getId() (a String):
        //intent.putExtra("categoryId", category.getId());
        intent.putExtra("categoryName", category.getName());

        // 3. Launch ListActivity
        startActivity(intent);
    }

    private void seedRecipesIfEmpty() {
        // 1) Check if there are any recipes already
        db.collection("recipes")
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        // No recipes yet—time to seed
                        seedRecipes();
                    }
                });
    }

    private void seedRecipes() {
        // 2) Create your list of Recipe objects
        List<Recipe> sample = new ArrayList<>();

        sample.add(new Recipe(
                "Spaghetti Carbonara",
                "Classic Roman pasta with creamy egg sauce and pancetta.",
                Arrays.asList("200g spaghetti", "100g pancetta", "2 eggs", "50g grated parmesan", "1 clove garlic", "Salt", "Black pepper"),
                Arrays.asList("Cook spaghetti", "Fry pancetta & garlic", "Beat eggs & parmesan", "Combine everything off heat", "Season"),
                Arrays.asList("image_italian1a.jpg", "image_italian1b.jpg", "image_italian1c.jpg"),
                "CAT_Italian",
                "medium",
                25,
                0
        ));

        sample.add(new Recipe(
                "Margherita Pizza",
                "Wood-fired pizza with tomato, mozzarella, and basil.",
                Arrays.asList("1 pizza dough", "100g mozzarella", "80g tomato sauce", "Fresh basil", "Olive oil", "Salt"),
                Arrays.asList("Spread sauce on dough", "Top with mozzarella",  "Bake", "Add basil and drizzle olive oil"),
                Arrays.asList("image_italian2a.jpg", "image_italian2b.jpg", "image_italian2c.jpg"),
                "CAT_Italian",
                "easy",
                20,
                0
        ));

        sample.add(new Recipe(
                "Lasagna",
                "Layered pasta with rich meat sauce and béchamel.",
                Arrays.asList("200g lasagna sheets", "400g beef mince", "300g tomato passata", "200g ricotta", "100g mozzarella", "1 onion", "1 egg", "Salt", "Pepper"),
                Arrays.asList("Cook beef & onion", "add passata", "Layer with pasta, ricotta, mozzarella", "Bake"),
                Arrays.asList("image_italian3a.jpg", "image_italian3b.jpg", "image_italian3c.jpg"),
                "CAT_Italian",
                "medium",
                60,
                0
        ));

        sample.add(new Recipe(
                "Risotto alla Milanese",
                "Creamy risotto flavored with saffron and parmesan.",
                Arrays.asList("200g arborio rice", "1L chicken stock", "50g butter", "1 onion", "0.1g saffron", "50g parmesan", "Salt"),
                Arrays.asList("Sauté onion", "Add rice, toast", "Add stock gradually", "Stir in saffron and cheese"),
                Arrays.asList("image_italian4a.jpg", "image_italian4b.jpg", "image_italian4c.jpg"),
                "CAT_Italian",
                "medium",
                40,
                0
        ));

        sample.add(new Recipe(
                "Penne all'Arrabbiata",
                "Spicy tomato pasta with garlic and chili.",
                Arrays.asList("200g penne", "300g tomato passata", "2 cloves garlic", "1 chili", "Olive oil", "Parsley", "Salt"),
                Arrays.asList("Cook pasta", "Sauté garlic and chili, add passata", "Toss with pasta"),
                Arrays.asList("image_italian5a.jpg", "image_italian5b.jpg", "image_italian5c.jpg"),
                "CAT_Italian",
                "easy",
                20,
                0
        ));

        sample.add(new Recipe(
                "Eggplant Parmigiana",
                "Baked eggplant with tomato sauce and cheese.",
                Arrays.asList("2 eggplants", "300g tomato sauce", "150g mozzarella", "50g parmesan", "Basil", "Olive oil", "Salt"),
                Arrays.asList("Slice and bake eggplant", "Layer with sauce and cheese", "Bake until golden"),
                Arrays.asList("image_italian6a.jpg", "image_italian6b.jpg", "image_italian6c.jpg"),
                "CAT_Italian",
                "medium",
                45,
                0
        ));

        sample.add(new Recipe(
                "Tiramisu",
                "Classic Italian coffee-flavored dessert.",
                Arrays.asList("200g ladyfingers", "250g mascarpone", "3 eggs", "100g sugar", "200ml coffee", "Cocoa powder"),
                Arrays.asList("Dip ladyfingers in coffee", "Layer with mascarpone mix", "Chill and dust with cocoa"),
                Arrays.asList("image_italian7a.jpg", "image_italian7b.jpg", "image_italian7c.jpg"),
                "CAT_Italian",
                "easy",
                30,
                0
        ));

        sample.add(new Recipe(
                "Gnocchi al Pesto",
                "Soft potato dumplings tossed with basil pesto.",
                Arrays.asList("400g gnocchi", "50g basil pesto", "30g parmesan", "Salt", "Pepper"),
                Arrays.asList("Boil gnocchi", "Toss with pesto and sprinkle parmesan"),
                Arrays.asList("image_italian8a.jpg", "image_italian8b.jpg", "image_italian8c.jpg"),
                "CAT_Italian",
                "easy",
                15,
                0
        ));

        sample.add(new Recipe(
                "Osso Buco",
                "Braised veal shanks in tomato and white wine.",
                Arrays.asList("2 veal shanks", "200g tomatoes", "100ml white wine", "1 onion", "1 carrot", "1 celery stalk", "Parsley", "Salt", "Pepper"),
                Arrays.asList("Brown veal", "Sauté veggies", "Add wine and tomatoes", "Braise until tender"),
                Arrays.asList("image_italian9a.jpg", "image_italian9b.jpg", "image_italian9c.jpg"),
                "CAT_Italian",
                "hard",
                120,
                0
        ));

        sample.add(new Recipe(
                "Caprese Salad",
                "Fresh salad with mozzarella, tomatoes, and basil.",
                Arrays.asList("2 tomatoes", "100g mozzarella", "Fresh basil", "Olive oil", "Salt", "Pepper"),
                Arrays.asList("Slice tomatoes & mozzarella", "Layer, add basil", "Drizzle oil and season"),
                Arrays.asList("image_italian10a.jpg", "image_italian10b.jpg", "image_italian10c.jpg"),
                "CAT_Italian",
                "easy",
                10,
                0
        ));

        sample.add(new Recipe(
                "Pad Thai",
                "Stir-fried rice noodles with prawns, eggs, and peanuts.",
                Arrays.asList("200g rice noodles", "100g prawns", "2 eggs", "50g bean sprouts", "2 tbsp fish sauce", "1 tbsp tamarind", "20g peanuts"),
                Arrays.asList("Soak noodles", "Stir-fry prawns & eggs, add noodles and sauce", "Top with sprouts and peanuts"),
                Arrays.asList("image_thai1a.jpg", "image_thai1b.jpg", "image_thai1c.jpg"),
                "CAT_Thai",
                "medium",
                25,
                0
        ));

        sample.add(new Recipe(
                "Green Curry",
                "Spicy coconut curry with chicken and vegetables.",
                Arrays.asList("300g chicken", "2 tbsp green curry paste", "400ml coconut milk", "100g eggplant", "50g bamboo shoots", "Basil", "Fish sauce"),
                Arrays.asList("Fry curry paste, add chicken", "Pour in coconut milk & veggies", "Simmer", "Finish with basil"),
                Arrays.asList("image_thai2a.jpg", "image_thai2b.jpg", "image_thai2c.jpg"),
                "CAT_Thai",
                "medium",
                35,
                0
        ));

        sample.add(new Recipe(
                "Tom Yum Soup",
                "Hot and sour soup with prawns and lemongrass.",
                Arrays.asList("150g prawns", "500ml chicken stock", "2 stalks lemongrass", "2 kaffir lime leaves", "3 chilies", "50g mushrooms", "Lime", "Fish sauce"),
                Arrays.asList("Boil stock with aromatics", "Add prawns & mushrooms", "Season with lime and fish sauce"),
                Arrays.asList("image_thai3a.jpg", "image_thai3b.jpg", "image_thai3c.jpg"),
                "CAT_Thai",
                "easy",
                20,
                0
        ));

        sample.add(new Recipe(
                "Thai Basil Chicken",
                "Savory stir-fry with chicken, basil, and chilies.",
                Arrays.asList("250g chicken mince", "2 cloves garlic", "2 chilies", "1 tbsp soy sauce", "1 tbsp oyster sauce", "Basil", "Oil"),
                Arrays.asList("Fry garlic & chili", "Add chicken & sauces", "Stir in basil at end"),
                Arrays.asList("image_thai4a.jpg", "image_thai4b.jpg", "image_thai4c.jpg"),
                "CAT_Thai",
                "easy",
                15,
                0
        ));

        sample.add(new Recipe(
                "Massaman Curry",
                "Rich curry with beef, potatoes, and peanuts.",
                Arrays.asList("300g beef", "2 tbsp massaman curry paste", "400ml coconut milk", "2 potatoes", "30g peanuts", "1 onion", "Fish sauce"),
                Arrays.asList("Brown beef", "Add paste, coconut milk, potatoes, peanuts, and simmer until tender."),
                Arrays.asList("image_thai5a.jpg", "image_thai5b.jpg", "image_thai5c.jpg"),
                "CAT_Thai",
                "hard",
                90,
                0
        ));

        sample.add(new Recipe(
                "Som Tum",
                "Refreshing green papaya salad with peanuts and chili.",
                Arrays.asList("200g green papaya", "1 carrot", "2 chilies", "2 tbsp fish sauce", "20g peanuts", "Cherry tomatoes", "Lime"),
                Arrays.asList("Shred papaya and carrot", "Pound with chili, tomatoes, peanuts", "Dress with lime and fish sauce"),
                Arrays.asList("image_thai6a.jpg", "image_thai6b.jpg", "image_thai6c.jpg"),
                "CAT_Thai",
                "easy",
                15,
                0
        ));

        sample.add(new Recipe(
                "Pad See Ew",
                "Wide rice noodles stir-fried with soy sauce and Chinese broccoli.",
                Arrays.asList("200g wide rice noodles", "100g beef or chicken", "2 tbsp soy sauce", "100g Chinese broccoli", "2 eggs", "Garlic", "Oil"),
                Arrays.asList("Stir-fry garlic, meat, and broccoli", "Add eggs, then noodles and sauce", "Toss well"),
                Arrays.asList("image_thai7a.jpg", "image_thai7b.jpg", "image_thai7c.jpg"),
                "CAT_Thai",
                "medium",
                20,
                0
        ));

        sample.add(new Recipe(
                "Red Curry",
                "Aromatic red curry with chicken and vegetables.",
                Arrays.asList("300g chicken", "2 tbsp red curry paste", "400ml coconut milk", "100g bamboo shoots", "Bell pepper", "Basil", "Fish sauce"),
                Arrays.asList("Cook paste", "Add chicken, coconut milk, and veggies", "Simmer", "Finish with basil."),
                Arrays.asList("image_thai8a.jpg", "image_thai8b.jpg", "image_thai8c.jpg"),
                "CAT_Thai",
                "medium",
                30,
                0
        ));

        sample.add(new Recipe(
                "Thai Fried Rice",
                "Fragrant fried rice with egg and vegetables.",
                Arrays.asList("200g jasmine rice", "1 egg", "1 carrot", "2 tbsp soy sauce", "50g peas", "Spring onion", "Oil"),
                Arrays.asList("Fry egg, then add rice and veggies", "Season with soy sauce"),
                Arrays.asList("image_thai9a.jpg", "image_thai9b.jpg", "image_thai9c.jpg"),
                "CAT_Thai",
                "easy",
                15,
                0
        ));

        sample.add(new Recipe(
                "Mango Sticky Rice",
                "Sweet coconut sticky rice served with fresh mango.",
                Arrays.asList("200g glutinous rice", "200ml coconut milk", "2 tbsp sugar", "1 ripe mango", "Pinch salt"),
                Arrays.asList("Steam rice", "Mix with sweetened coconut milk", "Serve with sliced mango"),
                Arrays.asList("image_thai10a.jpg", "image_thai10b.jpg", "image_thai10c.jpg"),
                "CAT_Thai",
                "easy",
                40,
                0
        ));

        sample.add(new Recipe(
                "Bibimbap",
                "Rice bowl topped with vegetables, beef, and egg.",
                Arrays.asList("200g rice", "100g beef mince", "1 carrot", "50g spinach", "1 zucchini", "1 egg", "2 tbsp gochujang", "Sesame oil"),
                Arrays.asList("Cook rice", "Sauté vegetables and beef", "Top rice with toppings, add fried egg and sauce"),
                Arrays.asList("image_korean1a.jpg", "image_korean1b.jpg", "image_korean1c.jpg"),
                "CAT_Korean",
                "medium",
                30,
                0
        ));

        sample.add(new Recipe(
                "Kimchi Jjigae",
                "Spicy kimchi stew with tofu and pork.",
                Arrays.asList("200g kimchi", "100g pork belly", "200g tofu", "500ml stock", "1 onion", "1 tbsp gochugaru", "1 tbsp soy sauce"),
                Arrays.asList("Fry pork and onion", "Add kimchi and gochugaru", "Pour stock, simmer", "Add tofu at end"),
                Arrays.asList("image_korean2a.jpg", "image_korean2b.jpg", "image_korean2c.jpg"),
                "CAT_Korean",
                "easy",
                30,
                0
        ));

        sample.add(new Recipe(
                "Bulgogi",
                "Marinated grilled beef with sweet and savory flavors.",
                Arrays.asList("300g beef", "2 tbsp soy sauce", "1 tbsp sugar", "1 tbsp sesame oil", "2 cloves garlic", "1/2 onion", "Pepper"),
                Arrays.asList("Marinate beef in sauce", "Grill or pan-fry until cooked"),
                Arrays.asList("image_korean3a.jpg", "image_korean3b.jpg", "image_korean3c.jpg"),
                "CAT_Korean",
                "easy",
                20,
                0
        ));

        sample.add(new Recipe(
                "Japchae",
                "Sweet potato glass noodles stir-fried with beef and vegetables.",
                Arrays.asList("200g glass noodles", "100g beef", "1 carrot", "1 onion", "100g spinach", "2 tbsp soy sauce", "1 tbsp sugar", "Sesame oil"),
                Arrays.asList("Cook noodles", "Stir-fry beef and veggies", "Combine with noodles and sauce"),
                Arrays.asList("image_korean4a.jpg", "image_korean4b.jpg", "image_korean4c.jpg"),
                "CAT_Korean",
                "medium",
                25,
                0
        ));

        sample.add(new Recipe(
                "Tteokbokki",
                "Chewy rice cakes in spicy gochujang sauce.",
                Arrays.asList("200g rice cakes", "1 tbsp gochujang", "1 tbsp sugar", "2 cups stock", "50g fish cakes", "2 spring onions", "Sesame seeds"),
                Arrays.asList("Simmer rice cakes in sauce and stock until soft", "Add fish cakes and garnish"),
                Arrays.asList("image_korean5a.jpg", "image_korean5b.jpg", "image_korean5c.jpg"),
                "CAT_Korean",
                "easy",
                20,
                0
        ));

        sample.add(new Recipe(
                "Samgyeopsal",
                "Grilled pork belly served with lettuce wraps.",
                Arrays.asList("300g pork belly", "Lettuce leaves", "Kimchi", "Ssamjang", "Garlic", "Salt", "Pepper"),
                Arrays.asList("Grill pork belly", "Serve with lettuce, sauces, and sides"),
                Arrays.asList("image_korean6a.jpg", "image_korean6b.jpg", "image_korean6c.jpg"),
                "CAT_Korean",
                "easy",
                20,
                0
        ));

        sample.add(new Recipe(
                "Sundubu Jjigae",
                "Silken tofu stew with spicy broth and seafood.",
                Arrays.asList("200g silken tofu", "100g seafood mix", "1 egg", "2 tbsp gochugaru", "500ml stock", "1 spring onion", "Garlic"),
                Arrays.asList("Boil broth with gochugaru, add seafood and tofu", "Simmer, crack in egg to finish"),
                Arrays.asList("image_korean7a.jpg", "image_korean7b.jpg", "image_korean7c.jpg"),
                "CAT_Korean",
                "medium",
                25,
                0
        ));

        sample.add(new Recipe(
                "Kimchi Fried Rice",
                "Spicy fried rice with kimchi, pork, and egg.",
                Arrays.asList("200g cooked rice", "100g kimchi", "50g pork", "1 egg", "1 tbsp soy sauce", "Spring onion", "Sesame oil"),
                Arrays.asList("Fry pork and kimchi", "Add rice, soy sauce, and stir", "Top with fried egg"),
                Arrays.asList("image_korean8a.jpg", "image_korean8b.jpg", "image_korean8c.jpg"),
                "CAT_Korean",
                "easy",
                15,
                0
        ));

        sample.add(new Recipe(
                "Haemul Pajeon",
                "Savory seafood pancake with scallions.",
                Arrays.asList("100g flour", "1 egg", "100ml water", "50g seafood mix", "3 spring onions", "Salt"),
                Arrays.asList("Mix batter, add seafood and onions", "Pan-fry both sides until golden"),
                Arrays.asList("image_korean9a.jpg", "image_korean9b.jpg", "image_korean9c.jpg"),
                "CAT_Korean",
                "medium",
                25,
                0
        ));

        sample.add(new Recipe(
                "Gimbap",
                "Seaweed rice rolls with veggies and protein.",
                Arrays.asList("200g cooked rice", "4 nori sheets", "1 carrot", "50g spinach", "2 eggs", "50g pickled radish", "50g ham"),
                Arrays.asList("Lay rice on nori", "add fillings", "roll tightly", "slice"),
                Arrays.asList("image_korean10a.jpg", "image_korean10b.jpg", "image_korean10c.jpg"),
                "CAT_Korean",
                "easy",
                30,
                0
        ));

        sample.add(new Recipe(
                "Butter Chicken",
                "Tender chicken in creamy spiced tomato gravy.",
                Arrays.asList("600g chicken thighs", "1 cup yogurt", "2 tbsp garam masala", "400g crushed tomatoes", "1 onion", "1 cup cream"),
                Arrays.asList("Marinate chicken", "Sauté onions & spices", "Add tomatoes, chicken, simmer", "Finish with cream"),
                Arrays.asList("image_indian1a.jpg", "image_indian1b.jpg", "image_indian1c.jpg"),
                "CAT_Indian",
                "medium",
                40,
                0
        ));

        sample.add(new Recipe(
                "Paneer Tikka",
                "Grilled paneer cubes marinated in yogurt and spices.",
                Arrays.asList("250g paneer", "1/2 cup yogurt", "1 tbsp tikka masala", "1 capsicum", "1 onion", "1 tbsp oil"),
                Arrays.asList("Marinate paneer & veggies", "Skewer and grill or bake until golden"),
                Arrays.asList("image_indian2a.jpg", "image_indian2b.jpg", "image_indian2c.jpg"),
                "CAT_Indian",
                "easy",
                30,
                0
        ));

        sample.add(new Recipe(
                "Chana Masala",
                "Hearty chickpea curry with tomatoes and spices.",
                Arrays.asList("400g canned chickpeas", "2 tomatoes", "1 onion", "2 tsp garam masala", "1 tsp cumin", "1 tsp turmeric"),
                Arrays.asList("Sauté onions & spices", "Add tomatoes and chickpeas", "Simmer until thick"),
                Arrays.asList("image_indian3a.jpg", "image_indian3b.jpg", "image_indian3c.jpg"),
                "CAT_Indian",
                "easy",
                25,
                0
        ));

        sample.add(new Recipe(
                "Palak Paneer",
                "Spinach curry with cubes of paneer cheese.",
                Arrays.asList("200g spinach", "200g paneer", "1 onion", "1 tomato", "2 tsp garam masala", "1 tbsp cream"),
                Arrays.asList("Blanch and blend spinach", "Fry onions, tomatoes & spices", "Add paneer, spinach puree, cream"),
                Arrays.asList("image_indian4a.jpg", "image_indian4b.jpg", "image_indian4c.jpg"),
                "CAT_Indian",
                "medium",
                30,
                0
        ));

        sample.add(new Recipe(
                "Chicken Biryani",
                "Fragrant rice layered with spiced chicken.",
                Arrays.asList("400g chicken", "200g basmati rice", "1 onion", "1 cup yogurt", "2 tbsp biryani masala", "Saffron"),
                Arrays.asList("Marinate chicken", "Fry onions",  "Layer rice and chicken, cook with spices."),
                Arrays.asList("image_indian5a.jpg", "image_indian5b.jpg", "image_indian5c.jpg"),
                "CAT_Indian",
                "hard",
                60,
                0
        ));

        sample.add(new Recipe(
                "Aloo Gobi",
                "Dry curry of potatoes and cauliflower with Indian spices.",
                Arrays.asList("2 potatoes", "1/2 cauliflower", "1 onion", "2 tomatoes", "1 tsp cumin", "1 tsp turmeric"),
                Arrays.asList("Sauté onions & spices", "Add potatoes, cauliflower, and tomatoes", "Cook until tender."),
                Arrays.asList("image_indian6a.jpg", "image_indian6b.jpg", "image_indian6c.jpg"),
                "CAT_Indian",
                "easy",
                25,
                0
        ));

        sample.add(new Recipe(
                "Rogan Josh",
                "Slow-cooked lamb curry with aromatic spices.",
                Arrays.asList("400g lamb", "1 cup yogurt", "1 onion", "2 tomatoes", "2 tbsp rogan josh masala", "Oil", "Salt"),
                Arrays.asList("Marinate lamb", "Fry onions", "Add lamb, spices, and tomatoes", "Slow-cook until tender."),
                Arrays.asList("image_indian7a.jpg", "image_indian7b.jpg", "image_indian7c.jpg"),
                "CAT_Indian",
                "hard",
                90,
                0
        ));

        sample.add(new Recipe(
                "Dal Tadka",
                "Lentil curry tempered with aromatic spices.",
                Arrays.asList("200g yellow lentils", "1 onion", "2 tomatoes", "1 tsp cumin", "2 tsp ghee", "1 tsp turmeric"),
                Arrays.asList("Cook lentils", "Sauté onions, tomatoes, and spices", "Mix with lentils and temper with ghee."),
                Arrays.asList("image_indian8a.jpg", "image_indian8b.jpg", "image_indian8c.jpg"),
                "CAT_Indian",
                "easy",
                30,
                0
        ));

        sample.add(new Recipe(
                "Lamb Vindaloo",
                "Spicy Goan curry with vinegar-marinated lamb.",
                Arrays.asList("400g lamb", "2 tbsp vinegar", "1 onion", "2 tbsp vindaloo paste", "2 potatoes", "Oil"),
                Arrays.asList("Marinate lamb", "Fry onions, add lamb and paste", "Add potatoes and cook."),
                Arrays.asList("image_indian9a.jpg", "image_indian9b.jpg", "image_indian9c.jpg"),
                "CAT_Indian",
                "hard",
                70,
                0
        ));

        sample.add(new Recipe(
                "Vegetable Samosa",
                "Crispy pastry stuffed with spiced potato and peas.",
                Arrays.asList("2 potatoes", "50g peas", "1 tsp garam masala", "Pastry sheets", "1 onion", "Oil"),
                Arrays.asList("Boil potatoes", "Mix filling", "wrap in pastry", "fry until golden."),
                Arrays.asList("image_indian10a.jpg", "image_indian10b.jpg", "image_indian10c.jpg"),
                "CAT_Indian",
                "medium",
                40,
                0
        ));

        sample.add(new Recipe(
                "Chocolate Brownie",
                "Fudgy chocolate brownies with a crackly top.",
                Arrays.asList("150g dark chocolate", "100g butter", "2 eggs", "120g sugar", "60g flour", "1 tsp vanilla"),
                Arrays.asList("Melt chocolate & butter", "Whisk in eggs, sugar, flour", "Bake until set."),
                Arrays.asList("image_dessert1a.jpg", "image_dessert1b.jpg", "image_dessert1c.jpg"),
                "CAT_Dessert",
                "easy",
                35,
                0
        ));

        sample.add(new Recipe(
                "Strawberry Cheesecake",
                "Creamy cheesecake with a strawberry topping.",
                Arrays.asList("200g cream cheese", "100g sugar", "100g biscuits", "50g butter", "2 eggs", "150g strawberries"),
                Arrays.asList("Make biscuit base", "Mix cheese, sugar, eggs", "Bake and top with strawberries."),
                Arrays.asList("image_dessert2a.jpg", "image_dessert2b.jpg", "image_dessert2c.jpg"),
                "CAT_Dessert",
                "medium",
                60,
                0
        ));

        sample.add(new Recipe(
                "Banoffee Pie",
                "Toffee and banana pie with whipped cream.",
                Arrays.asList("150g biscuits", "75g butter", "1 tin condensed milk", "2 bananas", "150ml cream"),
                Arrays.asList("Make base", "Boil condensed milk to caramel", "Add bananas & cream."),
                Arrays.asList("image_dessert3a.jpg", "image_dessert3b.jpg", "image_dessert3c.jpg"),
                "CAT_Dessert",
                "medium",
                45,
                0
        ));

        sample.add(new Recipe(
                "Pavlova",
                "Crisp meringue with a marshmallow center, topped with cream and fruit.",
                Arrays.asList("4 egg whites", "200g sugar", "1 tsp vinegar", "250ml cream", "Fruit"),
                Arrays.asList("Beat whites & sugar", "Bake meringue", "Top with whipped cream & fruit."),
                Arrays.asList("image_dessert4a.jpg", "image_dessert4b.jpg", "image_dessert4c.jpg"),
                "CAT_Dessert",
                "medium",
                90,
                0
        ));

        sample.add(new Recipe(
                "Apple Crumble",
                "Baked apples with a crunchy oat topping.",
                Arrays.asList("4 apples", "50g sugar", "80g flour", "50g oats", "60g butter", "1 tsp cinnamon"),
                Arrays.asList("Slice apples", "Mix topping", "Layer and bake until golden."),
                Arrays.asList("image_dessert5a.jpg", "image_dessert5b.jpg", "image_dessert5c.jpg"),
                "CAT_Dessert",
                "easy",
                50,
                0
        ));

        sample.add(new Recipe(
                "Lemon Tart",
                "Tangy lemon filling in a crisp pastry shell.",
                Arrays.asList("1 pastry shell", "3 eggs", "120g sugar", "2 lemons", "60g butter"),
                Arrays.asList("Mix eggs, sugar, lemon", "Pour into shell", "Bake and chill."),
                Arrays.asList("image_dessert6a.jpg", "image_dessert6b.jpg", "image_dessert6c.jpg"),
                "CAT_Dessert",
                "medium",
                40,
                0
        ));

        sample.add(new Recipe(
                "Crème Brûlée",
                "Rich custard base topped with caramelized sugar.",
                Arrays.asList("250ml cream", "3 egg yolks", "60g sugar", "1 tsp vanilla", "Sugar for topping"),
                Arrays.asList("Mix yolks, sugar, cream", "Bake in ramekins", "Caramelize sugar on top."),
                Arrays.asList("image_dessert7a.jpg", "image_dessert7b.jpg", "image_dessert7c.jpg"),
                "CAT_Dessert",
                "hard",
                60,
                0
        ));

        sample.add(new Recipe(
                "Churros",
                "Spanish fried-dough pastry, rolled in cinnamon sugar.",
                Arrays.asList("100g flour", "100ml water", "1 egg", "30g sugar", "Oil", "Cinnamon"),
                Arrays.asList("Make dough", "Pipe and fry", "Roll in cinnamon sugar."),
                Arrays.asList("image_dessert8a.jpg", "image_dessert8b.jpg", "image_dessert8c.jpg"),
                "CAT_Dessert",
                "easy",
                25,
                0
        ));

        sample.add(new Recipe(
                "Rice Pudding",
                "Creamy rice cooked in milk with sugar and vanilla.",
                Arrays.asList("100g rice", "500ml milk", "60g sugar", "1 tsp vanilla", "Cinnamon"),
                Arrays.asList("Simmer rice in milk & sugar until thick", "Add vanilla."),
                Arrays.asList("image_dessert9a.jpg", "image_dessert9b.jpg", "image_dessert9c.jpg"),
                "CAT_Dessert",
                "easy",
                35,
                0
        ));

        sample.add(new Recipe(
                "Chocolate Mousse",
                "Airy chocolate dessert with whipped cream.",
                Arrays.asList("100g chocolate", "2 eggs", "50g sugar", "100ml cream"),
                Arrays.asList("Melt chocolate", "Fold in yolks, whipped whites, and cream", "Chill."),
                Arrays.asList("image_dessert10a.jpg", "image_dessert10b.jpg", "image_dessert10c.jpg"),
                "CAT_Dessert",
                "medium",
                20,
                0
        ));


        // 3) Push each Recipe to Firestore
        for (Recipe r : sample) {
            // Let Firestore auto-generate the document ID
            db.collection("recipes")
                    .add(r)
                    .addOnSuccessListener(documentRef -> {
                        // Optionally store the generated ID back in the Recipe (if you want)
                        r.setId(documentRef.getId());
                        Log.d("SeedData", "Added recipe: " + r.getName() + " with ID " + r.getId());
                    })
                    .addOnFailureListener(e -> {
                        Log.e("SeedData", "Error adding recipe " + r.getName(), e);
                    });
        }
    }
}