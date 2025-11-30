package com.example.onlyoffice.service;

/**
 * OnlyOffice 相关异常。
 */
public class OnlyOfficeException extends RuntimeException {

    public OnlyOfficeException(String message) {
        super(message);
    }

    public OnlyOfficeException(String message, Throwable cause) {
        super(message, cause);
    }
}
