package com.cursobackend.aula6.application.order.dto;

import java.time.LocalDateTime;

public record OrderResponseDTO(Long id, String status, LocalDateTime creationDate) {

}
