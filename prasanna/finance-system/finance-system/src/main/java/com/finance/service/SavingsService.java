package com.finance.service;

import com.finance.model.SavingsLedger;
import com.finance.model.User;
import com.finance.repository.SavingsLedgerRepository;
import com.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SavingsService {

    private final SavingsLedgerRepository
            savingsLedgerRepository;
    private final UserRepository userRepository;
    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    // ==========================================
    // GET OR CREATE SAVINGS LEDGER
    // ==========================================

    private SavingsLedger getOrCreate(
            Long userId) {

        User user = userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found: "
                                        + userId));

        return savingsLedgerRepository
                .findByUserId(userId)
                .orElseGet(() -> {
                    SavingsLedger ledger =
                            new SavingsLedger();
                    ledger.setUser(user);
                    ledger.setTotalSavings(0.0);
                    ledger.setLastTransferAmount(
                            0.0);
                    ledger.setAutoTransferEnabled(
                            true);
                    return savingsLedgerRepository
                            .save(ledger);
                });
    }

    // ==========================================
    // GET TOTAL SAVINGS SUMMARY
    // ==========================================

    public Map<String, Object> getTotalSavings(
            Long userId) {

        SavingsLedger ledger =
                getOrCreate(userId);

        double monthlyIncome = incomeService
                .getCurrentMonthIncome(userId);
        double monthlyExpenses = expenseService
                .getCurrentMonthExpenses(userId);
        double monthlySavings =
                monthlyIncome - monthlyExpenses;

        // Last month expenses for prediction
        double lastMonthExpenses =
                expenseService
                        .getLastMonthExpenses(userId);

        // Emergency fund calculation
        // based on total savings
        double totalSavings =
                ledger.getTotalSavings();
        double avgMonthlyExpense =
                lastMonthExpenses > 0
                        ? lastMonthExpenses
                        : monthlyExpenses;

        double coverageMonths =
                avgMonthlyExpense > 0
                        ? totalSavings
                          / avgMonthlyExpense
                        : 0;

        double targetEmergencyFund =
                avgMonthlyExpense * 6;
        double shortfall = Math.max(
                targetEmergencyFund
                        - totalSavings, 0);

        double monthsToTarget =
                monthlySavings > 0
                        ? shortfall
                          / monthlySavings
                        : 0;

        // Check if transfer already done
        // this month
        boolean transferredThisMonth =
                checkIfTransferredThisMonth(
                        ledger);

        Map<String, Object> result =
                new HashMap<>();
        result.put("userId", userId);
        result.put("totalSavings",
                Math.round(
                        totalSavings * 100.0)
                        / 100.0);
        result.put("monthlySavings",
                Math.round(
                        monthlySavings * 100.0)
                        / 100.0);
        result.put("monthlyIncome",
                monthlyIncome);
        result.put("monthlyExpenses",
                monthlyExpenses);
        result.put("lastMonthExpenses",
                Math.round(
                        lastMonthExpenses * 100.0)
                        / 100.0);
        result.put("predictedExpenses",
                Math.round(
                        lastMonthExpenses * 100.0)
                        / 100.0);
        result.put("lastTransferAmount",
                ledger.getLastTransferAmount());
        result.put("lastTransferDate",
                ledger.getLastTransferDate()
                        != null
                        ? ledger
                          .getLastTransferDate()
                          .toString()
                        : null);
        result.put("lastTransferMonth",
                ledger.getLastTransferMonth());
        result.put("autoTransferEnabled",
                ledger.getAutoTransferEnabled());
        result.put("transferredThisMonth",
                transferredThisMonth);
        result.put("canTransfer",
                !transferredThisMonth
                        && monthlySavings > 0);

        // Emergency fund metrics
        result.put("emergencyCoverageMonths",
                Math.round(
                        coverageMonths * 100.0)
                        / 100.0);
        result.put("emergencyTargetAmount",
                Math.round(
                        targetEmergencyFund
                                * 100.0) / 100.0);
        result.put("emergencyShortfall",
                Math.round(
                        shortfall * 100.0)
                        / 100.0);
        result.put("monthsToReachTarget",
                Math.round(
                        monthsToTarget * 100.0)
                        / 100.0);
        result.put("emergencyStatus",
                getEmergencyStatus(
                        coverageMonths));

        return result;
    }

    // ==========================================
    // MANUAL TRANSFER — Monthly → Total
    // ==========================================

    public Map<String, Object>
    transferMonthlySavings(
            Long userId) {

        SavingsLedger ledger =
                getOrCreate(userId);

        double monthlyIncome = incomeService
                .getCurrentMonthIncome(userId);
        double monthlyExpenses = expenseService
                .getCurrentMonthExpenses(userId);
        double monthlySavings =
                monthlyIncome - monthlyExpenses;

        if (monthlySavings <= 0) {
            Map<String, Object> result =
                    new HashMap<>();
            result.put("success", false);
            result.put("message",
                    "No savings to transfer. "
                            + "Monthly savings is ₹"
                            + Math.round(
                            monthlySavings));
            return result;
        }

        if (checkIfTransferredThisMonth(
                ledger)) {
            Map<String, Object> result =
                    new HashMap<>();
            result.put("success", false);
            result.put("message",
                    "Already transferred "
                            + "this month: "
                            + ledger
                            .getLastTransferMonth());
            return result;
        }

        // Add monthly savings to total
        double oldTotal =
                ledger.getTotalSavings();
        double newTotal =
                oldTotal + monthlySavings;

        ledger.setTotalSavings(newTotal);
        ledger.setLastTransferAmount(
                monthlySavings);
        ledger.setLastTransferDate(
                LocalDateTime.now());
        ledger.setLastTransferMonth(
                getCurrentMonthYear());

        savingsLedgerRepository.save(ledger);

        Map<String, Object> result =
                new HashMap<>();
        result.put("success", true);
        result.put("message",
                "₹" + Math.round(
                        monthlySavings)
                        + " transferred to "
                        + "total savings!");
        result.put("transferred",
                Math.round(
                        monthlySavings * 100.0)
                        / 100.0);
        result.put("previousTotal",
                Math.round(
                        oldTotal * 100.0)
                        / 100.0);
        result.put("newTotal",
                Math.round(
                        newTotal * 100.0)
                        / 100.0);
        result.put("transferDate",
                LocalDateTime.now().toString());
        return result;
    }

    // ==========================================
    // MANUAL ADD — User enters amount
    // ==========================================

    public Map<String, Object> manualAddSavings(
            Long userId, double amount,
            String note) {

        if (amount <= 0) {
            throw new RuntimeException(
                    "Amount must be positive");
        }

        SavingsLedger ledger =
                getOrCreate(userId);

        double oldTotal =
                ledger.getTotalSavings();
        double newTotal = oldTotal + amount;

        ledger.setTotalSavings(newTotal);

        savingsLedgerRepository.save(ledger);

        Map<String, Object> result =
                new HashMap<>();
        result.put("success", true);
        result.put("message",
                "₹" + Math.round(amount)
                        + " added to total savings!");
        result.put("amountAdded",
                Math.round(amount * 100.0)
                        / 100.0);
        result.put("previousTotal",
                Math.round(
                        oldTotal * 100.0)
                        / 100.0);
        result.put("newTotal",
                Math.round(
                        newTotal * 100.0)
                        / 100.0);
        result.put("note",
                note != null ? note : "");
        return result;
    }

    // ==========================================
    // MANUAL DEDUCT — User removes amount
    // ==========================================

    public Map<String, Object>
    manualDeductSavings(
            Long userId, double amount,
            String note) {

        if (amount <= 0) {
            throw new RuntimeException(
                    "Amount must be positive");
        }

        SavingsLedger ledger =
                getOrCreate(userId);

        double oldTotal =
                ledger.getTotalSavings();

        if (amount > oldTotal) {
            throw new RuntimeException(
                    "Cannot deduct ₹"
                            + Math.round(amount)
                            + " — only ₹"
                            + Math.round(oldTotal)
                            + " available");
        }

        double newTotal = oldTotal - amount;
        ledger.setTotalSavings(newTotal);

        savingsLedgerRepository.save(ledger);

        Map<String, Object> result =
                new HashMap<>();
        result.put("success", true);
        result.put("message",
                "₹" + Math.round(amount)
                        + " deducted from savings");
        result.put("amountDeducted",
                Math.round(amount * 100.0)
                        / 100.0);
        result.put("previousTotal",
                Math.round(
                        oldTotal * 100.0)
                        / 100.0);
        result.put("newTotal",
                Math.round(
                        newTotal * 100.0)
                        / 100.0);
        result.put("note",
                note != null ? note : "");
        return result;
    }

    // ==========================================
    // SET AUTO TRANSFER
    // ==========================================

    public Map<String, Object>
    setAutoTransfer(
            Long userId, boolean enabled) {

        SavingsLedger ledger =
                getOrCreate(userId);
        ledger.setAutoTransferEnabled(enabled);
        savingsLedgerRepository.save(ledger);

        Map<String, Object> result =
                new HashMap<>();
        result.put("success", true);
        result.put("autoTransferEnabled",
                enabled);
        result.put("message",
                "Auto transfer "
                        + (enabled
                        ? "enabled"
                        : "disabled"));
        return result;
    }

    // ==========================================
    // AUTO TRANSFER CHECK
    // Called on login/dashboard load
    // ==========================================

    public Map<String, Object>
    checkAndAutoTransfer(Long userId) {

        SavingsLedger ledger =
                getOrCreate(userId);

        if (!Boolean.TRUE.equals(
                ledger.getAutoTransferEnabled())) {
            Map<String, Object> result =
                    new HashMap<>();
            result.put("transferred", false);
            result.put("message",
                    "Auto transfer disabled");
            return result;
        }

        if (checkIfTransferredThisMonth(
                ledger)) {
            Map<String, Object> result =
                    new HashMap<>();
            result.put("transferred", false);
            result.put("message",
                    "Already transferred "
                            + "this month");
            return result;
        }

        // Check if it's a new month
        // (i.e., last transfer was prev month)
        boolean isNewMonth =
                isNewMonthStarted(ledger);

        if (isNewMonth) {
            return transferMonthlySavings(
                    userId);
        }

        Map<String, Object> result =
                new HashMap<>();
        result.put("transferred", false);
        result.put("message",
                "Month not yet ended");
        return result;
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private boolean checkIfTransferredThisMonth(
            SavingsLedger ledger) {

        if (ledger.getLastTransferMonth()
                == null) {
            return false;
        }
        return ledger.getLastTransferMonth()
                .equals(getCurrentMonthYear());
    }

    private boolean isNewMonthStarted(
            SavingsLedger ledger) {

        if (ledger.getLastTransferDate()
                == null) {
            return true;
        }

        LocalDateTime lastTransfer =
                ledger.getLastTransferDate();
        LocalDateTime now =
                LocalDateTime.now();

        return now.getYear()
                > lastTransfer.getYear()
                || (now.getYear()
                == lastTransfer.getYear()
                && now.getMonthValue()
                > lastTransfer
                .getMonthValue());
    }

    private String getCurrentMonthYear() {
        return LocalDateTime.now()
                .format(DateTimeFormatter
                        .ofPattern("MMMM-yyyy"))
                .toUpperCase();
    }

    private String getEmergencyStatus(
            double coverageMonths) {
        if (coverageMonths >= 6) {
            return "FULLY_FUNDED";
        } else if (coverageMonths >= 3) {
            return "PARTIALLY_FUNDED";
        } else if (coverageMonths >= 1) {
            return "LOW";
        } else {
            return "AT_RISK";
        }
    }

    // ==========================================
    // GET PREDICTED EXPENSES
    // Returns last month expenses as prediction
    // ==========================================

    public Map<String, Object>
    getPredictedExpenses(Long userId) {

        double currentMonth = expenseService
                .getCurrentMonthExpenses(userId);
        double lastMonth = expenseService
                .getLastMonthExpenses(userId);

        Map<String, Object> result =
                new HashMap<>();
        result.put("currentMonthExpenses",
                currentMonth);
        result.put("lastMonthExpenses",
                lastMonth);
        result.put("predictedExpenses",
                lastMonth);
        result.put("hasCurrentData",
                currentMonth > 0);
        result.put("prediction",
                currentMonth == 0
                        && lastMonth > 0);
        return result;
    }
}