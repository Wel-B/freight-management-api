package com.backend.freight.application.order.usecase;

import org.springframework.stereotype.Component;

import com.backend.freight.domain.order.exception.OrderNotFoundException;
import com.backend.freight.domain.order.model.Orders;
import com.backend.freight.domain.order.repository.OrderRepository;
import com.backend.freight.infrastructure.security.CurrentUser;

// Regra de visibilidade: o dono ou o administrador; para os outros o pedido não existe
@Component
public class OrderAccess {

	private final OrderRepository orderRepository;
	private final CurrentUser currentUser;

	public OrderAccess(OrderRepository orderRepository, CurrentUser currentUser) {
		this.orderRepository = orderRepository;
		this.currentUser = currentUser;
	}

	// deve ser chamado dentro de uma transacção (o utilizador do pedido é carregado a pedido)
	public Orders loadVisibleOrder(Long id) {
		Orders order = orderRepository.findById(id)
				.orElseThrow(() -> new OrderNotFoundException("Pedido não encontrado"));

		boolean owner = order.getUser().getEmail().equals(currentUser.email());
		if (!owner && !currentUser.isAdmin()) {
			throw new OrderNotFoundException("Pedido não encontrado");
		}
		return order;
	}

}
