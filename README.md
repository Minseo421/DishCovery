[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/BGseP8Hn)
# DishCovery

**DishCovery** is a native Android application that allows users to explore and view recipes categorized by different food genres.  
This project was developed as part of the **COMPSYS 302** course at the **University of Auckland**, collaboratively designed, planned, and implemented by a team of three students.

##  Tech Stack
- Language: Java
- Platform: Android (Native)
- UI: Material Design with `ConstraintLayout` and `RecyclerView`
- Database: Firebase Firestore
- Version Control: GitHub Classroom


## Key Features

### 1. MainActivity
- Allows users to select a food category and view the relevant recipe list.
- Displays a "Top Picks" section showing popular recipes using a `RecyclerView`.
- Includes a recipe search function.

### 2. ListActivity
- Displays a list of recipes based on the selected category.
- Clicking a recipe item opens the detailed view.
- Implemented using a vertical `RecyclerView`.

### 3. DetailsActivity
- Presents detailed information about the selected recipe.
- Includes an image slider implemented with `ViewPager2` (at least 3 images per recipe).
- Shows recipe description, ingredients, cooking steps, difficulty level, and more.

### 4. SearchActivity
- Displays recipe search results based on a given keyword.
- Gracefully handles cases where no matching result is found.

### 5. Liked Recipes
- Allows users to view a dedicated list of recipes they have liked.

