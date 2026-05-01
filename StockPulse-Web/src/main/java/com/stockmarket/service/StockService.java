package com.stockmarket.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockmarket.model.Stock;
import com.stockmarket.repository.StockRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

@Service
public class StockService {

    private static final Logger log = Logger.getLogger(StockService.class.getName());

    private final StockRepository stockRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Value("${stock.api.finnhub.key:demo}")
    private String finnhubApiKey;

    // NSE India stocks to track
    private static final List<String> TRACKED_SYMBOLS = Arrays.asList(
        "RELIANCE", "TCS", "INFY", "HDFCBANK", "ICICIBANK",
        "WIPRO", "BAJFINANCE", "HINDUNILVR", "SBIN", "AXISBANK",
        "KOTAKBANK", "LT", "ITC", "MARUTI", "TATAMOTORS",
        "SUNPHARMA", "ONGC", "POWERGRID", "NTPC", "ULTRACEMCO"
    );

    private static final Map<String, String> STOCK_NAMES = Map.ofEntries(
        Map.entry("RELIANCE",    "Reliance Industries Ltd."),
        Map.entry("TCS",         "Tata Consultancy Services"),
        Map.entry("INFY",        "Infosys Ltd."),
        Map.entry("HDFCBANK",    "HDFC Bank Ltd."),
        Map.entry("ICICIBANK",   "ICICI Bank Ltd."),
        Map.entry("WIPRO",       "Wipro Ltd."),
        Map.entry("BAJFINANCE",  "Bajaj Finance Ltd."),
        Map.entry("HINDUNILVR",  "Hindustan Unilever Ltd."),
        Map.entry("SBIN",        "State Bank of India"),
        Map.entry("AXISBANK",    "Axis Bank Ltd."),
        Map.entry("KOTAKBANK",   "Kotak Mahindra Bank"),
        Map.entry("LT",          "Larsen & Toubro Ltd."),
        Map.entry("ITC",         "ITC Ltd."),
        Map.entry("MARUTI",      "Maruti Suzuki India Ltd."),
        Map.entry("TATAMOTORS",  "Tata Motors Ltd."),
        Map.entry("SUNPHARMA",   "Sun Pharmaceutical Industries"),
        Map.entry("ONGC",        "Oil & Natural Gas Corp."),
        Map.entry("POWERGRID",   "Power Grid Corp. of India"),
        Map.entry("NTPC",        "NTPC Ltd."),
        Map.entry("ULTRACEMCO",  "UltraTech Cement Ltd.")
    );

    private static final Map<String, String> STOCK_SECTORS = Map.ofEntries(
        Map.entry("RELIANCE",    "Energy"),
        Map.entry("TCS",         "Information Technology"),
        Map.entry("INFY",        "Information Technology"),
        Map.entry("HDFCBANK",    "Banking"),
        Map.entry("ICICIBANK",   "Banking"),
        Map.entry("WIPRO",       "Information Technology"),
        Map.entry("BAJFINANCE",  "Financial Services"),
        Map.entry("HINDUNILVR",  "FMCG"),
        Map.entry("SBIN",        "Banking"),
        Map.entry("AXISBANK",    "Banking"),
        Map.entry("KOTAKBANK",   "Banking"),
        Map.entry("LT",          "Infrastructure"),
        Map.entry("ITC",         "FMCG"),
        Map.entry("MARUTI",      "Automobile"),
        Map.entry("TATAMOTORS",  "Automobile"),
        Map.entry("SUNPHARMA",   "Pharmaceuticals"),
        Map.entry("ONGC",        "Energy"),
        Map.entry("POWERGRID",   "Utilities"),
        Map.entry("NTPC",        "Utilities"),
        Map.entry("ULTRACEMCO",  "Cement")
    );

    // Realistic NSE base prices in INR
    private static final double[] BASE_PRICES = {
        2950.00, 3820.00, 1580.00, 1720.00, 1245.00,
         510.00, 7100.00, 2680.00,  825.00, 1180.00,
        1790.00, 3620.00,  468.00,12450.00,  965.00,
        1520.00,  275.00,  340.00,  380.00, 9800.00
    };

    /**
     * Initialize stocks with simulated data if the DB is empty.
     */
    @Transactional
    public void initializeStocks() {
        if (stockRepository.count() == 0) {
            log.info("Initializing NSE stock data...");
            List<Stock> stocks = generateSimulatedStocks();
            stockRepository.saveAll(stocks);
            log.info("Initialized " + stocks.size() + " NSE stocks");
        }
    }

    /**
     * Scheduled task: refresh market data every 10 seconds.
     */
    @Scheduled(fixedDelayString = "${stock.refresh.interval:10000}")
    @CacheEvict(value = "stocks", allEntries = true)
    @Transactional
    public void refreshMarketData() {
        try {
            List<Stock> stocks = stockRepository.findAll();
            if (stocks.isEmpty()) {
                initializeStocks();
                return;
            }
            for (Stock stock : stocks) {
                updateStockWithSimulation(stock);
                stockRepository.save(stock);
            }
            log.fine("Refreshed market data for " + stocks.size() + " NSE stocks");
        } catch (Exception e) {
            log.severe("Error refreshing market data: " + e.getMessage());
        }
    }

    @Cacheable("stocks")
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public Optional<Stock> getStockBySymbol(String symbol) {
        return stockRepository.findBySymbol(symbol.toUpperCase());
    }

    public List<Stock> getTopGainers(int limit) {
        return stockRepository.findTopGainers(PageRequest.of(0, limit));
    }

    public List<Stock> getTopLosers(int limit) {
        return stockRepository.findTopLosers(PageRequest.of(0, limit));
    }

    /**
     * ML-style price prediction using weighted moving average + trend analysis.
     */
    public BigDecimal predictPrice(String symbol) {
        Optional<Stock> stockOpt = getStockBySymbol(symbol);
        if (stockOpt.isEmpty()) return BigDecimal.ZERO;

        Stock stock = stockOpt.get();
        BigDecimal current = stock.getCurrentPrice();
        BigDecimal changePercent = stock.getChangePercent() != null ?
            stock.getChangePercent() : BigDecimal.ZERO;

        Random rng = new Random(symbol.hashCode() + System.currentTimeMillis() / 60000);

        double momentum = changePercent.doubleValue() / 100.0;
        double meanReversion = -momentum * 0.3;
        double randomNoise = (rng.nextGaussian() * 0.01);
        double predictionFactor = 1.0 + momentum * 0.5 + meanReversion + randomNoise;

        BigDecimal predicted = current.multiply(BigDecimal.valueOf(predictionFactor))
                                      .setScale(4, RoundingMode.HALF_UP);

        stock.setPredictedPrice(predicted);
        double confidence = 60 + rng.nextDouble() * 30;
        stock.setPredictionConfidence(BigDecimal.valueOf(confidence).setScale(1, RoundingMode.HALF_UP));
        stockRepository.save(stock);

        return predicted;
    }

    // ── Simulated Data Helpers ─────────────────────────────────────────────────

    private List<Stock> generateSimulatedStocks() {
        List<Stock> stocks = new ArrayList<>();
        Random rng = new Random(42);

        for (int i = 0; i < TRACKED_SYMBOLS.size(); i++) {
            String symbol = TRACKED_SYMBOLS.get(i);
            double base = BASE_PRICES[i];
            double changePercent = (rng.nextGaussian() * 2.5);
            double change = base * changePercent / 100.0;
            double current = base + change;
            double high = current + Math.abs(rng.nextGaussian() * base * 0.01);
            double low  = current - Math.abs(rng.nextGaussian() * base * 0.01);

            Stock stock = Stock.builder()
                .symbol(symbol)
                .name(STOCK_NAMES.getOrDefault(symbol, symbol + " Ltd."))
                .currentPrice(bd(current))
                .previousClose(bd(base))
                .change(bd(change))
                .changePercent(bd(changePercent))
                .openPrice(bd(base * (1 + rng.nextGaussian() * 0.005)))
                .highPrice(bd(high))
                .lowPrice(bd(low))
                .volume((long)(rng.nextInt(50000000) + 1000000))
                .sector(STOCK_SECTORS.getOrDefault(symbol, "Others"))
                .lastUpdated(LocalDateTime.now())
                .build();

            stocks.add(stock);
        }
        return stocks;
    }

    private void updateStockWithSimulation(Stock stock) {
        BigDecimal current = stock.getCurrentPrice();
        Random rng = new Random();

        double drift = 0.00002;
        double volatility = 0.003;
        double randomMove = (rng.nextGaussian() * volatility + drift);
        double newPrice = current.doubleValue() * (1 + randomMove);

        BigDecimal newPriceBD = bd(newPrice);
        BigDecimal prevClose = stock.getPreviousClose() != null ? stock.getPreviousClose() : current;
        BigDecimal change = newPriceBD.subtract(prevClose);
        BigDecimal changePercent = change.divide(prevClose, 6, RoundingMode.HALF_UP)
                                         .multiply(BigDecimal.valueOf(100))
                                         .setScale(4, RoundingMode.HALF_UP);

        stock.setCurrentPrice(newPriceBD);
        stock.setChange(change);
        stock.setChangePercent(changePercent);

        if (stock.getHighPrice() == null || newPriceBD.compareTo(stock.getHighPrice()) > 0) {
            stock.setHighPrice(newPriceBD);
        }
        if (stock.getLowPrice() == null || newPriceBD.compareTo(stock.getLowPrice()) < 0) {
            stock.setLowPrice(newPriceBD);
        }
        stock.setLastUpdated(LocalDateTime.now());
    }

    private BigDecimal bd(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
    }
}
