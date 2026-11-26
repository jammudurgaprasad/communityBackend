package com.tcs.admin.dto;

public class DashboardStatsResponse {
    private long totalUsers;
    private long totalOrganizations;
    private long pendingOrganizations;
    private long totalEvents;
    private long pendingEvents;
    private long totalRegistrations;
    private long pendingVerifications;
    private long totalReports;

    public DashboardStatsResponse() {}

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalOrganizations() { return totalOrganizations; }
    public void setTotalOrganizations(long totalOrganizations) { this.totalOrganizations = totalOrganizations; }
    public long getPendingOrganizations() { return pendingOrganizations; }
    public void setPendingOrganizations(long pendingOrganizations) { this.pendingOrganizations = pendingOrganizations; }
    public long getTotalEvents() { return totalEvents; }
    public void setTotalEvents(long totalEvents) { this.totalEvents = totalEvents; }
    public long getPendingEvents() { return pendingEvents; }
    public void setPendingEvents(long pendingEvents) { this.pendingEvents = pendingEvents; }
    public long getTotalRegistrations() { return totalRegistrations; }
    public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }
    public long getPendingVerifications() { return pendingVerifications; }
    public void setPendingVerifications(long pendingVerifications) { this.pendingVerifications = pendingVerifications; }
    public long getTotalReports() { return totalReports; }
    public void setTotalReports(long totalReports) { this.totalReports = totalReports; }
}
