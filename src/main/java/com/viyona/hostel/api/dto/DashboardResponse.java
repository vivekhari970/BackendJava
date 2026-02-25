package com.viyona.hostel.api.dto;

import java.util.List;

public class DashboardResponse {
    private String month;
    private MonthlySummaryResponse summary;
    private List<DashboardItemResponse> items;

    public DashboardResponse() {}

    public DashboardResponse(String month, MonthlySummaryResponse summary, List<DashboardItemResponse> items) {
        this.month = month;
        this.summary = summary;
        this.items = items;
    }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public MonthlySummaryResponse getSummary() { return summary; }
    public void setSummary(MonthlySummaryResponse summary) { this.summary = summary; }

    public List<DashboardItemResponse> getItems() { return items; }
    public void setItems(List<DashboardItemResponse> items) { this.items = items; }
}
