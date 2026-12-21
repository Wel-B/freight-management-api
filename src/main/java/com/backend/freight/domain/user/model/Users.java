package com.backend.freight.domain.user.model;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.backend.freight.domain.order.exception.BusinessException;
import com.backend.freight.domain.order.exception.InvalidStateException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class Users {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(length = 20)
	private String phone;

	@Column(nullable = false, unique = true, length = 254)
	private String email;

	@Column(nullable = false, length = 100)
	private String password;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Role role;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserStatus status;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "status_changed_at", nullable = false)
	private Instant statusChangedAt;

	protected Users() {
	}

	public Users(String name, String phone, String email, String passwordHash, Role role) {

		if (email == null || email.isBlank()) {
			throw new BusinessException("Email inválido");
		}
		if (role == null) {
			throw new BusinessException("Perfil inválido");
		}
		// só o administrador pode ficar sem telefone
		if (role == Role.USER && (phone == null || phone.isBlank())) {
			throw new BusinessException("Número inválido");
		}

		setName(name);
		this.phone = phone;
		this.email = email;
		setPassword(passwordHash);
		this.role = role;
		this.status = UserStatus.ACTIVE;
		this.statusChangedAt = Instant.now();
	}

	public Long getId() { return id; }

	public String getName() { return name; }

	public String getPhone() { return phone; }

	public String getEmail() { return email; }

	public String getPassword() { return password; }

	public Role getRole() { return role; }

	public UserStatus getStatus() { return status; }

	public Instant getCreatedAt() { return createdAt; }

	public Instant getStatusChangedAt() { return statusChangedAt; }

	public void setName(String name) {
		if (name == null || name.isBlank()) {
			throw new BusinessException("Nome inválido");
		}
		this.name = name.trim();
	}

	public void setPassword(String passwordHash) {
		if (passwordHash == null || passwordHash.isBlank()) {
			throw new BusinessException("Password inválida");
		}
		this.password = passwordHash;
	}

	public void deactivateUser() {
		if (status != UserStatus.ACTIVE) {
			throw new InvalidStateException("Não pode desactivar uma conta inactiva");
		}
		status = UserStatus.INACTIVE;
		statusChangedAt = Instant.now();
	}

	public void activateUser() {
		if (status != UserStatus.INACTIVE) {
			throw new InvalidStateException("Não pode activar uma conta activa");
		}
		status = UserStatus.ACTIVE;
		statusChangedAt = Instant.now();
	}

	public void deleteUser() {
		if (status != UserStatus.INACTIVE) {
			throw new InvalidStateException("Não pode eliminar a conta");
		}
		status = UserStatus.DELETED;
		statusChangedAt = Instant.now();
	}

}
