package com.campovilla.dto;

public class PagoResponseDTO {
    
    private String status; // "approved", "pending", "rejected"
    private String statusDetail;
    private Long paymentId;
    private String transactionId;
    private Double amount;
    private String currencyId;
    private String paymentMethod;
    private String message;
    private Boolean success;
    
    // Información adicional
    private String qrCode; // Para pagos con QR
    private String ticketUrl; // URL del comprobante
    private String externalReference;

    // Constructores
    public PagoResponseDTO() {
    }

    public PagoResponseDTO(Boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static PagoResponseDTO success(String message, String transactionId) {
        PagoResponseDTO response = new PagoResponseDTO();
        response.setSuccess(true);
        response.setMessage(message);
        response.setTransactionId(transactionId);
        response.setStatus("approved");
        return response;
    }

    public static PagoResponseDTO error(String message) {
        PagoResponseDTO response = new PagoResponseDTO();
        response.setSuccess(false);
        response.setMessage(message);
        response.setStatus("rejected");
        return response;
    }

    // Getters y Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusDetail() {
        return statusDetail;
    }

    public void setStatusDetail(String statusDetail) {
        this.statusDetail = statusDetail;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getCurrencyId() {
        return currencyId;
    }

    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getTicketUrl() {
        return ticketUrl;
    }

    public void setTicketUrl(String ticketUrl) {
        this.ticketUrl = ticketUrl;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }
}
