package com.taxapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GeneralAlert {
    @JsonProperty("original_request")
    private TaxRequest originalRequest;

    @JsonProperty("final_tax")
    private double finalTax;

    public GeneralAlert(TaxRequest originalRequest, double finalTax) {
        this.originalRequest = originalRequest;
        this.finalTax = finalTax;
    }

    public TaxRequest getOriginalRequest() { return originalRequest; }
    public void setOriginalRequest(TaxRequest originalRequest) { this.originalRequest = originalRequest; }
    public double getFinalTax() { return finalTax; }
    public void setFinalTax(double finalTax) { this.finalTax = finalTax; }
}
