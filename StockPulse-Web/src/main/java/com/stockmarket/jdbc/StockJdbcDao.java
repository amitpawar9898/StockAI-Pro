package com.stockmarket.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * StockJdbcDao — direct JDBC queries for stock data reporting.
 *
 * Uses JdbcTemplate for raw SQL reads; useful for dashboards,
 * admin panels, and reports that need custom aggregations.
 */
@Repository
public class StockJdbcDao {

    private final JdbcTemplate jdbc;

    public StockJdbcDao(JdbcTemplate jdbcTemplate) {
        this.jdbc = jdbcTemplate;
    }

    /** All stocks with current price and change. */
    public List<Map<String, Object>> findAllStocks() {
        return jdbc.queryForList(
            "SELECT symbol, name, current_price, change_percent FROM stocks ORDER BY symbol"
        );
    }

    /** Top N gainers by change_percent. */
    public List<Map<String, Object>> topGainers(int limit) {
        return jdbc.queryForList(
            "SELECT symbol, name, current_price, change_percent FROM stocks " +
            "ORDER BY change_percent DESC LIMIT ?", limit
        );
    }

    /** Top N losers by change_percent. */
    public List<Map<String, Object>> topLosers(int limit) {
        return jdbc.queryForList(
            "SELECT symbol, name, current_price, change_percent FROM stocks " +
            "ORDER BY change_percent ASC LIMIT ?", limit
        );
    }

    /** Total trade volume for a given stock symbol. */
    public int totalTradeVolume(String symbol) {
        Integer vol = jdbc.queryForObject(
            "SELECT COALESCE(SUM(quantity), 0) FROM trades WHERE stock_symbol = ?",
            Integer.class, symbol
        );
        return vol != null ? vol : 0;
    }

    /** Per-user trade summary: number of trades and total value. */
    public List<Map<String, Object>> userTradeSummary() {
        String sql = """
            SELECT u.username,
                   COUNT(t.id)            AS trade_count,
                   COALESCE(SUM(t.total_amount), 0) AS total_value
            FROM users u
            LEFT JOIN trades t ON t.user_id = u.id
            GROUP BY u.username
            ORDER BY total_value DESC
            """;
        return jdbc.queryForList(sql);
    }
}
