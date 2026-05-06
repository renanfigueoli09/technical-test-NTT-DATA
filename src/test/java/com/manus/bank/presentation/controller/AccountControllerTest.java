package com.manus.bank.presentation.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manus.bank.application.dto.AccountResponseDto;
import com.manus.bank.application.dto.CreateAccountDto;
import com.manus.bank.domain.service.AccountService;
import com.manus.bank.infrastructure.enums.AccountStatus;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private AccountService accountService;

        @Test
        void shouldCreateAccountAndReturn201() throws Exception {
                CreateAccountDto request = buildCreateDto();
                AccountResponseDto response = buildResponseDto("acc-1");

                when(accountService.createAccount(any(CreateAccountDto.class))).thenReturn(response);

                mockMvc.perform(post("/api/v1/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value("acc-1"))
                                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                                .andExpect(jsonPath("$.cpf").value(request.getCpf()))
                                .andExpect(jsonPath("$.holderName").value(request.getHolderName()))
                                .andExpect(jsonPath("$.email").value(request.getEmail()))
                                .andExpect(jsonPath("$.phone").value(request.getPhone()))
                                .andExpect(jsonPath("$.address").value(request.getAddress()))
                                .andExpect(jsonPath("$.city").value(request.getCity()))
                                .andExpect(jsonPath("$.state").value(request.getState()))
                                .andExpect(jsonPath("$.zipCode").value(request.getZipCode()))
                                .andExpect(jsonPath("$.balance").value(1500.50))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));

                verify(accountService).createAccount(any(CreateAccountDto.class));
        }

        @Test
        void shouldReturnBadRequestWhenCreatePayloadIsInvalid() throws Exception {
                CreateAccountDto request = buildCreateDto();
                request.setCpf("");

                mockMvc.perform(post("/api/v1/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void shouldGetAccountByIdAndReturn200() throws Exception {
                AccountResponseDto response = buildResponseDto("acc-1");

                when(accountService.getAccountById("acc-1")).thenReturn(Optional.of(response));

                mockMvc.perform(get("/api/v1/accounts/acc-1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("acc-1"))
                                .andExpect(jsonPath("$.cpf").value(response.getCpf()))
                                .andExpect(jsonPath("$.holderName").value(response.getHolderName()))
                                .andExpect(jsonPath("$.email").value(response.getEmail()))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));

                verify(accountService).getAccountById("acc-1");
        }

        @Test
        void shouldReturn404WhenAccountByIdNotFound() throws Exception {
                when(accountService.getAccountById("missing-id")).thenReturn(Optional.empty());

                mockMvc.perform(get("/api/v1/accounts/missing-id"))
                                .andExpect(status().isNotFound());

                verify(accountService).getAccountById("missing-id");
        }

        @Test
        void shouldGetAccountByCpfAndReturn200() throws Exception {
                AccountResponseDto response = buildResponseDto("acc-1");

                when(accountService.getAccountByCpf("12345678901")).thenReturn(Optional.of(response));

                mockMvc.perform(get("/api/v1/accounts/cpf/12345678901"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("acc-1"))
                                .andExpect(jsonPath("$.cpf").value("12345678901"))
                                .andExpect(jsonPath("$.holderName").value(response.getHolderName()))
                                .andExpect(jsonPath("$.email").value(response.getEmail()))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));

                verify(accountService).getAccountByCpf("12345678901");
        }

        @Test
        void shouldReturn404WhenAccountByCpfNotFound() throws Exception {
                when(accountService.getAccountByCpf("00000000000")).thenReturn(Optional.empty());

                mockMvc.perform(get("/api/v1/accounts/cpf/00000000000"))
                                .andExpect(status().isNotFound());

                verify(accountService).getAccountByCpf("00000000000");
        }

        @Test
        void shouldReturnAllAccountsAndReturn200() throws Exception {
                AccountResponseDto response1 = buildResponseDto("acc-1");
                AccountResponseDto response2 = buildResponseDto("acc-2");
                response2.setCpf("22222222222");
                response2.setEmail("second@example.com");

                when(accountService.getAllAccounts()).thenReturn(List.of(response1, response2));

                mockMvc.perform(get("/api/v1/accounts"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(2)))
                                .andExpect(jsonPath("$[0].id").value("acc-1"))
                                .andExpect(jsonPath("$[1].id").value("acc-2"))
                                .andExpect(jsonPath("$[0].cpf").value("12345678901"))
                                .andExpect(jsonPath("$[1].cpf").value("22222222222"));

                verify(accountService).getAllAccounts();
        }

        @Test
        void shouldUpdateAccountAndReturn200() throws Exception {
                CreateAccountDto request = buildCreateDto();
                request.setHolderName("Updated Holder");
                request.setEmail("updated@example.com");
                request.setPhone("11988887777");
                request.setAddress("New Street 999");
                request.setCity("Rio de Janeiro");
                request.setState("RJ");
                request.setZipCode("20000-000");
                request.setStatus(AccountStatus.INACTIVE);

                AccountResponseDto response = buildResponseDto("acc-1");
                response.setHolderName("Updated Holder");
                response.setEmail("updated@example.com");
                response.setPhone("11988887777");
                response.setAddress("New Street 999");
                response.setCity("Rio de Janeiro");
                response.setState("RJ");
                response.setZipCode("20000-000");
                response.setStatus("INACTIVE");

                when(accountService.updateAccount(eq("acc-1"), any(CreateAccountDto.class))).thenReturn(response);

                mockMvc.perform(put("/api/v1/accounts/acc-1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value("acc-1"))
                                .andExpect(jsonPath("$.holderName").value("Updated Holder"))
                                .andExpect(jsonPath("$.email").value("updated@example.com"))
                                .andExpect(jsonPath("$.phone").value("11988887777"))
                                .andExpect(jsonPath("$.address").value("New Street 999"))
                                .andExpect(jsonPath("$.city").value("Rio de Janeiro"))
                                .andExpect(jsonPath("$.state").value("RJ"))
                                .andExpect(jsonPath("$.zipCode").value("20000-000"))
                                .andExpect(jsonPath("$.status").value("INACTIVE"));

                verify(accountService).updateAccount(eq("acc-1"), any(CreateAccountDto.class));
        }

        @Test
        void shouldDeleteAccountAndReturn204() throws Exception {
                mockMvc.perform(delete("/api/v1/accounts/acc-1"))
                                .andExpect(status().isNoContent())
                                .andExpect(content().string(""));

                verify(accountService).deleteAccount("acc-1");
        }

        private CreateAccountDto buildCreateDto() {
                return CreateAccountDto.builder()
                                .cpf("12345678901")
                                .holderName("John Doe")
                                .email("john.doe@example.com")
                                .phone("11999999999")
                                .address("Street 123")
                                .city("São Paulo")
                                .state("SP")
                                .zipCode("01010-100")
                                .balance(new BigDecimal("1500.50"))
                                .status(AccountStatus.ACTIVE)
                                .build();
        }

        private AccountResponseDto buildResponseDto(String id) {
                return AccountResponseDto.builder()
                                .id(id)
                                .accountNumber("1234567890")
                                .cpf("12345678901")
                                .holderName("John Doe")
                                .email("john.doe@example.com")
                                .phone("11999999999")
                                .address("Street 123")
                                .city("São Paulo")
                                .state("SP")
                                .zipCode("01010-100")
                                .balance(new BigDecimal("1500.50"))
                                .status("ACTIVE")
                                .build();
        }
}