package com.backend.freight.domain.user.exception;

@SuppressWarnings("serial")
public class TooManyAttemptsException extends RuntimeException {

	public TooManyAttemptsException(String message) {
		super(message);
	}
}
