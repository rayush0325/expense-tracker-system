package com.ayush.expense_tracker_system.strategyImpl.CategorySuggestStrategyImpl;

import com.ayush.expense_tracker_system.strategy.CategorySuggestStrategy;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component("keywordStrategy")
public class KeywordStrategy implements CategorySuggestStrategy {

    private static final Map<String, String> CATEGORY_TRIGGER_MAP = Map.ofEntries(
            // Food (10)
            Map.entry("restaurant", "food"),
            Map.entry("pizza", "food"),
            Map.entry("burger", "food"),
            Map.entry("grocery", "food"),
            Map.entry("coffee", "food"),
            Map.entry("lunch", "food"),
            Map.entry("dinner", "food"),
            Map.entry("breakfast", "food"),
            Map.entry("snacks", "food"),
            Map.entry("swiggy", "food"),

            // Study (8)
            Map.entry("book", "study"),
            Map.entry("notebook", "study"),
            Map.entry("stationery", "study"),
            Map.entry("pen", "study"),
            Map.entry("pencil", "study"),
            Map.entry("course", "study"),
            Map.entry("tuition", "study"),
            Map.entry("exam", "study"),

            // Travel (9)
            Map.entry("uber", "travel"),
            Map.entry("ola", "travel"),
            Map.entry("taxi", "travel"),
            Map.entry("cab", "travel"),
            Map.entry("petrol", "travel"),
            Map.entry("diesel", "travel"),
            Map.entry("train", "travel"),
            Map.entry("flight", "travel"),
            Map.entry("bus", "travel"),

            // Sport (7)
            Map.entry("cricket", "sport"),
            Map.entry("football", "sport"),
            Map.entry("badminton", "sport"),
            Map.entry("gym", "sport"),
            Map.entry("sports", "sport"),
            Map.entry("tennis", "sport"),
            Map.entry("racket", "sport"),

            // Electronics (8)
            Map.entry("mobile", "electronics"),
            Map.entry("laptop", "electronics"),
            Map.entry("charger", "electronics"),
            Map.entry("headphones", "electronics"),
            Map.entry("earbuds", "electronics"),
            Map.entry("keyboard", "electronics"),
            Map.entry("mouse", "electronics"),
            Map.entry("monitor", "electronics"),

            // Clothes (8)
            Map.entry("shirt", "clothes"),
            Map.entry("jeans", "clothes"),
            Map.entry("shoes", "clothes"),
            Map.entry("jacket", "clothes"),
            Map.entry("tshirt", "clothes"),
            Map.entry("trousers", "clothes"),
            Map.entry("dress", "clothes"),
            Map.entry("sneakers", "clothes")
    );

    @Override
    public String suggestCategory(String description) {
        String[] words = description.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .split("\\s+");
//        String categoryName = "NONE";
//
//        for (String word : words){
//            if (categoryTriggerMap.containsKey(word)){
//                categoryName = categoryTriggerMap.get(word);
//            }
//        }

        Set<String> matchedCategories = new HashSet<>();
        for (String word : words){
            String categoryName = CATEGORY_TRIGGER_MAP.get(word);
            if (categoryName != null){
                matchedCategories.add(categoryName);
            }
        }
        if (matchedCategories.size() == 1){
            return matchedCategories.iterator().next();
        }
        return "NONE";
    }
}
