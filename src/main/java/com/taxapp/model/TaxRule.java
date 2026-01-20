package com.taxapp.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tax_rules")
public class TaxRule {

    @Id
    private String category;

    private double percentageTax;
    private double flatTaxAmount;
    private double taxRebatePercentage;
    private double flatTaxRebate;

    public TaxRule() {
    }

    public TaxRule(String category, double percentageTax, double flatTaxAmount, double taxRebatePercentage, double flatTaxRebate) {
        this.category = category;
        this.percentageTax = percentageTax;
        this.flatTaxAmount = flatTaxAmount;
        this.taxRebatePercentage = taxRebatePercentage;
        this.flatTaxRebate = flatTaxRebate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPercentageTax() {
        return percentageTax;
    }

    public void setPercentageTax(double percentageTax) {
        this.percentageTax = percentageTax;
    }

    public double getFlatTaxAmount() {
        return flatTaxAmount;
    }

    public void setFlatTaxAmount(double flatTaxAmount) {
        this.flatTaxAmount = flatTaxAmount;
    }

    public double getTaxRebatePercentage() {
        return taxRebatePercentage;
    }

    public void setTaxRebatePercentage(double taxRebatePercentage) {
        this.taxRebatePercentage = taxRebatePercentage;
    }

    public double getFlatTaxRebate() {
        return flatTaxRebate;
    }

    public void setFlatTaxRebate(double flatTaxRebate) {
        this.flatTaxRebate = flatTaxRebate;
    }
}
