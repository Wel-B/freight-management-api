package com.cursobackend.aula6.domain.order.exception;

@SuppressWarnings("serial")
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
