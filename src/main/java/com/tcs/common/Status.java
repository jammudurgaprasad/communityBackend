package com.tcs.common;

public class Status {

    public enum OrgVerificationStatus {
        PENDING, APPROVED, REJECTED
    }

    public enum EventStatus {
        DRAFT, PENDING, APPROVED, REJECTED, ACTIVE, CANCELLED, COMPLETED
    }

    public enum RegistrationStatus {
        REGISTERED, ATTENDED, CANCELLED, NO_SHOW
    }

    public enum AttendanceStatus {
        REGISTERED, ATTENDED, CANCELLED, NO_SHOW
    }

    public enum VolunteerStatus {
        PENDING, ACCEPTED, REJECTED, WITHDRAWN
    }

    public enum ReportStatus {
        SUBMITTED, UNDER_REVIEW, RESOLVED, DISMISSED
    }

    public enum OrganizerVerificationStatus {
        PENDING, APPROVED, REJECTED
    }
}
