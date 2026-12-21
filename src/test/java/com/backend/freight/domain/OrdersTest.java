package com.backend.freight.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.backend.freight.domain.order.exception.BusinessException;
import com.backend.freight.domain.order.exception.InvalidStateException;
import com.backend.freight.domain.order.model.OrderStatus;
import com.backend.freight.domain.order.model.Orders;
import com.backend.freight.domain.user.model.Role;
import com.backend.freight.domain.user.model.Users;

class OrdersTest {

	private Users user() {
		return new Users("Maria Silva", "923456789", "maria@test.local", "hash", Role.USER);
	}

	private Orders order(BigDecimal amount) {
		return new Orders(user(), "Roupa", "Camisa Azul", 1, "https://example.com/p", "TRK-1",
				amount, new BigDecimal("0.5"));
	}

	@Test
	void calculatesFeeAndAmountToPay() {
		Orders order = order(new BigDecimal("100.00"));

		assertThat(order.getAgtFee()).isEqualByComparingTo("16.00");
		assertThat(order.getAmountToPay()).isEqualByComparingTo("71.00");
	}

	@Test
	void roundsFeeToTwoDecimals() {
		Orders order = order(new BigDecimal("33.33"));

		assertThat(order.getAgtFee()).isEqualByComparingTo("5.33");
	}

	@Test
	void generatesSlugAndKeepsQuantity() {
		Orders order = new Orders(user(), "Roupa", "Camisa Azul Ação", 3, "https://example.com/p", "TRK-1",
				new BigDecimal("10"), null);

		assertThat(order.getSlug()).startsWith("camisa-azul-acao-");
		assertThat(order.getQuantity()).isEqualTo(3);
		assertThat(order.getStatus()).isEqualTo(OrderStatus.WAITING_PRODUCT);
	}

	@Test
	void rejectsNonPositiveAmount() {
		assertThatThrownBy(() -> order(BigDecimal.ZERO)).isInstanceOf(BusinessException.class);
	}

	@Test
	void followsTheWholeFlowAndStopsAtDelivered() {
		Orders order = order(new BigDecimal("10"));

		order.advance();
		assertThat(order.getStatus()).isEqualTo(OrderStatus.RECEIVED);
		assertThat(order.getReceivedAt()).isNotNull();

		order.advance();
		assertThat(order.getStatus()).isEqualTo(OrderStatus.CONSOLIDATED);

		order.advance();
		assertThat(order.getStatus()).isEqualTo(OrderStatus.SENT);
		assertThat(order.getSentAt()).isNotNull();

		order.advance();
		assertThat(order.getStatus()).isEqualTo(OrderStatus.READY_FOR_PICKUP);

		order.advance();
		assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
		assertThat(order.getDeliveredAt()).isNotNull();

		assertThatThrownBy(order::advance).isInstanceOf(InvalidStateException.class);
	}

	@Test
	void cannotSkipSteps() {
		Orders order = order(new BigDecimal("10"));

		assertThatThrownBy(order::send).isInstanceOf(InvalidStateException.class);
		assertThatThrownBy(order::deliver).isInstanceOf(InvalidStateException.class);
	}

}
