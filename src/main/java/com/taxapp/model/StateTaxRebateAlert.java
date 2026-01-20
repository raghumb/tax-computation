package com.taxapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class StateTaxRebateAlert {
    @JsonProperty("ProductDetails")
    private List<Product> productDetails;
    @JsonProperty("Quantity")
    private int quantity;
    @JsonProperty("Customer")
    private Customer customer;
    @JsonProperty("PaymentDetail")
    private PaymentDetail paymentDetail;
    @JsonProperty("FinalTax")
    private double finalTax;

    public static class PaymentDetail {
        @JsonProperty("Medium")
        private String medium;
        @JsonProperty("Value")
        private double value;

        public String getMedium() { return medium; }
        public void setMedium(String medium) { this.medium = medium; }
        public double getValue() { return value; }
        public void setValue(double value) { this.value = value; }
    }

    public List<Product> getProductDetails() { return productDetails; }
    public void setProductDetails(List<Product> productDetails) { this.productDetails = productDetails; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public PaymentDetail getPaymentDetail() { return paymentDetail; }
    public void setPaymentDetail(PaymentDetail paymentDetail) { this.paymentDetail = paymentDetail; }
    public double getFinalTax() { return finalTax; }
    public void setFinalTax(double finalTax) { this.finalTax = finalTax; }
}
