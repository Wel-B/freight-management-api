package com.backend.freight.application.order.usecase;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.freight.domain.order.exception.OrderNotFoundException;
import com.backend.freight.domain.order.model.Orders;

@Service
public class GetOrderInvoice {

	public record InvoiceFile(Path path, String downloadName) {
	}

	private final OrderAccess access;
	private final InvoiceStorageService invoices;

	public GetOrderInvoice(OrderAccess access, InvoiceStorageService invoices) {
		this.access = access;
		this.invoices = invoices;
	}

	@Transactional(readOnly = true)
	public InvoiceFile execute(Long id) {
		Orders order = access.loadVisibleOrder(id);

		if (!order.hasInvoice()) {
			throw new OrderNotFoundException("Este pedido não tem fatura");
		}

		Path path = invoices.resolve(order.getInvoiceFile());
		if (!Files.isRegularFile(path)) {
			throw new OrderNotFoundException("Fatura não encontrada");
		}

		return new InvoiceFile(path, "fatura-" + order.getId() + ".pdf");
	}

}
