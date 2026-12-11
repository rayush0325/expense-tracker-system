package com.ayush.expense_tracker_system.service;

import com.ayush.expense_tracker_system.strategyImpl.CategorySuggestStrategyImpl.AIStrategy;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

@SpringBootTest
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class CategorySuggestionTest {
    private AIStrategy aiStrategy;

    public CategorySuggestionTest(AIStrategy aiStrategy) {
        this.aiStrategy = aiStrategy;
    }


}
