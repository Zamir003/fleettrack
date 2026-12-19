package com.devlab.fleettrack.exception;

import org.springframework.http.HttpStatus;

// Sorğu formal olaraq düzgündür, amma biznes qaydasını pozur (məs. silinmiş maşına sürücü təhkimi)
public class BusinessRuleException extends ApiException {

    public BusinessRuleException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
