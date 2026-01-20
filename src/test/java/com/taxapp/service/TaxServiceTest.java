package com.taxapp.service;

import com.taxapp.model.Customer;
import com.taxapp.model.Payment;
import com.taxapp.model.Product;
import com.taxapp.model.TaxRequest;
import com.taxapp.model.TaxResponse;
import com.taxapp.model.TaxRule;
import com.taxapp.repository.TaxRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import static org.mockito.Mockito.*;

class TaxServiceTest {

    @Mock
    private TaxRuleRepository taxRuleRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TaxService taxService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private TaxRequest createRequest(String country, String state, String category, String paymentType, String customerType, double price, int quantity) {
        TaxRequest req = new TaxRequest();
        req.setCountry(country);
        req.setState(state);

        Product p = new Product();
        p.setCategory(category);
        p.setPrice(price);
        req.setProduct(p);

        req.setQuantity(quantity);

        Customer c = new Customer();
        c.setType(customerType);
        c.setId("123");
        req.setCustomer(c);

        Payment pay = new Payment();
        pay.setType(paymentType);
        req.setPayment(pay);

        return req;
    }

    @Test
    void testExportCategory() {
        TaxRequest req = createRequest("UK", "", "ANY", "CASH", "INDIVIDUAL", 100, 1);
        TaxRule rule = new TaxRule("EXPORT", 0, 50, 0, 0);

        when(taxRuleRepository.findById("EXPORT")).thenReturn(Optional.of(rule));

        TaxResponse res = taxService.calculateTax(req);

        assertEquals(50.0, res.getFinalTax());
        assertEquals("EXPORT", res.getAppliedCategory());
    }

    @Test
    void testStateTaxRebate() {
        TaxRequest req = createRequest("US", "TX", "ANY", "CASH", "INDIVIDUAL", 100, 1);
        // Tax = (100 * 1 * 0.10) - 5 = 10 - 5 = 5
        TaxRule rule = new TaxRule("STATE_TAX_REBATE", 10, 0, 0, 5);

        when(taxRuleRepository.findById("STATE_TAX_REBATE")).thenReturn(Optional.of(rule));

        TaxResponse res = taxService.calculateTax(req);

        assertEquals(5.0, res.getFinalTax());
    }

    @Test
    void testElectronics() {
        TaxRequest req = createRequest("US", "NY", "ELECTRONICS", "CASH", "INDIVIDUAL", 100, 1);
        // Tax = (100 * 0.15) - 10 = 15 - 10 = 5
        TaxRule rule = new TaxRule("ELECTRONICS", 15, 0, 0, 10);

        when(taxRuleRepository.findById("ELECTRONICS")).thenReturn(Optional.of(rule));

        TaxResponse res = taxService.calculateTax(req);

        assertEquals(5.0, res.getFinalTax());
    }

    @Test
    void testMerchantVolumeBelowThreshold() {
        TaxRequest req = createRequest("US", "NY", "OTHER", "CASH", "MERCHANT", 100, 50);
        // Quantity 50 < 100. Tax = 100 * 50 * 0.08 = 400.
        TaxRule rule = new TaxRule("MERCHANT", 8, 0, 2, 0);

        when(taxRuleRepository.findById("MERCHANT")).thenReturn(Optional.of(rule));

        // Mock verification - return true
        Map<String, Boolean> body = Map.of("is_valid", true);
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(body, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(Map.class))).thenReturn(responseEntity);

        TaxResponse res = taxService.calculateTax(req);

        assertEquals(400.0, res.getFinalTax());
    }

    @Test
    void testMerchantVolumeAboveThreshold() {
        TaxRequest req = createRequest("US", "NY", "OTHER", "CASH", "MERCHANT", 100, 101);
        // Quantity 101 > 100.
        // Base Tax = 100 * 101 * 0.08 = 808
        // Rebate = 100 * 101 * 0.02 = 202
        // Final = 808 - 202 = 606
        TaxRule rule = new TaxRule("MERCHANT", 8, 0, 2, 0);

        when(taxRuleRepository.findById("MERCHANT")).thenReturn(Optional.of(rule));

        // Mock verification - return true
        Map<String, Boolean> body = Map.of("is_valid", true);
        ResponseEntity<Map> responseEntity = new ResponseEntity<>(body, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(Map.class))).thenReturn(responseEntity);

        TaxResponse res = taxService.calculateTax(req);

        assertEquals(606.0, res.getFinalTax(), 0.01);
    }
}
