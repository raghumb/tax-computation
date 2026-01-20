package com.taxapp.model;

public class TaxResponse {
    private double finalTax;
    private TaxRequest originalRequest;
    private String appliedCategory;

    public TaxResponse(double finalTax, TaxRequest originalRequest, String appliedCategory) {
        this.finalTax = finalTax;
        this.originalRequest = originalRequest;
        this.appliedCategory = appliedCategory;
    }

    public double getFinalTax() { return finalTax; }
    public void setFinalTax(double finalTax) { this.finalTax = finalTax; }
    public TaxRequest getOriginalRequest() { return originalRequest; }
    public void setOriginalRequest(TaxRequest originalRequest) { this.originalRequest = originalRequest; }
    public String getAppliedCategory() { return appliedCategory; }
    public void setAppliedCategory(String appliedCategory) { this.appliedCategory = appliedCategory; }
}
