package com.cursobackend.aula6.presentation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cursobackend.aula6.application.order.dto.OrderRequestDTO;
import com.cursobackend.aula6.application.order.dto.OrderResponseDTO;
import com.cursobackend.aula6.application.order.usecase.CreateOrder;
import com.cursobackend.aula6.application.order.usecase.SearchOrderByStatus;
import com.cursobackend.aula6.domain.order.model.OrderStatus;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/order")
public class OrderController {

	private final CreateOrder createOrder;
	private final SearchOrderByStatus searchByStatus;
	
	public OrderController(CreateOrder createOrder,
			SearchOrderByStatus searchByStatus) {
		
		this.createOrder = createOrder;
		this.searchByStatus = searchByStatus;
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<OrderResponseDTO> create(@Valid @RequestBody OrderRequestDTO dto, MultipartFile invoice) {
		
		return ResponseEntity.status(HttpStatus.CREATED).body(createOrder.execute(dto, invoice));
	}
	
	@GetMapping("/status")
	public ResponseEntity<List<OrderResponseDTO>> searchByStatus(@RequestParam OrderStatus status) {
		
		return ResponseEntity.ok(searchByStatus.execute(status));
	}
	
}
