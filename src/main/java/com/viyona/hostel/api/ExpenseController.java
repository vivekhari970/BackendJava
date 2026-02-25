package com.viyona.hostel.api;

import com.viyona.hostel.api.dto.ExpenseRequest;
import com.viyona.hostel.domain.Expense;
import com.viyona.hostel.repo.ExpenseRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseRepository expenseRepository;

    public ExpenseController(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @GetMapping
    public List<Expense> list(@RequestParam("month") String month) {
        return expenseRepository.findByMonthOrderByExpenseDateDesc(month);
    }

    @PostMapping
    public Expense create(@Valid @RequestBody ExpenseRequest req) {
        String month = YearMonth.from(req.getExpenseDate()).toString();
        Expense e = new Expense(req.getDescription(), req.getAmount(), req.getExpenseDate(), month);
        return expenseRepository.save(e);
    }

    @PutMapping("/{id}")
    public Expense update(@PathVariable Long id, @Valid @RequestBody ExpenseRequest req) {
        Expense e = expenseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));
        e.setDescription(req.getDescription());
        e.setAmount(req.getAmount());
        e.setExpenseDate(req.getExpenseDate());
        e.setMonth(YearMonth.from(req.getExpenseDate()).toString());
        return expenseRepository.save(e);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found");
        }
        expenseRepository.deleteById(id);
    }
}
