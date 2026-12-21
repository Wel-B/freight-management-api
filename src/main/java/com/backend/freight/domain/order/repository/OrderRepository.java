package com.backend.freight.domain.order.repository;

import java.util.List;
import java.util.Optional;

import com.backend.freight.domain.order.model.OrderStatus;
import com.backend.freight.domain.order.model.Orders;

public interface OrderRepository {

	Orders save(Orders orders);

	Optional<Orders> findById(Long id);

	// pedidos mais recentes primeiro, com limite de resultados
	List<Orders> findLatestByStatus(OrderStatus status, int limit);

	List<Orders> findLatestByUserAndStatus(Long userId, OrderStatus status, int limit);

}
