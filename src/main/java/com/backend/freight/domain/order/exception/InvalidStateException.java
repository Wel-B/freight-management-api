package com.backend.freight.domain.order.exception;

@SuppressWarnings("serial")
public class InvalidStateException extends RuntimeException {

	public InvalidStateException(String message) {
		super(message);
	}
}
