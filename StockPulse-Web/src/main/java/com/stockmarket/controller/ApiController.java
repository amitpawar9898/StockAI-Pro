package com.stockmarket.controller;

import com.stockmarket.dto.TradeRequest;
import com.stockmarket.dto.TradeResponse;
import com.stockmarket.model.*;
import com.stockmarket.service.*;
import com.stockmarket.jdbc.UserJdbcDao;
import com.stockmarket.jdbc.StockJdbcDao;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * REST API Controller — serves all JSON endpoints consumed by the HTML frontend.
 *
 * JDBC CRUD operations demonstrated:
 *  CREATE  — /api/auth/register  (UserJdbcDao or JPA insert)
 *  READ    — /api/stocks, /api/portfolio, /api/trades, /api/users/me
 *  UPDATE  — /api/profile/update, /api/profile/add-funds, /api/profile/change-password
 *  DELETE  — /api/profile/delete
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private final StockService     stockService;
    private final TradeService     tradeService;
    private final PortfolioService portfolioService;
    private final UserService      userService;
    private final UserJdbcDao      userJdbcDao;
    private final StockJdbcDao     stockJdbcDao;

    public ApiController(StockService stockService, TradeService tradeService,
                         PortfolioService portfolioService, UserService userService,
                         UserJdbcDao userJdbcDao, StockJdbcDao stockJdbcDao) {
        this.stockService     = stockService;
        this.tradeService     = tradeService;
        this.portfolioService = portfolioService;
        this.userService      = userService;
        this.userJdbcDao      = userJdbcDao;
        this.stockJdbcDao     = stockJdbcDao;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  AUTH — Register (CREATE)
    // ══════════════════════════════════════════════════════════════════════════

    @PostMapping("/auth/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String email    = body.get("email");
            String fullName = body.get("fullName");
            String password = body.get("password");

            if (username == null || email == null || password == null || password.length() < 6)
                return bad("Username, email, and password (6+ chars) are required.");

            userService.registerUser(username, email, fullName != null ? fullName : username, password);
            return ok("Account created. You can now log in.", null);
        } catch (IllegalArgumentException e) {
            return bad(e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  USER — Read current user
    // ══════════════════════════════════════════════════════════════════════════

    @GetMapping("/users/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByUsername(ud.getUsername());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id",        user.getId());
        data.put("username",  user.getUsername());
        data.put("fullName",  user.getFullName());
        data.put("email",     user.getEmail());
        data.put("balance",   user.getBalance());
        data.put("role",      user.getRole());
        data.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");
        return ok("OK", data);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  STOCKS — Read all / by symbol / gainers / losers / predict
    // ══════════════════════════════════════════════════════════════════════════

    @GetMapping("/stocks")
    public ResponseEntity<Map<String, Object>> getAllStocks() {
        List<Stock> stocks = stockService.getAllStocks();
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("success", true);
        resp.put("count", stocks.size());
        resp.put("data", stocks.stream().map(this::stockMap).toList());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/stocks/{symbol}")
    public ResponseEntity<Map<String, Object>> getStock(@PathVariable String symbol) {
        return stockService.getStockBySymbol(symbol)
            .map(s -> {
                BigDecimal pred = stockService.predictPrice(symbol);
                Map<String, Object> m = stockMap(s);
                m.put("predictedPrice", pred);
                return ok("OK", m);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stocks/gainers")
    public ResponseEntity<Map<String, Object>> getGainers() {
        return ResponseEntity.ok(Map.of("success", true,
            "data", stockService.getTopGainers(5).stream().map(this::stockMap).toList()));
    }

    @GetMapping("/stocks/losers")
    public ResponseEntity<Map<String, Object>> getLosers() {
        return ResponseEntity.ok(Map.of("success", true,
            "data", stockService.getTopLosers(5).stream().map(this::stockMap).toList()));
    }

    @GetMapping("/predict/{symbol}")
    public ResponseEntity<Map<String, Object>> predict(@PathVariable String symbol) {
        return stockService.getStockBySymbol(symbol).map(stock -> {
            BigDecimal pred = stockService.predictPrice(symbol);
            return ok("OK", Map.of(
                "symbol",         symbol,
                "currentPrice",   stock.getCurrentPrice(),
                "predictedPrice", pred,
                "confidence",     stock.getPredictionConfidence() != null ? stock.getPredictionConfidence() : 75.0,
                "signal",         pred.compareTo(stock.getCurrentPrice()) > 0 ? "BUY" : "SELL"
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TRADING — Buy / Sell (updates DB: trade + portfolio + balance)
    // ══════════════════════════════════════════════════════════════════════════

    @PostMapping("/trade/buy")
    public ResponseEntity<TradeResponse> buy(
            @AuthenticationPrincipal UserDetails ud,
            @Valid @RequestBody TradeRequest req) {
        User user = userService.findByUsername(ud.getUsername());
        TradeResponse resp = tradeService.buyStock(user, req);
        return resp.isSuccess() ? ResponseEntity.ok(resp) : ResponseEntity.badRequest().body(resp);
    }

    @PostMapping("/trade/sell")
    public ResponseEntity<TradeResponse> sell(
            @AuthenticationPrincipal UserDetails ud,
            @Valid @RequestBody TradeRequest req) {
        User user = userService.findByUsername(ud.getUsername());
        TradeResponse resp = tradeService.sellStock(user, req);
        return resp.isSuccess() ? ResponseEntity.ok(resp) : ResponseEntity.badRequest().body(resp);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PORTFOLIO — Read holdings + summary
    // ══════════════════════════════════════════════════════════════════════════

    @GetMapping("/portfolio")
    public ResponseEntity<Map<String, Object>> getPortfolio(
            @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByUsername(ud.getUsername());
        List<Portfolio> items = portfolioService.getUserPortfolio(user);

        List<Map<String, Object>> holdings = items.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("symbol",           p.getStockSymbol());
            m.put("name",             p.getStock() != null ? p.getStock().getName() : p.getStockSymbol());
            m.put("quantity",         p.getQuantity());
            m.put("averageBuyPrice",  p.getAverageBuyPrice());
            m.put("currentPrice",     p.getStock() != null ? p.getStock().getCurrentPrice() : 0);
            m.put("totalInvested",    p.getTotalInvested());
            m.put("currentValue",     p.getCurrentValue());
            m.put("profitLoss",       p.getProfitLoss());
            m.put("profitLossPercent",p.getProfitLossPercent());
            m.put("predictedPrice",   p.getStock() != null ? p.getStock().getPredictedPrice() : null);
            m.put("gaining",          p.getStock() != null && p.getStock().isGaining());
            return m;
        }).toList();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalValue",          portfolioService.getTotalPortfolioValue(user));
        summary.put("totalInvested",       portfolioService.getTotalInvested(user));
        summary.put("totalProfitLoss",     portfolioService.getTotalProfitLoss(user));
        summary.put("totalProfitLossPercent", portfolioService.getTotalProfitLossPercent(user));
        summary.put("availableBalance",    user.getBalance());
        summary.put("positions",           items.size());

        return ResponseEntity.ok(Map.of("success", true, "summary", summary, "holdings", holdings));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TRADES — Read trade history
    // ══════════════════════════════════════════════════════════════════════════

    @GetMapping("/trades")
    public ResponseEntity<Map<String, Object>> getTrades(
            @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByUsername(ud.getUsername());
        List<Trade> trades = tradeService.getUserTrades(user);

        List<Map<String, Object>> data = trades.stream().map(t -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",           t.getId());
            m.put("symbol",       t.getStockSymbol());
            m.put("type",         t.getType().name());
            m.put("quantity",     t.getQuantity());
            m.put("pricePerShare",t.getPricePerShare());
            m.put("totalAmount",  t.getTotalAmount());
            m.put("fee",          t.getFee());
            m.put("status",       t.getStatus().name());
            m.put("executedAt",   t.getExecutedAt() != null ? t.getExecutedAt().toString() : "");
            return m;
        }).toList();

        return ResponseEntity.ok(Map.of("success", true, "count", trades.size(), "trades", data));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PROFILE — Update / Add Funds / Change Password / Delete (CRUD)
    // ══════════════════════════════════════════════════════════════════════════

    /** JDBC UPDATE — update fullName and email */
    @PostMapping("/profile/update")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal UserDetails ud,
            @RequestBody Map<String, String> body) {
        try {
            userService.updateProfile(ud.getUsername(),
                body.getOrDefault("fullName", ""),
                body.getOrDefault("email", ""));
            return ok("Profile updated successfully.", null);
        } catch (IllegalArgumentException e) {
            return bad(e.getMessage());
        }
    }

    /** Add funds to balance (UPDATE balance via JPA) */
    @PostMapping("/profile/add-funds")
    public ResponseEntity<Map<String, Object>> addFunds(
            @AuthenticationPrincipal UserDetails ud,
            @RequestBody Map<String, Object> body) {
        try {
            Object amt = body.get("amount");
            if (amt == null) return bad("Amount is required.");
            BigDecimal amount = new BigDecimal(amt.toString());
            userService.addFunds(ud.getUsername(), amount);
            User user = userService.findByUsername(ud.getUsername());
            return ok("Funds added successfully.", Map.of("newBalance", user.getBalance()));
        } catch (IllegalArgumentException e) {
            return bad(e.getMessage());
        }
    }

    /** Change password (UPDATE password via JPA) */
    @PostMapping("/profile/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @AuthenticationPrincipal UserDetails ud,
            @RequestBody Map<String, String> body) {
        try {
            String cur = body.get("currentPassword");
            String nw  = body.get("newPassword");
            String cnf = body.get("confirmPassword");
            if (nw == null || !nw.equals(cnf))
                return bad("New passwords do not match.");
            userService.changePassword(ud.getUsername(), cur, nw);
            return ok("Password changed successfully.", null);
        } catch (IllegalArgumentException e) {
            return bad(e.getMessage());
        }
    }

    /** JDBC DELETE — delete account */
    @PostMapping("/profile/delete")
    public ResponseEntity<Map<String, Object>> deleteAccount(
            @AuthenticationPrincipal UserDetails ud,
            @RequestBody Map<String, String> body) {
        try {
            userService.deleteUser(ud.getUsername(), body.getOrDefault("confirmPassword", ""));
            return ok("Account deleted successfully.", null);
        } catch (IllegalArgumentException e) {
            return bad(e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  DASHBOARD — Aggregated data in one call
    // ══════════════════════════════════════════════════════════════════════════

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(
            @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByUsername(ud.getUsername());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("user", Map.of(
            "username", user.getUsername(),
            "fullName", user.getFullName() != null ? user.getFullName() : user.getUsername(),
            "balance",  user.getBalance()
        ));
        resp.put("portfolioValue",        portfolioService.getTotalPortfolioValue(user));
        resp.put("totalInvested",         portfolioService.getTotalInvested(user));
        resp.put("totalProfitLoss",       portfolioService.getTotalProfitLoss(user));
        resp.put("totalProfitLossPercent",portfolioService.getTotalProfitLossPercent(user));
        resp.put("positions",             portfolioService.getUserPortfolio(user).size());
        resp.put("gainers", stockService.getTopGainers(5).stream().map(this::stockMap).toList());
        resp.put("losers",  stockService.getTopLosers(5).stream().map(this::stockMap).toList());

        // JDBC READ — live stats via JdbcTemplate
        resp.put("jdbcStats", Map.of(
            "totalUsers",         userJdbcDao.countUsers(),
            "topGainersJdbc",     stockJdbcDao.topGainers(3),
            "userTradeSummary",   stockJdbcDao.userTradeSummary()
        ));

        return ResponseEntity.ok(resp);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private Map<String, Object> stockMap(Stock s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",               s.getId());
        m.put("symbol",           s.getSymbol());
        m.put("name",             s.getName());
        m.put("currentPrice",     s.getCurrentPrice());
        m.put("previousClose",    s.getPreviousClose());
        m.put("change",           s.getChange());
        m.put("changePercent",    s.getChangePercent() != null
            ? s.getChangePercent().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        m.put("openPrice",        s.getOpenPrice());
        m.put("highPrice",        s.getHighPrice());
        m.put("lowPrice",         s.getLowPrice());
        m.put("volume",           s.getVolume());
        m.put("sector",           s.getSector());
        m.put("predictedPrice",   s.getPredictedPrice());
        m.put("predictionConfidence", s.getPredictionConfidence());
        m.put("gaining",          s.isGaining());
        m.put("lastUpdated",      s.getLastUpdated() != null ? s.getLastUpdated().toString() : "");
        return m;
    }

    private ResponseEntity<Map<String, Object>> ok(String msg, Object data) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("success", true);
        r.put("message", msg);
        if (data != null) r.put("data", data);
        return ResponseEntity.ok(r);
    }

    private ResponseEntity<Map<String, Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", msg));
    }
}
