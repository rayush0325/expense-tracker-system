package com.ayush.expense_tracker_system.repository;

import com.ayush.expense_tracker_system.dto.response.CategoryExpenseSum;
import com.ayush.expense_tracker_system.dto.response.MonthlyExpenseSum;
import com.ayush.expense_tracker_system.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Expense, Long> {
    @Query("""
                SELECT
                    MONTH(e.expenseDate) as expenseMonth,
                	SUM(e.amount) as expenseSum
                FROM Expense e
                WHERE e.user.id = :userId
                AND e.expenseDate >= :startDate
                AND e.expenseDate < :endDate
                GROUP BY MONTH(e.expenseDate)
            """)
    List<MonthlyExpenseSum> findMonthlyExpenseSum(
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
