package com.manus.bank.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

import com.manus.bank.domain.entity.Account;
import com.manus.bank.infrastructure.enums.AccountStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO para criação de nova conta bancária")
public class CreateAccountDto {
    @NotBlank(message = "CPF é obrigatório")
    @Schema(description = "CPF do titular", example = "12345678901")
    private String cpf;

    @NotBlank(message = "Nome do titular é obrigatório")
    @Schema(description = "Nome completo do titular", example = "João Silva")
    private String holderName;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email inválido")
    @Schema(description = "Email do titular", example = "joao@example.com")
    private String email;

    @NotBlank(message = "Telefone é obrigatório")
    @Schema(description = "Telefone do titular", example = "11987654321")
    private String phone;

    @NotBlank(message = "Endereço é obrigatório")
    @Schema(description = "Endereço completo", example = "Rua A, 123")
    private String address;

    @NotNull(message = "Cidade é obrigatória")
    @Schema(description = "Cidade", example = "São Paulo")
    private String city;

    @NotNull(message = "Estado é obrigatório")
    @Schema(description = "Estado (UF)", example = "SP")
    private String state;

    @NotNull(message = "CEP é obrigatório")
    @Pattern(regexp = "\\d{5}-\\d{3}", message = "CEP deve estar no formato XXXXX-XXX")
    @Schema(description = "CEP", example = "01310-100")
    private String zipCode;

    @NotNull(message = "Saldo inicial é obrigatório")
    @DecimalMin(value = "0.0", inclusive = false, message = "Saldo deve ser maior que zero")
    @Schema(description = "Saldo inicial da conta", example = "1000.00")
    private BigDecimal balance;

    @NotNull(message = "Status is required")
    @Schema(description = "Status da Conta", example = "ACTIVE")
    private AccountStatus status;
}
