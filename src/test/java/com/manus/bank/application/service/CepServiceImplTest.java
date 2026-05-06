package com.manus.bank.application.service;

import com.manus.bank.application.dto.CepResponseDto;
import com.manus.bank.domain.entity.CepLookup;
import com.manus.bank.infrastructure.client.ViaCepClient;
import com.manus.bank.infrastructure.repository.CepLookupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CepServiceImpl Tests")
class CepServiceImplTest {

    @Mock
    private ViaCepClient viaCepClient;

    @Mock
    private CepLookupRepository cepLookupRepository;

    @InjectMocks
    private CepServiceImpl cepService;

    private CepResponseDto cepResponse;

    @BeforeEach
    void setUp() {
        cepResponse = CepResponseDto.builder()
                .cep("01310-100")
                .address("Avenida Paulista")
                .neighborhood("Bela Vista")
                .city("São Paulo")
                .state("SP")
                .error(false)
                .build();
    }

    @Test
    @DisplayName("Should search CEP successfully")
    void testSearchCepSuccess() {
        when(viaCepClient.searchCep("01310100")).thenReturn(cepResponse);
        when(cepLookupRepository.save(any(CepLookup.class))).thenReturn(new CepLookup());

        CepResponseDto result = cepService.searchCep("01310-100");

        assertNotNull(result);
        assertEquals("01310-100", result.getCep());
        assertEquals("Avenida Paulista", result.getAddress());
        assertEquals("São Paulo", result.getCity());
        assertEquals("SP", result.getState());
        assertFalse(result.getError());

        verify(viaCepClient, times(1)).searchCep("01310100");
        verify(cepLookupRepository, times(1)).save(any(CepLookup.class));
    }

    @Test
    @DisplayName("Should handle CEP not found")
    void testSearchCepNotFound() {
        CepResponseDto notFoundResponse = CepResponseDto.builder()
                .error(true)
                .build();

        when(viaCepClient.searchCep("99999999")).thenReturn(notFoundResponse);
        when(cepLookupRepository.save(any(CepLookup.class))).thenReturn(new CepLookup());

        CepResponseDto result = cepService.searchCep("99999-999");

        assertNotNull(result);
        assertTrue(result.getError());

        verify(viaCepClient, times(1)).searchCep("99999999");
        verify(cepLookupRepository, times(1)).save(any(CepLookup.class));
    }

    @Test
    @DisplayName("Should handle CEP search error")
    void testSearchCepError() {
        when(viaCepClient.searchCep(anyString())).thenThrow(new RuntimeException("Connection error"));
        when(cepLookupRepository.save(any(CepLookup.class))).thenReturn(new CepLookup());

        assertThrows(RuntimeException.class, () -> cepService.searchCep("01310-100"));

        verify(viaCepClient, times(1)).searchCep("01310100");
        verify(cepLookupRepository, times(1)).save(any(CepLookup.class));
    }

    @Test
    @DisplayName("Should format CEP correctly")
    void testCepFormatting() {
        when(viaCepClient.searchCep("01310100")).thenReturn(cepResponse);
        when(cepLookupRepository.save(any(CepLookup.class))).thenReturn(new CepLookup());

        cepService.searchCep("01310-100");

        verify(viaCepClient, times(1)).searchCep("01310100");
    }

    @Test
    @DisplayName("Should save CEP lookup with correct data")
    void testSaveCepLookup() {
        when(viaCepClient.searchCep("01310100")).thenReturn(cepResponse);
        when(cepLookupRepository.save(any(CepLookup.class))).thenAnswer(invocation -> {
            CepLookup lookup = invocation.getArgument(0);
            assertNotNull(lookup.getCep());
            assertNotNull(lookup.getAddress());
            assertNotNull(lookup.getCity());
            assertNotNull(lookup.getState());
            assertNotNull(lookup.getQueriedAt());
            assertNotNull(lookup.getResponseTimeMs());
            assertEquals("SUCCESS", lookup.getStatus());
            return lookup;
        });

        cepService.searchCep("01310-100");

        verify(cepLookupRepository, times(1)).save(any(CepLookup.class));
    }
}
