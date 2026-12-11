package com.ayush.expense_tracker_system.service;

import com.ayush.expense_tracker_system.dto.request.CategorySuggestionRequest;
import com.ayush.expense_tracker_system.dto.response.CategorySuggestionResponse;
import com.ayush.expense_tracker_system.model.Category;
import com.ayush.expense_tracker_system.model.SuggestSource;
import com.ayush.expense_tracker_system.model.User;
import com.ayush.expense_tracker_system.repository.CategoryRepository;
import com.ayush.expense_tracker_system.strategy.CategorySuggestStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class CategorySuggestionService {
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;
    private final CategorySuggestStrategy keywordStrategy;
    private final CategorySuggestStrategy aiStrategy;

    public CategorySuggestionService(
            CategoryRepository categoryRepository,
            CurrentUserService currentUserService,
            @Qualifier("aiStrategy") CategorySuggestStrategy aiStrategy,
            @Qualifier("keywordStrategy") CategorySuggestStrategy keywordStrategy) {
        this.categoryRepository = categoryRepository;
        this.currentUserService = currentUserService;
        this.aiStrategy = aiStrategy;
        this.keywordStrategy = keywordStrategy;
    }

    public CategorySuggestionResponse getCategorySuggestion(CategorySuggestionRequest request){
        String description = request.getDescription();

        Category selectedCategory = null;

        selectedCategory = getCategory(description, keywordStrategy);

        if (selectedCategory != null){
            return new CategorySuggestionResponse(selectedCategory.getId(), selectedCategory.getName(), SuggestSource.KEYWORD);
        }

        selectedCategory = getCategory(description, aiStrategy);

        if (selectedCategory != null){
            return new CategorySuggestionResponse(selectedCategory.getId(), selectedCategory.getName(), SuggestSource.AI);
        }


        return new CategorySuggestionResponse(null, null, SuggestSource.NONE);

    }



    private Category getCategory(String description, CategorySuggestStrategy suggestStrategy){
        User user = currentUserService.getCurrentUser();

        String categoryName = suggestStrategy.suggestCategory(description);

        if (categoryName == null || categoryName.isBlank() || categoryName.equalsIgnoreCase("NONE")){
            return null;
        }

        return categoryRepository.findMatchingCategories(categoryName, user.getId()).orElse(null);
    }
}
