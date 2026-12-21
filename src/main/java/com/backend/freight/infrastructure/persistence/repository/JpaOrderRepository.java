package com.backend.freight.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.freight.domain.order.model.OrderStatus;
import com.backend.freight.domain.order.model.Orders;
import com.backend.freight.domain.order.repository.OrderRepository;

public interface JpaOrderRepository extends JpaRepository<Orders, Long>, OrderRepository {

	List<Orders> findByStatus(OrderStatus status, Pageable pageable);

	List<Orders> findByUserIdAndStatus(Long userId, OrderStatus status, Pageable pageable);

	@Override
	default List<Orders> findLatestByStatus(OrderStatus status, int limit) {
		return findByStatus(status, latest(limit));
	}

	@Override
	default List<Orders> findLatestByUserAndStatus(Long userId, OrderStatus status, int limit) {
		return findByUserIdAndStatus(userId, status, latest(limit));
	}

	private static Pageable latest(int limit) {
		return PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
	}

}
