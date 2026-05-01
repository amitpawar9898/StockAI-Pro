package com.stockmarket.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 10)
    private String symbol;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 15, scale = 4)
    private BigDecimal previousClose;

    @Column(precision = 10, scale = 4)
    private BigDecimal changePercent;

    @Column(name = "price_change", precision = 15, scale = 4)
    private BigDecimal change;

    @Column(precision = 15, scale = 4)
    private BigDecimal openPrice;

    @Column(precision = 15, scale = 4)
    private BigDecimal highPrice;

    @Column(precision = 15, scale = 4)
    private BigDecimal lowPrice;

    @Column(name = "volume")
    private Long volume;

    @Column(name = "market_cap")
    private Long marketCap;

    @Column(length = 50)
    private String sector;

    @Column(name = "predicted_price", precision = 15, scale = 4)
    private BigDecimal predictedPrice;

    @Column(name = "prediction_confidence", precision = 5, scale = 2)
    private BigDecimal predictionConfidence;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated = LocalDateTime.now();

    // ── Constructors ──────────────────────────────────────────

    public Stock() {}

    public Stock(Long id, String symbol, String name, BigDecimal currentPrice, BigDecimal previousClose,
                 BigDecimal changePercent, BigDecimal change, BigDecimal openPrice, BigDecimal highPrice,
                 BigDecimal lowPrice, Long volume, Long marketCap, String sector, BigDecimal predictedPrice,
                 BigDecimal predictionConfidence, LocalDateTime lastUpdated) {
        this.id = id;
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.previousClose = previousClose;
        this.changePercent = changePercent;
        this.change = change;
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.volume = volume;
        this.marketCap = marketCap;
        this.sector = sector;
        this.predictedPrice = predictedPrice;
        this.predictionConfidence = predictionConfidence;
        this.lastUpdated = lastUpdated;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getPreviousClose() { return previousClose; }
    public void setPreviousClose(BigDecimal previousClose) { this.previousClose = previousClose; }

    public BigDecimal getChangePercent() { return changePercent; }
    public void setChangePercent(BigDecimal changePercent) { this.changePercent = changePercent; }

    public BigDecimal getChange() { return change; }
    public void setChange(BigDecimal change) { this.change = change; }

    public BigDecimal getOpenPrice() { return openPrice; }
    public void setOpenPrice(BigDecimal openPrice) { this.openPrice = openPrice; }

    public BigDecimal getHighPrice() { return highPrice; }
    public void setHighPrice(BigDecimal highPrice) { this.highPrice = highPrice; }

    public BigDecimal getLowPrice() { return lowPrice; }
    public void setLowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; }

    public Long getVolume() { return volume; }
    public void setVolume(Long volume) { this.volume = volume; }

    public Long getMarketCap() { return marketCap; }
    public void setMarketCap(Long marketCap) { this.marketCap = marketCap; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public BigDecimal getPredictedPrice() { return predictedPrice; }
    public void setPredictedPrice(BigDecimal predictedPrice) { this.predictedPrice = predictedPrice; }

    public BigDecimal getPredictionConfidence() { return predictionConfidence; }
    public void setPredictionConfidence(BigDecimal predictionConfidence) { this.predictionConfidence = predictionConfidence; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    // ── Transient Methods ─────────────────────────────────────

    @Transient
    public BigDecimal getChangeAmount() {
        if (currentPrice != null && previousClose != null) {
            return currentPrice.subtract(previousClose);
        }
        return BigDecimal.ZERO;
    }

    @Transient
    public boolean isGaining() {
        return change != null && change.compareTo(BigDecimal.ZERO) > 0;
    }

    // ── Builder ───────────────────────────────────────────────

    public static StockBuilder builder() { return new StockBuilder(); }

    public static class StockBuilder {
        private Long id;
        private String symbol;
        private String name;
        private BigDecimal currentPrice;
        private BigDecimal previousClose;
        private BigDecimal changePercent;
        private BigDecimal change;
        private BigDecimal openPrice;
        private BigDecimal highPrice;
        private BigDecimal lowPrice;
        private Long volume;
        private Long marketCap;
        private String sector;
        private BigDecimal predictedPrice;
        private BigDecimal predictionConfidence;
        private LocalDateTime lastUpdated = LocalDateTime.now();

        public StockBuilder id(Long id) { this.id = id; return this; }
        public StockBuilder symbol(String symbol) { this.symbol = symbol; return this; }
        public StockBuilder name(String name) { this.name = name; return this; }
        public StockBuilder currentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; return this; }
        public StockBuilder previousClose(BigDecimal previousClose) { this.previousClose = previousClose; return this; }
        public StockBuilder changePercent(BigDecimal changePercent) { this.changePercent = changePercent; return this; }
        public StockBuilder change(BigDecimal change) { this.change = change; return this; }
        public StockBuilder openPrice(BigDecimal openPrice) { this.openPrice = openPrice; return this; }
        public StockBuilder highPrice(BigDecimal highPrice) { this.highPrice = highPrice; return this; }
        public StockBuilder lowPrice(BigDecimal lowPrice) { this.lowPrice = lowPrice; return this; }
        public StockBuilder volume(Long volume) { this.volume = volume; return this; }
        public StockBuilder marketCap(Long marketCap) { this.marketCap = marketCap; return this; }
        public StockBuilder sector(String sector) { this.sector = sector; return this; }
        public StockBuilder predictedPrice(BigDecimal predictedPrice) { this.predictedPrice = predictedPrice; return this; }
        public StockBuilder predictionConfidence(BigDecimal predictionConfidence) { this.predictionConfidence = predictionConfidence; return this; }
        public StockBuilder lastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; return this; }

        public Stock build() {
            return new Stock(id, symbol, name, currentPrice, previousClose, changePercent, change,
                           openPrice, highPrice, lowPrice, volume, marketCap, sector,
                           predictedPrice, predictionConfidence, lastUpdated);
        }
    }
}
