package com.stockmarket.dto;

public class TradeResponse {
    private boolean success;
    private String message;
    private String symbol;
    private Integer quantity;
    private Double pricePerShare;
    private Double totalAmount;
    private Double newBalance;
    private String tradeType;

    public TradeResponse() {}

    public TradeResponse(boolean success, String message, String symbol, Integer quantity,
                         Double pricePerShare, Double totalAmount, Double newBalance, String tradeType) {
        this.success = success;
        this.message = message;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = totalAmount;
        this.newBalance = newBalance;
        this.tradeType = tradeType;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getPricePerShare() { return pricePerShare; }
    public void setPricePerShare(Double pricePerShare) { this.pricePerShare = pricePerShare; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public Double getNewBalance() { return newBalance; }
    public void setNewBalance(Double newBalance) { this.newBalance = newBalance; }

    public String getTradeType() { return tradeType; }
    public void setTradeType(String tradeType) { this.tradeType = tradeType; }

    // ── Builder ───────────────────────────────────────────────

    public static TradeResponseBuilder builder() { return new TradeResponseBuilder(); }

    public static class TradeResponseBuilder {
        private boolean success;
        private String message;
        private String symbol;
        private Integer quantity;
        private Double pricePerShare;
        private Double totalAmount;
        private Double newBalance;
        private String tradeType;

        public TradeResponseBuilder success(boolean success) { this.success = success; return this; }
        public TradeResponseBuilder message(String message) { this.message = message; return this; }
        public TradeResponseBuilder symbol(String symbol) { this.symbol = symbol; return this; }
        public TradeResponseBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public TradeResponseBuilder pricePerShare(Double pricePerShare) { this.pricePerShare = pricePerShare; return this; }
        public TradeResponseBuilder totalAmount(Double totalAmount) { this.totalAmount = totalAmount; return this; }
        public TradeResponseBuilder newBalance(Double newBalance) { this.newBalance = newBalance; return this; }
        public TradeResponseBuilder tradeType(String tradeType) { this.tradeType = tradeType; return this; }

        public TradeResponse build() {
            return new TradeResponse(success, message, symbol, quantity, pricePerShare,
                                   totalAmount, newBalance, tradeType);
        }
    }
}
