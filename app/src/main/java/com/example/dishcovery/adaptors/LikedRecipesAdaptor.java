package com.example.dishcovery.adaptors;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class LikedRecipesAdaptor {
    private static final String PREF_NAME = "liked_recipes_prefs";
    private static final String KEY_LIKED_IDS = "liked_ids";

    public static void like(Context context, String recipeId) {
        Set<String> liked = getLikedSet(context);
        liked.add(recipeId);
        save(context, liked);
    }

    public static void unlike(Context context, String recipeId) {
        Set<String> liked = getLikedSet(context);
        liked.remove(recipeId);
        save(context, liked);
    }

    public static boolean isLiked(Context context, String recipeId) {
        return getLikedSet(context).contains(recipeId);
    }

    public static Set<String> getAll(Context context) {
        return getLikedSet(context);
    }

    private static Set<String> getLikedSet(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return new HashSet<>(prefs.getStringSet(KEY_LIKED_IDS, new HashSet<>()));
    }

    private static void save(Context context, Set<String> likedSet) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putStringSet(KEY_LIKED_IDS, likedSet).apply();
    }
}
