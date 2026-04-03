package com.organization.java.account.management.service.enums;

public enum RequestStatus {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed"),
    FAILED("failed"),
    ROLLED_BACK("rolled_back");
    
    private final String value;
    
    RequestStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static RequestStatus fromValue(String value) {
        for (RequestStatus status : RequestStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown request status: " + value);
    }
}
