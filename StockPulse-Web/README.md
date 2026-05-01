# 📈 SIT StockPulse Pro

**Spring Boot + HTML/JS Frontend + MySQL + JDBC**

Real-time stock market trading simulator with AI predictions, JDBC CRUD operations, and live database sync.

---

## ⚡ How to Run

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+ running

### 1. Start MySQL
Make sure MySQL is running. The app auto-creates the database.

### 2. Configure Database (if needed)
Open `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/stockmarket_db?createDatabaseIfNotExist=true...
spring.datasource.username=root
spring.datasource.password=mynewlaptop
```
Change `password` if yours is different.

### 3. Run the Application
```bash
net start | findstr -i mysql
```

```bash
C:\apache-maven\apache-maven-3.9.15\bin\mvn.cmd spring-boot:run
```

### 4. Open in Browser
# Find and kill whatever is on port 8080
netstat -ano | findstr :8080

# to kill and start
taskkill /PID 12345 /F

```
http://localhost:8080
```
Spring Boot starts → seeds database → HTML page opens automatically.

### Login Credentials
| Username | Password | Balance |
|----------|----------|---------|
| demo     | demo123  | $100,000 |
| admin    | admin123 | $100,000 |

---

## 🔧 Features

### Trading
- **Buy/Sell** stocks — saved to MySQL instantly
- **Live prices** update every 10 seconds
- **Portfolio** shows real-time P&L from database
- **Trade history** with full audit trail in MySQL

### AI Prediction
- **6-factor analysis**: RSI, LSTM simulation, Momentum, Volume, MA20, Sector
- **BUY/SELL signals** on candlestick chart
- Confidence score per stock

### Account
- **Add Funds** — increase your virtual balance
- **Edit Profile** — update name and email
- **Change Password** — BCrypt encrypted
- **Delete Account** — permanently removes all data

### JDBC CRUD (demonstrated in code)
| Operation | SQL | Used for |
|-----------|-----|----------|
| **CREATE** | `INSERT INTO users` | Register new account |
| **READ** | `SELECT * FROM users/stocks` | Dashboard stats |
| **UPDATE** | `UPDATE users SET full_name=?, email=?` | Edit profile |
| **DELETE** | `DELETE FROM users WHERE username=?` | Delete account |

---

## 📂 Project Structure

```
src/main/java/com/stockmarket/
├── StockPredictionApplication.java   ← Entry point
├── config/
│   ├── SecurityConfig.java           ← Spring Security (BCrypt, form login)
│   ├── JdbcConfig.java               ← JdbcTemplate bean
│   ├── WebSocketConfig.java          ← WebSocket for live prices
│   └── DataInitializer.java          ← Seeds demo/admin users + stocks
├── controller/
│   ├── ApiController.java            ← REST API (all /api/* endpoints)
│   └── PageController.java           ← Serves HTML pages
├── model/
│   ├── User.java                     ← JPA entity (users table)
│   ├── Stock.java                    ← JPA entity (stocks table)
│   ├── Trade.java                    ← JPA entity (trades table)
│   └── Portfolio.java                ← JPA entity (portfolio table)
├── repository/
│   ├── UserRepository.java           ← Spring Data JPA
│   ├── StockRepository.java
│   ├── TradeRepository.java
│   └── PortfolioRepository.java
├── service/
│   ├── UserService.java              ← CRUD + BCrypt + addFunds + deleteUser
│   ├── StockService.java             ← Price simulation + prediction
│   ├── TradeService.java             ← Buy/Sell execution + portfolio update
│   └── PortfolioService.java         ← P&L calculations
├── jdbc/
│   ├── UserJdbcDao.java              ← Direct JDBC: INSERT/SELECT/UPDATE/DELETE
│   └── StockJdbcDao.java             ← Direct JDBC: gainers, losers, summaries
├── dto/
│   ├── TradeRequest.java             ← Buy/Sell request payload
│   └── TradeResponse.java            ← Trade result
└── websocket/
    └── StockWebSocketPublisher.java  ← Broadcasts prices every 5s

src/main/resources/
├── application.properties            ← DB config, API keys, settings
└── templates/
    ├── app.html                      ← Main SPA (Dashboard, Market, Portfolio, History, Profile)
    ├── login.html                    ← Login page (Spring Security form)
    └── register.html                 ← Registration page
```

---

## 🌐 API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/stocks` | All 20 stocks with live prices |
| GET | `/api/stocks/{symbol}` | Single stock + prediction |
| GET | `/api/stocks/gainers` | Top 5 gainers |
| GET | `/api/stocks/losers` | Top 5 losers |
| GET | `/api/predict/{symbol}` | AI prediction for a stock |
| GET | `/api/portfolio` | User's holdings + P&L summary |
| GET | `/api/trades` | Full trade history |
| GET | `/api/dashboard` | All dashboard data in one call |
| GET | `/api/users/me` | Current user info |
| POST | `/api/trade/buy` | Execute a buy order |
| POST | `/api/trade/sell` | Execute a sell order |
| POST | `/api/profile/update` | Update name/email (JDBC UPDATE) |
| POST | `/api/profile/add-funds` | Add virtual funds |
| POST | `/api/profile/change-password` | Change password |
| POST | `/api/profile/delete` | Delete account (JDBC DELETE) |
| POST | `/api/auth/register-form` | Form-based registration |

---

## 🗄 Database Tables

| Table | Created by |
|-------|-----------|
| `users` | Hibernate auto-DDL |
| `stocks` | Hibernate auto-DDL |
| `trades` | Hibernate auto-DDL |
| `portfolio` | Hibernate auto-DDL |

No SQL scripts needed — Hibernate creates all tables on first run.

---

## ❗ Troubleshooting

**Cannot connect to MySQL:**
```bash
# Start MySQL service
# Windows: Open Services → MySQL80 → Start
# macOS:   brew services start mysql
# Linux:   sudo systemctl start mysql
```

**Wrong password error:**
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.password=YOUR_ACTUAL_MYSQL_PASSWORD
```

**Port 8080 already in use:**
```properties
server.port=8090
```
Then open `http://localhost:8090`
