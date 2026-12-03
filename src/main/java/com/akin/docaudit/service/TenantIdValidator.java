package com.akin.docaudit.service;

import com.akin.docaudit.exception.InvalidTenantIdException;

final class TenantIdValidator {

    private TenantIdValidator() {
    }

    static void validate(String tenantId) {
        if (tenantId == null || !tenantId.matches("^[a-zA-Z0-9_-]+$")) {
            throw new InvalidTenantIdException();
        }
    }
}
