package com.josetin.bankingproject.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.josetin.bankingproject.controller.AccountController;
import com.josetin.bankingproject.dto.request.CreateAccountRequest;
import com.josetin.bankingproject.dto.response.AccountResponse;
import com.josetin.bankingproject.service.AccountService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createAccount_shouldReturn201() throws Exception{

        CreateAccountRequest request = new CreateAccountRequest("Josetin", BigDecimal.valueOf(1000));

        AccountResponse response = new AccountResponse("ACC-123", "Josetin", BigDecimal.valueOf(1000));

        Mockito.when(accountService.createAccount(Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC-123"))
                .andExpect(jsonPath("$.accountHolderName").value("Josetin"))
                .andExpect(jsonPath("$.balance").value(1000));
    }

    @Test
    void createAccount_shouldReturn400_whenValidationFails() throws Exception{

        CreateAccountRequest request = new CreateAccountRequest("",BigDecimal.valueOf(-100));

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

}
