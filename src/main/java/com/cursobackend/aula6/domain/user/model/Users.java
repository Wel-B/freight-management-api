package com.cursobackend.aula6.domain.user.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.cursobackend.aula6.domain.order.exception.InvalidStateException;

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
	
	@Column(nullable = false)
	private String name;
	
	@Column(nullable = false)
	private String phone;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true)
	private String email;
	
	@Column(nullable = false)
	private String password;
	
	@Enumerated(EnumType.STRING)
	private Role role;
	
	@Enumerated(EnumType.STRING)
	private UserStatus status;
	
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	protected Users() {
	}
	
	public Users(String name, String phone, String email, String password,  Role role) {
		
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("Email inválido");
		}
		
		setName(name);
		setPhone(phone);
		this.email = email;
		setPassword(password);
		this.role = role;
		this.status = UserStatus.ACTIVE;
	}
	
	public String getName() {return name;}
	
	public String getPhone() {return phone;}
	
	public Long getId() {return id;}
	
	public String getEmail() {return email;}
	
	public String getPassword() {return password;}
	
	public Role getRole() {return role;}
	
	public UserStatus getStatus() {return status;}
	
	public LocalDateTime getCreationDate() {return createdAt;}
	
	public LocalDateTime getUpdatedAt() {return updatedAt;}
	
	public void setName(String name) {
		
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Nome inválido");
		}
		
		this.name = name;
	}
	
	public void setPhone(String phone) {
		
		if (phone == null || phone.isBlank()) {
			throw new IllegalArgumentException("Número inválido");
		}
		
		this.phone = phone;
	}
	
	public void setPassword(String password) {
		
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("Password inválido");
		}
		
		this.password = password;
	}
	
	public void deactivateUser() {
		
		if (status != UserStatus.ACTIVE) {
			throw new InvalidStateException("Não pode desactivar uma conta inactiva");
		}
		
		status = UserStatus.INACTIVE;
		updatedAt = LocalDateTime.now();
	}
	
	public void activateUser() {
		
		if (status != UserStatus.INACTIVE) {
			throw new InvalidStateException("Não pode activar uma conta activa");
		}
		
		status = UserStatus.ACTIVE;
		updatedAt = null;
	}
	
	public void deleteUser() {
		
		if (status != UserStatus.INACTIVE) {
			throw new InvalidStateException("Não pode eliminar a conta");
		}
		
		status = UserStatus.DELETED;
		updatedAt = LocalDateTime.now();
	}
	
}
