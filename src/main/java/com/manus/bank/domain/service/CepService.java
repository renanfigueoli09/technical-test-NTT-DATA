package com.manus.bank.domain.service;

import com.manus.bank.application.dto.CepResponseDto;

public interface CepService {
    CepResponseDto searchCep(String cep);
}
