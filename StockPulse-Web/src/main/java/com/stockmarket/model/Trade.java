package com.stockmarket.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trades")
public class Trade {

    public enum TradeType { BUY, SELL }
    public enum TradeStatus { PENDING, COMPLETED, FAILED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @Column(name = "stock_symbol", nullable = false, length = 10)
    private String stockSymbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeType type;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "price_per_share", nullable = false, precision = 15, scale = 4)
    private BigDecimal pricePerShare;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "fee", precision = 10, scale = 2)
    private BigDecimal fee = new BigDecimal("0.00");

    @Enumerated(EnumType.STRING)
    private TradeStatus status = TradeStatus.COMPLETED;

    @Column(name = "executed_at")
    private LocalDateTime executedAt = LocalDateTime.now();

    @Column(name = "notes", length = 500)
    private String notes;

    // ── Constructors ──────────────────────────────────────────

    public Trade() {}

    public Trade(Long id, User user, Stock stock, String stockSymbol, TradeType type, Integer quantity,
                 BigDecimal pricePerShare, BigDecimal totalAmount, BigDecimal fee, TradeStatus status,
                 LocalDateTime executedAt, String notes) {
        this.id = id;
        this.user = user;
        this.stock = stock;
        this.stockSymbol = stockSymbol;
        this.type = type;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = totalAmount;
        this.fee = fee;
        this.status = status;
        this.executedAt = executedAt;
        this.notes = notes;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Stock getStock() { return stock; }
    public void setStock(Stock stock) { this.stock = stock; }

    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; }

    public TradeType getType() { return type; }
    public void setType(TradeType type) { this.type = type; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPricePerShare() { return pricePerShare; }
    public void setPricePerShare(BigDecimal pricePerShare) { this.pricePerShare = pricePerShare; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    public TradeStatus getStatus() { return status; }
    public void setStatus(TradeStatus status) { this.status = status; }

    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // ── Builder ───────────────────────────────────────────────

    public static TradeBuilder builder() { return new TradeBuilder(); }

    public static class TradeBuilder {
        private Long id;
        private User user;
        private Stock stock;
        private String stockSymbol;
        private TradeType type;
        private Integer quantity;
        private BigDecimal pricePerShare;
        private BigDecimal totalAmount;
        private BigDecimal fee = new BigDecimal("0.00");
        private TradeStatus status = TradeStatus.COMPLETED;
        private LocalDateTime executedAt = LocalDateTime.now();
        private String notes;

        public TradeBuilder id(Long id) { this.id = id; return this; }
        public TradeBuilder user(User user) { this.user = user; return this; }
        public TradeBuilder stock(Stock stock) { this.stock = stock; return this; }
        public TradeBuilder stockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; return this; }
        public TradeBuilder type(TradeType type) { this.type = type; return this; }
        public TradeBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public TradeBuilder pricePerShare(BigDecimal pricePerShare) { this.pricePerShare = pricePerShare; return this; }
        public TradeBuilder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public TradeBuilder fee(BigDecimal fee) { this.fee = fee; return this; }
        public TradeBuilder status(TradeStatus status) { this.status = status; return this; }
        public TradeBuilder executedAt(LocalDateTime executedAt) { this.executedAt = executedAt; return this; }
        public TradeBuilder notes(String notes) { this.notes = notes; return this; }

        public Trade build() {
            return new Trade(id, user, stock, stockSymbol, type, quantity, pricePerShare,
                           totalAmount, fee, status, executedAt, notes);
        }
    }
}
