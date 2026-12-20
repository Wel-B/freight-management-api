package com.cursobackend.aula6.application.order.usecase;

import org.slf4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.cursobackend.aula6.application.order.dto.OrderRequestDTO;
import com.cursobackend.aula6.application.order.dto.OrderResponseDTO;
import com.cursobackend.aula6.application.order.mapper.OrderMapper;
import com.cursobackend.aula6.application.order.usecase.InvoiceStorageService.StoredInvoice;
import com.cursobackend.aula6.domain.order.exception.InvalidStateException;
import com.cursobackend.aula6.domain.order.model.Orders;
import com.cursobackend.aula6.domain.order.repository.OrderRepository;
import com.cursobackend.aula6.domain.user.exception.UserNotFoundException;
import com.cursobackend.aula6.domain.user.model.UserStatus;
import com.cursobackend.aula6.domain.user.model.Users;
import com.cursobackend.aula6.domain.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class CreateOrder {

	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final OrderMapper mapper;
	private final InvoiceStorageService invoices;
	
	private static final Logger log = org.slf4j.LoggerFactory.getLogger(CreateOrder.class);
	
	public CreateOrder(OrderRepository orderRepository, UserRepository userRepository, OrderMapper mapper, InvoiceStorageService invoices) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
		this.mapper = mapper;
		this.invoices = invoices;
	}
	
	public OrderResponseDTO execute(OrderRequestDTO request, MultipartFile invoice) {
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		String email = auth.getName();
		
		Users users = userRepository.findByEmail(email)
				.orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));
		
		if (users.getStatus() != UserStatus.ACTIVE) {
			throw new InvalidStateException("Conta inactiva");
		}

		log.info("Creating the order | trackingNumber = {} |", request.trackingNumber());
		
		Orders orders = new Orders(
				users,
				request.category(),
				request.product(),
				request.quantity(),
				request.link(),
				request.trackingNumber(),
				request.declaredAmount(),
				request.declaredWeight()
				);
		applyInvoice(orders, invoice);
		
		orderRepository.save(orders);
		
		log.info("Order created successfully | ID = {} | status = {} |", orders.getId(), orders.getStatus());
		
		return mapper.toResponseDTO(orders);
	}
	
    private void applyInvoice(Orders orders, MultipartFile invoice) {
        if (invoice == null || invoice.isEmpty()) {
            return;
        }
        StoredInvoice stored = invoices.store(invoice);
        orders.getInvoiceUrl();
        orders.setInvoiceUrl(stored.url());
    }
	
}
