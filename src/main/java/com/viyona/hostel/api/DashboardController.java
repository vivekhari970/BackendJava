package com.viyona.hostel.api;

import com.viyona.hostel.api.dto.DashboardResponse;
import com.viyona.hostel.service.DashboardService;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * status: ALL | ACTIVE | PENDING
     */
    @GetMapping
    public DashboardResponse get(@RequestParam("month") @Pattern(regexp = "^\\d{4}-\\d{2}$") String month,
            @RequestParam(value = "status", defaultValue = "ALL") String status,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "room", required = false) String room,
            @RequestParam(value = "statsOnly", defaultValue = "false") boolean statsOnly) {
        return dashboardService.getDashboard(month, status, search, room, statsOnly);
    }
}
