package com.ayush.expense_tracker_system.repository;

import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSum;
import com.ayush.expense_tracker_system.repository.projection.MonthlyExpenseSumProjection;
import com.ayush.expense_tracker_system.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Expense, Long> {

    @Query(value = """
                 SELECT
                    MONTH(e.expense_date) as month,
                	SUM(e.amount) as expense_sum,
                    COUNT(e.id) as expense_count
                FROM expenses e
                WHERE e.user_id = :userId
                AND e.expense_date >= :startDate
                AND e.expense_date <= :endDate
                GROUP BY MONTH(e.expense_date)
            """, nativeQuery = true)
    List<MonthlyExpenseSumProjection> findMonthlyExpenseSum(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT
            	E.category.id as categoryId,
                C.name as categoryName,
            	SUM(E.amount) as expenseSum
            FROM Expense as E
            INNER JOIN Category as C
            ON E.category.id = C.id
            WHERE E.user.id = :userId
            AND E.expenseDate >= :startDate
            AND E.expenseDate <= :endDate
            group by E.category.id
            """)
    List<CategoryExpenseSum> findCategoryExpenseSum(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


}
