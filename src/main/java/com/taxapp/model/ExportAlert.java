package com.taxapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ExportAlert {
    @JsonProperty("country")
    private String country;
    @JsonProperty("state")
    private String state;
    @JsonProperty("product_information")
    private ProductInfo productInformation;
    @JsonProperty("quantity")
    private int quantity;
    @JsonProperty("customers")
    private List<CustomerInfoWrapper> customers;
    @JsonProperty("payment_information")
    private PaymentInfo paymentInformation;
    @JsonProperty("final_tax")
    private double finalTax;

    // Inner static classes
    public static class ProductInfo {
        @JsonProperty("category")
        private String category;
        @JsonProperty("name")
        private String name;
        @JsonProperty("part_number")
        private String partNumber;
        @JsonProperty("price")
        private double price;

        // Getters Setters
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPartNumber() { return partNumber; }
        public void setPartNumber(String partNumber) { this.partNumber = partNumber; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }

    public static class CustomerInfoWrapper {
        @JsonProperty("customer_information")
        private CustomerInfo customerInformation;

        public CustomerInfo getCustomerInformation() { return customerInformation; }
        public void setCustomerInformation(CustomerInfo customerInformation) { this.customerInformation = customerInformation; }
    }

    public static class CustomerInfo {
        @JsonProperty("customer_name")
        private String customerName;
        @JsonProperty("customer_address")
        private String customerAddress;
        @JsonProperty("customer_type")
        private String customerType;

        // Getters Setters
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerAddress() { return customerAddress; }
        public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }
        public String getCustomerType() { return customerType; }
        public void setCustomerType(String customerType) { this.customerType = customerType; }
    }

    public static class PaymentInfo {
        @JsonProperty("payment_mode")
        private String paymentMode;
        @JsonProperty("transaction_value")
        private double transactionValue;

        // Getters Setters
        public String getPaymentMode() { return paymentMode; }
        public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
        public double getTransactionValue() { return transactionValue; }
        public void setTransactionValue(double transactionValue) { this.transactionValue = transactionValue; }
    }

    // Getters Setters for ExportAlert
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public ProductInfo getProductInformation() { return productInformation; }
    public void setProductInformation(ProductInfo productInformation) { this.productInformation = productInformation; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public List<CustomerInfoWrapper> getCustomers() { return customers; }
    public void setCustomers(List<CustomerInfoWrapper> customers) { this.customers = customers; }
    public PaymentInfo getPaymentInformation() { return paymentInformation; }
    public void setPaymentInformation(PaymentInfo paymentInformation) { this.paymentInformation = paymentInformation; }
    public double getFinalTax() { return finalTax; }
    public void setFinalTax(double finalTax) { this.finalTax = finalTax; }

}
