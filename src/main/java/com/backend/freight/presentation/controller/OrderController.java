package com.backend.freight.presentation.controller;

import java.util.List;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backend.freight.application.order.dto.OrderRequestDTO;
import com.backend.freight.application.order.dto.OrderResponseDTO;
import com.backend.freight.application.order.usecase.AdvanceOrderStatus;
import com.backend.freight.application.order.usecase.CreateOrder;
import com.backend.freight.application.order.usecase.GetOrder;
import com.backend.freight.application.order.usecase.GetOrderInvoice;
import com.backend.freight.application.order.usecase.SearchOrderByStatus;
import com.backend.freight.domain.order.model.OrderStatus;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/order")
public class OrderController {

	private final CreateOrder createOrder;
	private final SearchOrderByStatus searchByStatus;
	private final GetOrder getOrder;
	private final GetOrderInvoice getOrderInvoice;
	private final AdvanceOrderStatus advanceOrderStatus;

	public OrderController(CreateOrder createOrder, SearchOrderByStatus searchByStatus, GetOrder getOrder,
			GetOrderInvoice getOrderInvoice, AdvanceOrderStatus advanceOrderStatus) {
		this.createOrder = createOrder;
		this.searchByStatus = searchByStatus;
		this.getOrder = getOrder;
		this.getOrderInvoice = getOrderInvoice;
		this.advanceOrderStatus = advanceOrderStatus;
	}

	// multipart: parte "order" (JSON) e parte "invoice" (PDF, opcional)
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<OrderResponseDTO> create(
			@RequestPart("order") @Valid OrderRequestDTO order,
			@RequestPart(value = "invoice", required = false) MultipartFile invoice) {

		return ResponseEntity.status(HttpStatus.CREATED).body(createOrder.execute(order, invoice));
	}

	@GetMapping("/status")
	public ResponseEntity<List<OrderResponseDTO>> searchByStatus(@RequestParam OrderStatus status) {
		return ResponseEntity.ok(searchByStatus.execute(status));
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderResponseDTO> get(@PathVariable Long id) {
		return ResponseEntity.ok(getOrder.execute(id));
	}

	@GetMapping("/{id}/invoice")
	public ResponseEntity<Resource> invoice(@PathVariable Long id) {
		GetOrderInvoice.InvoiceFile file = getOrderInvoice.execute(id);

		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.inline().filename(file.downloadName()).build().toString())
				.body(new FileSystemResource(file.path()));
	}

	// só o administrador avança o estado do pedido
	@PatchMapping("/{id}/advance")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<OrderResponseDTO> advance(@PathVariable Long id) {
		return ResponseEntity.ok(advanceOrderStatus.execute(id));
	}

}
