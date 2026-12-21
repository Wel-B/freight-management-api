package com.backend.freight.domain.order.model;

public enum OrderStatus {
	WAITING_PRODUCT,
	RECEIVED,
	CONSOLIDATED,
	SENT,
	READY_FOR_PICKUP,
	DELIVERED
}
