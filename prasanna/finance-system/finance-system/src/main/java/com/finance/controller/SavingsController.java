package com.finance.controller;

import com.finance.service.SavingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/savings")
@RequiredArgsConstructor
@CrossOrigin(
        origins = {
                "http://localhost:3000",
                "http://localhost:5173"
        },
        allowedHeaders = "*",
        methods = {
                RequestMethod.GET,
                RequestMethod.POST,
                RequestMethod.PUT,
                RequestMethod.DELETE,
                RequestMethod.OPTIONS
        }
)
public class SavingsController {

    private final SavingsService
            savingsService;

    // ==========================================
    // GET TOTAL SAVINGS SUMMARY
    // GET /api/savings/total/{userId}
    // ==========================================

    @GetMapping("/total/{userId}")
    public ResponseEntity<?> getTotalSavings(
            @PathVariable Long userId) {
        try {
            Map<String, Object> result =
                    savingsService
                            .getTotalSavings(userId);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // TRANSFER MONTHLY SAVINGS TO TOTAL
    // POST /api/savings/transfer/{userId}
    // ==========================================

    @PostMapping("/transfer/{userId}")
    public ResponseEntity<?> transferSavings(
            @PathVariable Long userId) {
        try {
            Map<String, Object> result =
                    savingsService
                            .transferMonthlySavings(
                                    userId);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // MANUAL ADD SAVINGS
    // POST /api/savings/add/{userId}
    // Body: { "amount": 5000, "note": "bonus" }
    // ==========================================

    @PostMapping("/add/{userId}")
    public ResponseEntity<?> manualAddSavings(
            @PathVariable Long userId,
            @RequestBody Map<String, Object>
                    request) {
        try {
            double amount = getDouble(
                    request, "amount");
            String note = getString(
                    request, "note");

            if (amount <= 0) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "success", false,
                                "message",
                                "Amount must be "
                                        + "greater than 0"));
            }

            Map<String, Object> result =
                    savingsService
                            .manualAddSavings(
                                    userId,
                                    amount,
                                    note);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // MANUAL DEDUCT SAVINGS
    // POST /api/savings/deduct/{userId}
    // Body: { "amount": 2000, "note": "spent" }
    // ==========================================

    @PostMapping("/deduct/{userId}")
    public ResponseEntity<?> manualDeductSavings(
            @PathVariable Long userId,
            @RequestBody Map<String, Object>
                    request) {
        try {
            double amount = getDouble(
                    request, "amount");
            String note = getString(
                    request, "note");

            if (amount <= 0) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "success", false,
                                "message",
                                "Amount must be "
                                        + "greater than 0"));
            }

            Map<String, Object> result =
                    savingsService
                            .manualDeductSavings(
                                    userId,
                                    amount,
                                    note);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // SET AUTO TRANSFER ON/OFF
    // POST /api/savings/auto-transfer/{userId}
    // Body: { "enabled": true }
    // ==========================================

    @PostMapping("/auto-transfer/{userId}")
    public ResponseEntity<?> setAutoTransfer(
            @PathVariable Long userId,
            @RequestBody Map<String, Object>
                    request) {
        try {
            Boolean enabled =
                    (Boolean) request
                            .get("enabled");

            if (enabled == null) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "success", false,
                                "message",
                                "'enabled' field "
                                        + "required"));
            }

            Map<String, Object> result =
                    savingsService
                            .setAutoTransfer(
                                    userId, enabled);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // CHECK AND AUTO TRANSFER
    // POST /api/savings/check-auto/{userId}
    // Called on dashboard load
    // ==========================================

    @PostMapping("/check-auto/{userId}")
    public ResponseEntity<?> checkAutoTransfer(
            @PathVariable Long userId) {
        try {
            Map<String, Object> result =
                    savingsService
                            .checkAndAutoTransfer(
                                    userId);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // GET PREDICTED EXPENSES
    // GET /api/savings/predicted-expenses/{userId}
    // ==========================================

    @GetMapping("/predicted-expenses/{userId}")
    public ResponseEntity<?> getPredictedExpenses(
            @PathVariable Long userId) {
        try {
            Map<String, Object> result =
                    savingsService
                            .getPredictedExpenses(
                                    userId);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // DASHBOARD SUMMARY
    // GET /api/savings/dashboard/{userId}
    // Returns everything needed for dashboard
    // ==========================================

    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<?> getSavingsDashboard(
            @PathVariable Long userId) {
        try {
            // Total savings + emergency fund
            Map<String, Object> savings =
                    savingsService
                            .getTotalSavings(userId);

            // Predicted expenses
            Map<String, Object> predicted =
                    savingsService
                            .getPredictedExpenses(
                                    userId);

            Map<String, Object> dashboard =
                    new HashMap<>();
            dashboard.put("savings", savings);
            dashboard.put("expenses", predicted);
            dashboard.put("success", true);

            return ResponseEntity.ok(dashboard);

        } catch (RuntimeException e) {
            Map<String, Object> error =
                    new HashMap<>();
            error.put("success", false);
            error.put("message",
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private double getDouble(
            Map<String, Object> map,
            String key) {
        Object val = map.get(key);
        if (val instanceof Double)
            return (Double) val;
        if (val instanceof Integer)
            return ((Integer) val).doubleValue();
        if (val instanceof Long)
            return ((Long) val).doubleValue();
        if (val instanceof String) {
            try {
                return Double.parseDouble(
                        (String) val);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private String getString(
            Map<String, Object> map,
            String key) {
        Object val = map.get(key);
        return val != null
                ? val.toString() : null;
    }
}