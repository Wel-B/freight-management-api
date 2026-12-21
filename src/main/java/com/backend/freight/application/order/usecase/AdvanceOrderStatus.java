package com.backend.freight.application.order.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.application.order.dto.OrderResponseDTO;
import com.backend.freight.application.order.mapper.OrderMapper;
import com.backend.freight.domain.order.exception.OrderNotFoundException;
import com.backend.freight.domain.order.model.Orders;
import com.backend.freight.domain.order.repository.OrderRepository;

// Só o administrador chama este caso de uso (garantido no controller)
@Service
public class AdvanceOrderStatus {

	private static final Logger log = LoggerFactory.getLogger(AdvanceOrderStatus.class);

	private final OrderRepository orderRepository;
	private final OrderMapper mapper;

	public AdvanceOrderStatus(OrderRepository orderRepository, OrderMapper mapper) {
		this.orderRepository = orderRepository;
		this.mapper = mapper;
	}

	@Transactional
	public OrderResponseDTO execute(Long id) {
		Orders order = orderRepository.findById(id)
				.orElseThrow(() -> new OrderNotFoundException("Pedido não encontrado"));

		order.advance();
		orderRepository.save(order);

		log.info("Pedido avançado | id = {} | estado = {}", order.getId(), order.getStatus());

		return mapper.toResponseDTO(order);
	}

}
