package com.manus.bank.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "cep_lookups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CepLookup {
    @Id
    private String id;
    private String cep;
    private String address;
    private String city;
    private String state;
    private String neighborhood;
    private LocalDateTime queriedAt;
    private Long responseTimeMs;
    private String status;
}
