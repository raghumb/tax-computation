package com.taxapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxapp.model.Customer;
import com.taxapp.model.Payment;
import com.taxapp.model.Product;
import com.taxapp.model.TaxRequest;
import com.taxapp.model.TaxResponse;
import com.taxapp.service.TaxService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaxControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaxService taxService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void calculateTax() throws Exception {
        TaxRequest req = new TaxRequest();
        Product p = new Product();
        p.setPrice(100);
        req.setProduct(p);
        req.setQuantity(1);
        req.setCustomer(new Customer());
        req.setPayment(new Payment());

        TaxResponse expectedResponse = new TaxResponse(10.0, req, "TEST_CATEGORY");

        when(taxService.calculateTax(any(TaxRequest.class))).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/tax/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalTax").value(10.0))
                .andExpect(jsonPath("$.appliedCategory").value("TEST_CATEGORY"));
    }
}
