package com.example.dishcovery.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.Iterator;
import java.util.LinkedHashSet;

public class HistoryStorage {
    private static final String PREF_NAME = "history_recipes_prefs";
    private static final String KEY_HISTORY = "history_ids";
    private static final int MAX_HISTORY = 10;

    public static void addToHistory(Context context, String recipeId) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        Set<String> currentSet = prefs.getStringSet(KEY_HISTORY, new LinkedHashSet<>());
        Set<String> newSet = new LinkedHashSet<>(currentSet);

        // Move existing ID to end (latest)
        newSet.remove(recipeId);
        newSet.add(recipeId);

        // Safely remove oldest if over limit
        while (newSet.size() > MAX_HISTORY) {
            Iterator<String> it = newSet.iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }

        prefs.edit().putStringSet(KEY_HISTORY, newSet).apply();
    }

    public static List<String> getHistory(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_HISTORY, new LinkedHashSet<>());
        return new LinkedList<>(set); // maintains insertion order
    }
}
