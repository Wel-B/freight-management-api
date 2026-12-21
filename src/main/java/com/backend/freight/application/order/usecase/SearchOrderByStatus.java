package com.backend.freight.application.order.usecase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.application.order.dto.OrderResponseDTO;
import com.backend.freight.application.order.mapper.OrderMapper;
import com.backend.freight.domain.order.model.OrderStatus;
import com.backend.freight.domain.order.model.Orders;
import com.backend.freight.domain.order.repository.OrderRepository;
import com.backend.freight.domain.user.exception.UserNotFoundException;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;
import com.backend.freight.infrastructure.security.CurrentUser;

@Service
public class SearchOrderByStatus {

	private static final int MAX_RESULTS = 100;

	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final OrderMapper mapper;
	private final CurrentUser currentUser;

	public SearchOrderByStatus(OrderRepository orderRepository, UserRepository userRepository,
			OrderMapper mapper, CurrentUser currentUser) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
		this.mapper = mapper;
		this.currentUser = currentUser;
	}

	// o administrador vê todos os pedidos; o utilizador só vê os seus
	@Transactional(readOnly = true)
	public List<OrderResponseDTO> execute(OrderStatus status) {

		List<Orders> orders;

		if (currentUser.isAdmin()) {
			orders = orderRepository.findLatestByStatus(status, MAX_RESULTS);
		} else {
			Users user = userRepository.findByEmail(currentUser.email())
					.orElseThrow(() -> new UserNotFoundException("Utilizador não encontrado"));
			orders = orderRepository.findLatestByUserAndStatus(user.getId(), status, MAX_RESULTS);
		}

		return orders.stream().map(mapper::toResponseDTO).toList();
	}

}
