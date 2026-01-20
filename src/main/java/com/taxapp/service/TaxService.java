package com.taxapp.service;

import com.taxapp.model.*;
import com.taxapp.repository.TaxRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.util.Collections;
import java.util.Map;

@Service
public class TaxService {

    @Autowired
    private TaxRuleRepository taxRuleRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${app.hosts.state-specific-host:http://localhost:8081}")
    private String stateSpecificHost;

    @Value("${app.hosts.base-host:http://localhost:8080}")
    private String baseHost;

    public TaxResponse calculateTax(TaxRequest request) {
        String category = determineCategory(request);
        TaxRule rule = taxRuleRepository.findById(category).orElseThrow(() -> new RuntimeException("Tax Category not found: " + category));

        double tax = 0;
        double price = request.getProduct().getPrice();
        int quantity = request.getQuantity();
        double totalAmount = price * quantity;

        // Logic Implementation
        if ("EXPORT".equals(category)) {
            tax = rule.getFlatTaxAmount();
            sendExportAlert(request, tax);
        } else if ("STATE_TAX_REBATE".equals(category)) {
            tax = (totalAmount * (rule.getPercentageTax() / 100.0)) - rule.getFlatTaxRebate();
            sendStateTaxRebateAlert(request, tax);
        } else if ("ELECTRONICS".equals(category)) {
             tax = (totalAmount * (rule.getPercentageTax() / 100.0)) - rule.getFlatTaxRebate();
             sendGeneralAlert(request, tax, "/tax/general/alerts?category=ELECTRONICS");
        } else if ("CARD".equals(category)) { // Assumed category for CARD payment
             tax = (totalAmount * (rule.getPercentageTax() / 100.0)) - rule.getFlatTaxRebate();
             // No specific alert mentioned for CARD other than notification
        } else if ("MERCHANT".equals(category)) {
            // Verify Merchant
            boolean isValidMerchant = verifyMerchant(request.getCustomer().getId());

            // Volume Check
            if (isValidMerchant && quantity > 100) { // Using the 100 rule from the API section
                 double baseTax = totalAmount * (rule.getPercentageTax() / 100.0);
                 double rebate = totalAmount * (rule.getTaxRebatePercentage() / 100.0);
                 tax = baseTax - rebate;
            } else {
                 tax = totalAmount * (rule.getPercentageTax() / 100.0);
            }
        } else {
            // Default Fallback
            tax = (totalAmount * (rule.getPercentageTax() / 100.0));
        }

        // Ensure tax isn't negative
        if (tax < 0) tax = 0;

        // Send Final Notification
        sendNotification(request, tax);

        return new TaxResponse(tax, request, category);
    }

    private String determineCategory(TaxRequest request) {
        if (!"US".equalsIgnoreCase(request.getCountry())) {
            return "EXPORT";
        }
        if ("US".equalsIgnoreCase(request.getCountry()) &&
           ("TX".equalsIgnoreCase(request.getState()) || "IN".equalsIgnoreCase(request.getState()))) {
            return "STATE_TAX_REBATE";
        }
        if ("US".equalsIgnoreCase(request.getCountry()) &&
            "ELECTRONICS".equalsIgnoreCase(request.getProduct().getCategory())) {
            return "ELECTRONICS";
        }
        if ("US".equalsIgnoreCase(request.getCountry()) &&
            "CARD".equalsIgnoreCase(request.getPayment().getType())) {
            return "CARD";
        }
        if ("US".equalsIgnoreCase(request.getCountry()) &&
            "MERCHANT".equalsIgnoreCase(request.getCustomer().getType())) {
            return "MERCHANT";
        }
        return "DEFAULT";
    }

    private boolean verifyMerchant(String merchantId) {
        if (merchantId == null || merchantId.isEmpty()) {
            // If ID is missing, cannot verify, so treat as invalid.
            return false;
        }
        try {
            String url = baseHost + "/verifications/merchants?merchant_id=" + merchantId;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Boolean isValid = (Boolean) response.getBody().get("is_valid");
                return Boolean.TRUE.equals(isValid);
            }
        } catch (Exception e) {
             System.err.println("Merchant verification failed: " + e.getMessage());
        }
        return false;
    }

    private void sendExportAlert(TaxRequest request, double tax) {
        ExportAlert alert = new ExportAlert();
        alert.setCountry(request.getCountry());
        alert.setState(request.getState());
        alert.setQuantity(request.getQuantity());
        alert.setFinalTax(tax);

        ExportAlert.ProductInfo prod = new ExportAlert.ProductInfo();
        prod.setCategory(request.getProduct().getCategory());
        prod.setName(request.getProduct().getName());
        prod.setPartNumber(request.getProduct().getPartNumber());
        prod.setPrice(request.getProduct().getPrice());
        alert.setProductInformation(prod);

        ExportAlert.CustomerInfo custInfo = new ExportAlert.CustomerInfo();
        custInfo.setCustomerName(request.getCustomer().getName());
        custInfo.setCustomerAddress(request.getCustomer().getAddress());
        custInfo.setCustomerType(request.getCustomer().getType());

        ExportAlert.CustomerInfoWrapper wrapper = new ExportAlert.CustomerInfoWrapper();
        wrapper.setCustomerInformation(custInfo);
        alert.setCustomers(Collections.singletonList(wrapper));

        ExportAlert.PaymentInfo pay = new ExportAlert.PaymentInfo();
        pay.setPaymentMode(request.getPayment().getType());
        pay.setTransactionValue(request.getPayment().getAmount());
        alert.setPaymentInformation(pay);

        postAlert("/tax/international/alerts?category=EXPORT", alert);
    }

    private void sendStateTaxRebateAlert(TaxRequest request, double tax) {
        StateTaxRebateAlert alert = new StateTaxRebateAlert();
        alert.setProductDetails(Collections.singletonList(request.getProduct()));
        alert.setQuantity(request.getQuantity());
        alert.setCustomer(request.getCustomer());
        alert.setFinalTax(tax);

        StateTaxRebateAlert.PaymentDetail pd = new StateTaxRebateAlert.PaymentDetail();
        pd.setMedium(request.getPayment().getType());
        pd.setValue(request.getPayment().getAmount());
        alert.setPaymentDetail(pd);

        postAlert(stateSpecificHost + "/tax/rebate/alerts", alert);
    }

    private void sendGeneralAlert(TaxRequest request, double tax, String path) {
        GeneralAlert alert = new GeneralAlert(request, tax);
        postAlert(path, alert);
    }

    private void sendNotification(TaxRequest request, double tax) {
         GeneralAlert alert = new GeneralAlert(request, tax);
         postAlert(baseHost + "/tax/notifications", alert);
    }

    private void postAlert(String url, Object payload) {
        try {
            // Check if URL is relative (starts with /) and prepend baseHost if so
            if (url.startsWith("/")) {
                url = baseHost + url;
            }
            restTemplate.postForEntity(url, payload, String.class);
        } catch (Exception e) {
            // Log error but don't fail the calculation?
            // The requirement implies making the call.
            // I will just print stack trace for this implementation.
            System.err.println("Failed to send alert to " + url + ": " + e.getMessage());
        }
    }
}
