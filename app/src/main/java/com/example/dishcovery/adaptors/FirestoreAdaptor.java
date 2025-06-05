package com.example.dishcovery.adaptors;

import android.util.Log;

import com.example.dishcovery.models.Recipe;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.dishcovery.models.Category;
import com.example.dishcovery.models.Recipe;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

    public class FirestoreAdaptor {
        private static final String TAG = "FirestoreAdaptor";
        private final FirebaseFirestore db = FirebaseFirestore.getInstance();

        /** Load all categories from /categories */
        public void loadCategories(@NonNull Consumer<List<Category>> callback) {
            db.collection("categories")
                    .orderBy("name", Query.Direction.ASCENDING) // optional: order by name
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        List<Category> cats = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Category c = doc.toObject(Category.class);
                            if (c != null) {
                                c.setId(doc.getId());
                                cats.add(c);
                            }
                        }
                        callback.accept(cats);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "loadCategories: failed", e);
                        callback.accept(Collections.emptyList());
                    });
        }

        /** Load recipes for a given categoryId */
        public void loadRecipes(@NonNull String categoryId,
                                @NonNull Consumer<List<Recipe>> callback) {
            db.collection("recipes")
                    .whereEqualTo("categoryId", categoryId)
                    .orderBy("name", Query.Direction.ASCENDING) // optional: sort by name
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        List<Recipe> recipes = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Recipe r = doc.toObject(Recipe.class);
                            if (r != null) {
                                r.setId(doc.getId());
                                recipes.add(r);
                            }
                        }
                        callback.accept(recipes);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "loadRecipes: failed", e);
                        callback.accept(Collections.emptyList());
                    });
        }

        /** Search recipes by name (simple prefix search) */
        public void searchRecipes(@NonNull String queryText,
                                  @NonNull Consumer<List<Recipe>> callback) {
            // Firestore prefix search: name >= queryText AND name < queryText + '\uf8ff'
            db.collection("recipes")
                    .orderBy("name")
                    .startAt(queryText)
                    .endAt(queryText + '\uf8ff')
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        List<Recipe> results = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Recipe r = doc.toObject(Recipe.class);
                            if (r != null) {
                                r.setId(doc.getId());
                                results.add(r);
                            }
                        }
                        callback.accept(results);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "searchRecipes: failed", e);
                        callback.accept(Collections.emptyList());
                    });
        }

        /** Load a single recipe by its ID */
        public void getRecipeById(@NonNull String recipeId,
                                  @NonNull Consumer<Recipe> callback) {
            db.collection("recipes")
                    .document(recipeId)
                    .get()
                    .addOnSuccessListener(doc -> {
                        Recipe r = doc.toObject(Recipe.class);
                        if (r != null) {
                            r.setId(doc.getId());
                            callback.accept(r);
                        } else {
                            callback.accept(null);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "getRecipeById: failed", e);
                        callback.accept(null);
                    });
        }

        public void getRecipesByIds(@NonNull List<String> ids,
                                    @NonNull Consumer<List<Recipe>> callback) {
            if (ids == null || ids.isEmpty()) {
                callback.accept(Collections.emptyList());
                return;
            }

            db.collection("recipes")
                    .whereIn(FieldPath.documentId(), ids)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        List<Recipe> recipes = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Recipe r = doc.toObject(Recipe.class);
                            if (r != null) {
                                r.setId(doc.getId());
                                recipes.add(r);
                            }
                        }
                        callback.accept(recipes);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "getRecipesByIds: failed", e);
                        callback.accept(Collections.emptyList());
                    });
        }

        /** Load “Top Picks” (e.g. by highest view count) */
        public void loadTopPicks(int limit, @NonNull Consumer<List<Recipe>> callback) {
            db.collection("recipes")
                    .orderBy("views", Query.Direction.DESCENDING)
                    .limit(limit)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        List<Recipe> picks = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Recipe r = doc.toObject(Recipe.class);
                            if (r != null) {
                                r.setId(doc.getId());
                                picks.add(r);
                            }
                        }
                        callback.accept(picks);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "loadTopPicks: failed", e);
                        callback.accept(Collections.emptyList());
                    });
        }

        public void updateViews(String recipeId) {
            db.collection("recipes")
                    .document(recipeId)
                    .update("views", FieldValue.increment(1));
        }




    }
