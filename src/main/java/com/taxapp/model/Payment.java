package com.taxapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Payment {
    @JsonProperty("Type")
    private String type;
    @JsonProperty("Card Details")
    private String cardDetails;
    @JsonProperty("Amount")
    private double amount;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCardDetails() { return cardDetails; }
    public void setCardDetails(String cardDetails) { this.cardDetails = cardDetails; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
