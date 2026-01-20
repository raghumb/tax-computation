package com.taxapp.controller;

import com.taxapp.model.TaxRequest;
import com.taxapp.model.TaxResponse;
import com.taxapp.service.TaxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaxController {

    @Autowired
    private TaxService taxService;

    @PostMapping("/api/tax/calculate")
    public ResponseEntity<TaxResponse> calculateTax(@RequestBody TaxRequest request) {
        TaxResponse response = taxService.calculateTax(request);
        return ResponseEntity.ok(response);
    }
}
