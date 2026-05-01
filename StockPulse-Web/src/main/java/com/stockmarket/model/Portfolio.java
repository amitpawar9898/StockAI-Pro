package com.stockmarket.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "stock_id"}))
public class Portfolio {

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

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "average_buy_price", nullable = false, precision = 15, scale = 4)
    private BigDecimal averageBuyPrice;

    @Column(name = "total_invested", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalInvested;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Constructors ──────────────────────────────────────────

    public Portfolio() {}

    public Portfolio(Long id, User user, Stock stock, String stockSymbol, Integer quantity,
                     BigDecimal averageBuyPrice, BigDecimal totalInvested, LocalDateTime createdAt,
                     LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.stock = stock;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.averageBuyPrice = averageBuyPrice;
        this.totalInvested = totalInvested;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getAverageBuyPrice() { return averageBuyPrice; }
    public void setAverageBuyPrice(BigDecimal averageBuyPrice) { this.averageBuyPrice = averageBuyPrice; }

    public BigDecimal getTotalInvested() { return totalInvested; }
    public void setTotalInvested(BigDecimal totalInvested) { this.totalInvested = totalInvested; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Transient Methods ─────────────────────────────────────

    @Transient
    public BigDecimal getCurrentValue() {
        if (stock != null && stock.getCurrentPrice() != null) {
            return stock.getCurrentPrice()
                       .multiply(BigDecimal.valueOf(quantity))
                       .setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    @Transient
    public BigDecimal getProfitLoss() {
        return getCurrentValue().subtract(totalInvested);
    }

    @Transient
    public BigDecimal getProfitLossPercent() {
        if (totalInvested.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return getProfitLoss()
               .divide(totalInvested, 4, RoundingMode.HALF_UP)
               .multiply(BigDecimal.valueOf(100))
               .setScale(2, RoundingMode.HALF_UP);
    }

    // ── Builder ───────────────────────────────────────────────

    public static PortfolioBuilder builder() { return new PortfolioBuilder(); }

    public static class PortfolioBuilder {
        private Long id;
        private User user;
        private Stock stock;
        private String stockSymbol;
        private Integer quantity;
        private BigDecimal averageBuyPrice;
        private BigDecimal totalInvested;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime updatedAt;

        public PortfolioBuilder id(Long id) { this.id = id; return this; }
        public PortfolioBuilder user(User user) { this.user = user; return this; }
        public PortfolioBuilder stock(Stock stock) { this.stock = stock; return this; }
        public PortfolioBuilder stockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; return this; }
        public PortfolioBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public PortfolioBuilder averageBuyPrice(BigDecimal averageBuyPrice) { this.averageBuyPrice = averageBuyPrice; return this; }
        public PortfolioBuilder totalInvested(BigDecimal totalInvested) { this.totalInvested = totalInvested; return this; }
        public PortfolioBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public PortfolioBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Portfolio build() {
            return new Portfolio(id, user, stock, stockSymbol, quantity, averageBuyPrice,
                              totalInvested, createdAt, updatedAt);
        }
    }
}
