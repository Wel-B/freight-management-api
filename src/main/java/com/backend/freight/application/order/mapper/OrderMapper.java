package com.backend.freight.application.order.mapper;

import org.springframework.stereotype.Component;

import com.backend.freight.application.order.dto.OrderResponseDTO;
import com.backend.freight.domain.order.model.Orders;

@Component
public class OrderMapper {

	public OrderResponseDTO toResponseDTO(Orders orders) {

		return new OrderResponseDTO(
				orders.getId(),
				orders.getStatus().name(),
				orders.getCreatedAt(),
				orders.getSlug(),
				orders.getCategory(),
				orders.getProduct(),
				orders.getQuantity(),
				orders.getLink(),
				orders.getTrackingNumber(),
				orders.getDeclaredAmount(),
				orders.getDeclaredWeight(),
				orders.getAgtFee(),
				orders.getAmountToPay(),
				orders.hasInvoice(),
				orders.getReceivedAt(),
				orders.getSentAt(),
				orders.getDeliveredAt()
		);

	}

}
