package com.manus.bank.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "DTO para transações bancárias")
public class TransactionDto {
    @NotBlank(message = "ID da conta de origem é obrigatório")
    @Schema(description = "ID da conta de origem", example = "507f1f77bcf86cd799439011")
    private String sourceAccountId;

    @Schema(description = "ID da conta de destino (obrigatório para TRANSFER)", example = "507f1f77bcf86cd799439012")
    private String targetAccountId;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    @Schema(description = "Valor da transação", example = "100.00")
    private BigDecimal amount;

    @NotBlank(message = "Tipo de transação é obrigatório")
    @Schema(description = "Tipo de transação (DEPOSIT, WITHDRAWAL, TRANSFER)", example = "TRANSFER")
    private String type;

    @Schema(description = "Descrição da transação", example = "Transferência para João")
    private String description;
}
