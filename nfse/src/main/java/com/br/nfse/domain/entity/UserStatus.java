package com.br.nfse.domain.entity;

public enum UserStatus {
    ACTIVE("ATIVO"),
    INACTIVE("INATIVO");

    private final String databaseValue;

    UserStatus(String databaseValue) {
        this.databaseValue = databaseValue;
    }

    public String getDatabaseValue() {
        return databaseValue;
    }

    public static UserStatus fromDatabaseValue(String value) {
        if (value == null || value.isBlank()) {
            return ACTIVE;
        }
        for (UserStatus status : values()) {
            if (status.databaseValue.equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        return ACTIVE;
    }
}
