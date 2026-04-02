package com.superstore.inventory.controller;

import com.superstore.inventory.dto.ShiftSummaryResponse;
import com.superstore.inventory.service.ShiftReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shifts")
public class ApiShiftController {

    private final ShiftReportService shiftReportService;

    public ApiShiftController(ShiftReportService shiftReportService) {
        this.shiftReportService = shiftReportService;
    }

    @GetMapping("/summary")
    public ShiftSummaryResponse getShiftSummary(@RequestParam String cashier) {
        return shiftReportService.getShiftSummary(cashier);
    }
}
