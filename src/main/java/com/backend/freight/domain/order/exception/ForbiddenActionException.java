package com.backend.freight.domain.order.exception;

@SuppressWarnings("serial")
public class ForbiddenActionException extends RuntimeException {

	public ForbiddenActionException(String message) {
		super(message);
	}
}
