package com.taxapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Product {
    @JsonProperty("Category")
    private String category;
    @JsonProperty("Name")
    private String name;
    @JsonProperty("Part Number")
    private String partNumber;
    @JsonProperty("Price")
    private double price;

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
