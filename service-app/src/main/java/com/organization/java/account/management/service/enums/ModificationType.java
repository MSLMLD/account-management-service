package com.organization.java.account.management.service.enums;

public enum ModificationType {
    CONTACT_INFO("contact_info"),
    BANK_ACCOUNT("bank_account"),
    ADDRESS("address"),
    DDPI_STATUS("ddpi_status");
    
    private final String value;
    
    ModificationType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static ModificationType fromValue(String value) {
        for (ModificationType type : ModificationType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown modification type: " + value);
    }
}
