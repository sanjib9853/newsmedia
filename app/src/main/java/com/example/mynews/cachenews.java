package com.example.mynews;

import com.example.mynews.headlines.topheadlines;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class cachenews {

    // Cache for multiple categories
    private static Map<String, List<topheadlines>> cacheMap = new HashMap<>();

    // Save headlines for a category
    public static void setHeadlines(String category, List<topheadlines> headlines) {
        cacheMap.put(category, new ArrayList<>(headlines));
    }

    // Get headlines for a category
    public static List<topheadlines> getHeadlines(String category) {
        return cacheMap.getOrDefault(category, new ArrayList<>());
    }

    // Check if category cache is empty
    public static boolean isEmpty(String category) {
        return !cacheMap.containsKey(category) || cacheMap.get(category).isEmpty();
    }

    // Clear only one category
    public static void clearCategory(String category) {
        cacheMap.remove(category);
    }

    // Clear all categories (optional, e.g., on app exit)
    public static void clearAll() {
        cacheMap.clear();
    }
}
