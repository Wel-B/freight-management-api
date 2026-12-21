package com.backend.freight.application.order.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.backend.freight.application.order.dto.OrderRequestDTO;
import com.backend.freight.application.order.dto.OrderResponseDTO;
import com.backend.freight.application.order.mapper.OrderMapper;
import com.backend.freight.domain.order.exception.InvalidStateException;
import com.backend.freight.domain.order.model.Orders;
import com.backend.freight.domain.order.repository.OrderRepository;
import com.backend.freight.domain.user.exception.UserNotFoundException;
import com.backend.freight.domain.user.model.UserStatus;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.domain.user.repository.UserRepository;
import com.backend.freight.infrastructure.security.CurrentUser;

@Service
public class CreateOrder {

	private static final Logger log = LoggerFactory.getLogger(CreateOrder.class);

	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final OrderMapper mapper;
	private final InvoiceStorageService invoices;
	private final CurrentUser currentUser;

	public CreateOrder(OrderRepository orderRepository, UserRepository userRepository, OrderMapper mapper,
			InvoiceStorageService invoices, CurrentUser currentUser) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
		this.mapper = mapper;
		this.invoices = invoices;
		this.currentUser = currentUser;
	}

	@Transactional
	public OrderResponseDTO execute(OrderRequestDTO request, MultipartFile invoice) {

		Users user = userRepository.findByEmail(currentUser.email())
				.orElseThrow(() -> new UserNotFoundException("Utilizador não encontrado"));

		if (user.getStatus() != UserStatus.ACTIVE) {
			throw new InvalidStateException("Conta inactiva");
		}

		Orders order = new Orders(
				user,
				request.category().trim(),
				request.product().trim(),
				request.quantity(),
				request.link().trim(),
				request.trackingNumber().trim(),
				request.declaredAmount(),
				request.declaredWeight());

		String storedInvoice = null;
		if (invoice != null && !invoice.isEmpty()) {
			storedInvoice = invoices.store(invoice);
			order.attachInvoice(storedInvoice);
		}

		try {
			orderRepository.save(order);
		} catch (RuntimeException e) {
			// não deixa ficheiros órfãos se a gravação falhar
			if (storedInvoice != null) {
				invoices.deleteQuietly(storedInvoice);
			}
			throw e;
		}

		log.info("Pedido criado | id = {} | estado = {}", order.getId(), order.getStatus());

		return mapper.toResponseDTO(order);
	}

}
