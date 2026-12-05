package com.ayush.expense_tracker_system.repository;

import com.ayush.expense_tracker_system.repository.projection.CategoryBudgetSummaryProjection;
import com.ayush.expense_tracker_system.model.Budget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    boolean existsByUserIdAndCategoryIdAndMonthAndYear(Long userId, Long categoryId, Integer month, Integer year);
    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(Long userId, Long categoryId, Integer month, Integer year);

    boolean existsByUserIdAndCategoryIdAndMonthAndYearAndIdNot(Long userId, Long categoryId, Integer month, Integer year, Long id);

    @Query("""
                    select b from Budget b
                    where b.user.id = :user_id
                    AND (:month IS NULL OR b.month = :month)
                    AND (:year IS NULL OR b.year = :year)
            """)
    Page<Budget> filterBudgets(Pageable pageable, @Param("user_id") Long userId, @Param("month") Integer month, @Param("year") Integer year);

    @Query(value = """
            with monthly_budgets as (
            	SELECT
            	    B.id as budget_id,
            		B.amount as budget_amount,
            		B.category_id as category_id
                FROM budgets as B
                WHERE B.user_id = :user_id
                AND B.month = :month
                AND B.year = :year
            ),
            
            monthly_expenses as (
            	SELECT
            		E.category_id as category_id,
            		sum(E.amount) as spent_amount
                FROM expenses as E
                WHERE E.user_id = :user_id
                AND E.expense_date >= :start_date
                AND E.expense_date <= :end_date
                GROUP BY E.category_id
            ),
            
            category_ids as(
            select  B.category_id as category_id
            FROM monthly_budgets B
            
            UNION
            
            select  E.category_id
            FROM monthly_expenses E
            
            )
            
            SELECT
            	C.id as category_id,
                C.name as category_name,
                B.budget_id as budget_id,
                B.budget_amount as budget_amount,
                coalesce(E.spent_amount, 0) as spent_amount
            FROM category_ids as CI
            RIGHT JOIN categories As C
            ON CI.category_id = C.id
            LEFT JOIN monthly_budgets as B
            ON CI.category_id = B.category_id
            LEFT JOIN monthly_expenses as E
            ON CI.category_id = E.category_id
            WHERE C.user_id IS NULL OR C.user_id = :user_id
            ;
            
            """, nativeQuery = true)
    Page<CategoryBudgetSummaryProjection> findMonthlyCategoryBudgetSummary(
            Pageable pageable,
            @Param("user_id") Long userId,
            @Param("month") Integer month,
            @Param("year") Integer year,
            @Param("start_date") LocalDate startDate,
            @Param("end_date") LocalDate endDate
    );
}
