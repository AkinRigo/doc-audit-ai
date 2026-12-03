package com.akin.docaudit.exception;

public class InvalidTenantIdException extends IllegalArgumentException {

    public InvalidTenantIdException() {
        super("tenantId deve conter apenas letras, números, hífen ou underscore");
    }
}
