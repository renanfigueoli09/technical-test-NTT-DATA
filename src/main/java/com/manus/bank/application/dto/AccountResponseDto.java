package com.manus.bank.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO de resposta para conta bancária")
public class AccountResponseDto {
    @Schema(description = "ID da conta", example = "507f1f77bcf86cd799439011")
    private String id;

    @Schema(description = "Número da conta", example = "123456789")
    private String accountNumber;

    @Schema(description = "CPF do titular", example = "12345678901")
    private String cpf;

    @Schema(description = "Nome do titular", example = "João Silva")
    private String holderName;

    @Schema(description = "Email do titular", example = "joao@example.com")
    private String email;

    @Schema(description = "Telefone do titular", example = "11987654321")
    private String phone;

    @Schema(description = "Endereço completo", example = "Rua A, 123")
    private String address;

    @Schema(description = "Cidade", example = "São Paulo")
    private String city;

    @Schema(description = "Estado (UF)", example = "SP")
    private String state;

    @Schema(description = "CEP", example = "01310-100")
    private String zipCode;

    @Schema(description = "Saldo da conta", example = "1000.00")
    private BigDecimal balance;

    @Schema(description = "Status da conta", example = "ACTIVE")
    private String status;

    @Schema(description = "Data de criação", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Data de atualização", example = "2024-01-15T10:30:00")
    private LocalDateTime updatedAt;
}
