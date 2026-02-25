package com.viyona.hostel.repo;

import com.viyona.hostel.domain.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByMonthOrderByExpenseDateDesc(String month);
}
