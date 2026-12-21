package com.backend.freight.domain.order.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.backend.freight.domain.order.exception.BusinessException;
import com.backend.freight.domain.order.exception.InvalidStateException;
import com.backend.freight.domain.user.model.Users;
import com.backend.freight.util.Slugs;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Orders {

	// taxa fixa e taxa AGT (16%) sobre o valor declarado
	private static final BigDecimal FLAT_FEE = new BigDecimal("55.00");
	private static final BigDecimal AGT_RATE = new BigDecimal("0.16");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 160, unique = true, updatable = false)
	private String slug;

	@Column(nullable = false, length = 100)
	private String category;

	@Column(nullable = false, length = 300)
	private String product;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false, length = 500)
	private String link;

	@Column(name = "tracking_number", nullable = false, length = 100)
	private String trackingNumber;

	@Column(name = "declared_amount", nullable = false, precision = 14, scale = 2)
	private BigDecimal declaredAmount;

	@Column(name = "declared_weight", precision = 10, scale = 3)
	private BigDecimal declaredWeight;

	@Column(name = "agt_fee", nullable = false, precision = 14, scale = 2)
	private BigDecimal agtFee;

	@Column(name = "amount_to_pay", nullable = false, precision = 14, scale = 2)
	private BigDecimal amountToPay;

	@Column(name = "invoice_file", length = 100)
	private String invoiceFile;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, updatable = false)
	private Users user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "received_at")
	private Instant receivedAt;

	@Column(name = "sent_at")
	private Instant sentAt;

	@Column(name = "delivered_at")
	private Instant deliveredAt;

	protected Orders() {
	}

	public Orders(
			Users user,
			String category,
			String product,
			int quantity,
			String link,
			String trackingNumber,
			BigDecimal declaredAmount,
			BigDecimal declaredWeight) {

		if (user == null) {
			throw new BusinessException("Utilizador é obrigatório");
		}
		if (declaredAmount == null || declaredAmount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException("Valor inválido");
		}
		if (quantity <= 0) {
			throw new BusinessException("Quantidade inválida");
		}
		if (product == null || product.isBlank()) {
			throw new BusinessException("Produto inválido");
		}

		this.user = user;
		this.category = category;
		this.product = product;
		this.quantity = quantity;
		this.link = link;
		this.trackingNumber = trackingNumber;
		this.declaredAmount = declaredAmount.setScale(2, RoundingMode.HALF_UP);
		this.declaredWeight = declaredWeight;
		this.agtFee = this.declaredAmount.multiply(AGT_RATE).setScale(2, RoundingMode.HALF_UP);
		this.amountToPay = FLAT_FEE.add(this.agtFee);
		this.slug = Slugs.slugify(product) + "-" + UUID.randomUUID().toString().substring(0, 8);
		this.status = OrderStatus.WAITING_PRODUCT;
	}

	public Long getId() { return id; }

	public String getSlug() { return slug; }

	public String getCategory() { return category; }

	public String getProduct() { return product; }

	public int getQuantity() { return quantity; }

	public String getLink() { return link; }

	public String getTrackingNumber() { return trackingNumber; }

	public BigDecimal getDeclaredAmount() { return declaredAmount; }

	public BigDecimal getDeclaredWeight() { return declaredWeight; }

	public BigDecimal getAgtFee() { return agtFee; }

	public BigDecimal getAmountToPay() { return amountToPay; }

	public String getInvoiceFile() { return invoiceFile; }

	public Users getUser() { return user; }

	public OrderStatus getStatus() { return status; }

	public Instant getCreatedAt() { return createdAt; }

	public Instant getReceivedAt() { return receivedAt; }

	public Instant getSentAt() { return sentAt; }

	public Instant getDeliveredAt() { return deliveredAt; }

	public boolean hasInvoice() { return invoiceFile != null; }

	public void attachInvoice(String invoiceFile) {
		this.invoiceFile = invoiceFile;
	}

	// avança o pedido para o estado seguinte do fluxo
	public void advance() {
		switch (status) {
			case WAITING_PRODUCT -> receive();
			case RECEIVED -> consolidate();
			case CONSOLIDATED -> send();
			case SENT -> readyForPickup();
			case READY_FOR_PICKUP -> deliver();
			case DELIVERED -> throw new InvalidStateException("O pedido já foi entregue");
		}
	}

	public void receive() {
		if (status != OrderStatus.WAITING_PRODUCT) {
			throw new InvalidStateException("Pedido não pode mudar para RECEBIDO");
		}
		status = OrderStatus.RECEIVED;
		receivedAt = Instant.now();
	}

	public void consolidate() {
		if (status != OrderStatus.RECEIVED) {
			throw new InvalidStateException("Pedido não pode mudar para CONSOLIDADO");
		}
		status = OrderStatus.CONSOLIDATED;
	}

	public void send() {
		if (status != OrderStatus.CONSOLIDATED) {
			throw new InvalidStateException("Pedido não pode mudar para ENVIADO");
		}
		status = OrderStatus.SENT;
		sentAt = Instant.now();
	}

	public void readyForPickup() {
		if (status != OrderStatus.SENT) {
			throw new InvalidStateException("Pedido não pode mudar para PRONTO PARA LEVANTAMENTO");
		}
		status = OrderStatus.READY_FOR_PICKUP;
	}

	public void deliver() {
		if (status != OrderStatus.READY_FOR_PICKUP) {
			throw new InvalidStateException("Pedido não pode mudar para ENTREGUE");
		}
		status = OrderStatus.DELIVERED;
		deliveredAt = Instant.now();
	}

}
