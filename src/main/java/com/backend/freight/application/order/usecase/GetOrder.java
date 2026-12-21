package com.backend.freight.application.order.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.application.order.dto.OrderResponseDTO;
import com.backend.freight.application.order.mapper.OrderMapper;
import com.backend.freight.domain.order.model.Orders;

@Service
public class GetOrder {

	private final OrderAccess access;
	private final OrderMapper mapper;

	public GetOrder(OrderAccess access, OrderMapper mapper) {
		this.access = access;
		this.mapper = mapper;
	}

	@Transactional(readOnly = true)
	public OrderResponseDTO execute(Long id) {
		Orders order = access.loadVisibleOrder(id);
		return mapper.toResponseDTO(order);
	}

}
