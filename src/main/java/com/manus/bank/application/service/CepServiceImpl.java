package com.manus.bank.application.service;

import com.manus.bank.application.dto.CepResponseDto;
import com.manus.bank.domain.entity.CepLookup;
import com.manus.bank.domain.service.CepService;
import com.manus.bank.infrastructure.client.ViaCepClient;
import com.manus.bank.infrastructure.repository.CepLookupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class CepServiceImpl implements CepService {
    private final ViaCepClient viaCepClient;
    private final CepLookupRepository cepLookupRepository;

    @Override
    public CepResponseDto searchCep(String cep) {
        log.info("Iniciando busca de CEP: {}", cep);
        long startTime = System.currentTimeMillis();

        try {
            CepResponseDto response = viaCepClient.searchCep(formatCep(cep));
            long responseTime = System.currentTimeMillis() - startTime;

            if (response.getError() != null && response.getError()) {
                log.warn("CEP não encontrado: {}", cep);
                saveCepLookup(cep, response, responseTime, "NOT_FOUND");
                return response;
            }

            log.info("CEP encontrado: {} - Endereço: {}, Cidade: {}, Estado: {}", 
                    cep, response.getAddress(), response.getCity(), response.getState());
            
            saveCepLookup(cep, response, responseTime, "SUCCESS");
            return response;

        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("Erro ao buscar CEP: {}", cep, e);
            saveCepLookupError(cep, responseTime);
            throw new RuntimeException("Erro ao buscar CEP: " + cep, e);
        }
    }

    private void saveCepLookup(String cep, CepResponseDto response, long responseTime, String status) {
        CepLookup lookup = CepLookup.builder()
                .cep(cep)
                .address(response.getAddress())
                .city(response.getCity())
                .state(response.getState())
                .neighborhood(response.getNeighborhood())
                .queriedAt(LocalDateTime.now())
                .responseTimeMs(responseTime)
                .status(status)
                .build();
        
        cepLookupRepository.save(lookup);
    }

    private void saveCepLookupError(String cep, long responseTime) {
        CepLookup lookup = CepLookup.builder()
                .cep(cep)
                .queriedAt(LocalDateTime.now())
                .responseTimeMs(responseTime)
                .status("ERROR")
                .build();
        
        cepLookupRepository.save(lookup);
    }

    private String formatCep(String cep) {
        return cep.replaceAll("-", "");
    }
}
