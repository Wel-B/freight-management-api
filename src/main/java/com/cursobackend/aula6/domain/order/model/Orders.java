package com.cursobackend.aula6.domain.order.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.cursobackend.aula6.domain.order.exception.InvalidStateException;
import com.cursobackend.aula6.domain.user.model.Users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Orders {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
    @Column(nullable = false, length = 160, unique = true)
	private String slug;
	
    @Column(nullable = false)
	private String product;
	
	@Column(nullable = false)
	private int quantity;
	
	@Column(nullable = false)
	private String link;
	
	@Column(name = "declared_amount", nullable = false)
	private BigDecimal declaredAmount;
	
	@Column(name = "agt_fee")
	private BigDecimal agtFee;
	
	@Column(name = "amount_to_pay")
	private BigDecimal amountToPay;
	
	@Column(name = "tracking_number", nullable = false)
	private String trackingNumber;
	
	@Column(name = "false", updatable = false)
	private Double declaredWeight;
	
	@Column(nullable = false)
	private String category;
	
	@Column(name = "invoice_url", nullable = false)
	private String invoiceUrl;
	
	@ManyToOne
	@JoinColumn(name = "user_id")
	private Users users;
	
	@Enumerated(EnumType.STRING)
	private OrderStatus status;
	
	@CreationTimestamp
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	
	@Column(name = "received_at", updatable = false)
	private LocalDateTime receivedAt;
	
	@Column(name = "sent_at", updatable = false)
	private LocalDateTime sentAt;
	
	@Column(name = "delivered_at", updatable = false)
	private LocalDateTime deliveredAt;
	
	protected Orders() {
	}
	
	public Orders(
			Users users,
			
			String category,
			
			String product,
			
			int quantity,
	
			String link,

			String trackingNumber,
			
			BigDecimal declaredAmount,
			
			Double declaredWeight) {
		
		if(declaredAmount == null || declaredAmount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Valor inválido");
		}
		
		if(users == null) {
			throw new IllegalArgumentException("Usuário é obrigatório");
		}
		
		this.users = users;
		this.category = category;
		this.product = product;
		this.link = link;
		this.declaredAmount = declaredAmount;
		this.agtFee = declaredAmount.multiply(BigDecimal.valueOf(0.16));
		this.amountToPay = BigDecimal.valueOf(55).add(agtFee);
		this.trackingNumber = trackingNumber;
		this.declaredWeight = declaredWeight;
		this.status = OrderStatus.WAITING_PRODUCT;
	}
	
	public Long getId() {return id;}
	
    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }
	
	public String getCategory() {return category;}
	
	public String getProduct() {return product;}
	
	public int getQuantity() {return quantity;}
	
	public String getLink() {return link;}
	
	public String getTrackingNumber() {return trackingNumber;}
	
	public BigDecimal getDeclaredAmount() {return declaredAmount;}
	
	public BigDecimal getAgtFee() {return agtFee;}
	
	public BigDecimal getAmountToPay() {return amountToPay;}
	
	public Double getDeclaredWeight() {return declaredWeight;}
	
	public Users getUsers() {return users;}
	
	public OrderStatus getStatus() {return status;}
	
	public LocalDateTime getCreatedAt() {return createdAt;}
	
	public LocalDateTime getReceivedAt() {return receivedAt;}
	
	public LocalDateTime getCreationDate() {return sentAt;}
	
	public LocalDateTime getDeliveredAt() {return deliveredAt;}
	
    public String getInvoiceUrl() {
        return invoiceUrl;
    }

    public void setInvoiceUrl(String invoiceUrl) {
        this.invoiceUrl = invoiceUrl;
    }
	
	
	public void setReceived() {
		
		if (status != OrderStatus.WAITING_PRODUCT) {
			throw new InvalidStateException("Produto não pode mudar para RECEBIDO");
		}
		status = OrderStatus.RECEIVED;
		receivedAt = LocalDateTime.now();
	}
	
	public void setConsolidated() {
		
		if (status != OrderStatus.RECEIVED) {
			throw new InvalidStateException("Produto não pode mudar para CONSOLIDADO");
		}
		status = OrderStatus.CONSOLIDATED;
		
	}
	
	public void setSent() {
		
		if (status != OrderStatus.CONSOLIDATED) {
			throw new InvalidStateException("Produto não pode mudar para ENVIADO");
		}
		status = OrderStatus.SENT;
		sentAt = LocalDateTime.now();
	}
	
	public void setReadyForPickup() {
		
		if (status != OrderStatus.SENT) {
			throw new InvalidStateException("Produto não pode mudar para PRONTO PARA LEVANTAMENTO");
		}
		status = OrderStatus.READY_FOR_PICKUP;
	}
	
	public void setDelivered() {
		
		if (status != OrderStatus.READY_FOR_PICKUP) {
			throw new InvalidStateException("Produto não pode mudar para ENTREGUE");
		}
		status = OrderStatus.DELIVERID;
		deliveredAt = LocalDateTime.now();
	}
	
}
