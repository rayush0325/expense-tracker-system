package com.ayush.expense_tracker_system.repository;

import com.ayush.expense_tracker_system.model.Budget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    boolean existsByUserIdAndCategoryIdAndMonthAndYear(Long userId, Long categoryId, Integer month, Integer year);
    boolean existsByUserIdAndCategoryIdAndMonthAndYearAndIdNot(Long userId, Long categoryId, Integer month, Integer year, Long id);

    @Query("""
                    select b from Budget b
                    where b.user.id = :user_id
                    AND (:month IS NULL OR b.month = :month)
                    AND (:year IS NULL OR b.year = :year)
            """)
    Page<Budget> filterBudgets(Pageable pageable,  @Param("user_id")  Long userId, @Param("month") Integer month, @Param("year") Integer year);
}
