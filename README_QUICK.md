# Stock Portfolio Manager - Quick Reference

## Overview
Enterprise-grade Java Swing desktop application for stock trading, portfolio management, and AI-powered financial analytics. ~95% complete with 60+ Java classes.

## Tech Stack

| Category | Technology |
|----------|------------|
| **Language** | Java 8+ |
| **UI Framework** | Java Swing with custom modern components |
| **Database** | H2 (embedded, file-based) |
| **Connection Pool** | HikariCP (min: 5, max: 10 connections) |
| **Database Connectivity** | JDBC with PreparedStatements |
| **Build Tool** | Maven 3.8+ |
| **API Integration** | Yahoo Finance, Alpha Vantage, CoinGecko, NewsAPI |
| **HTTP Client** | Apache HttpClient 4.5.14 |
| **JSON Processing** | Jackson 2.13.4 |
| **Caching** | Guava Cache |
| **Testing** | JUnit 5, Mockito |
| **Deployment** | Docker, Kubernetes-ready |

## Key Features

- **Trading**: Real-time stock trading, limit/stop-loss orders, multi-asset support
- **Portfolio Management**: Multi-portfolio creation, P&L tracking, rebalancing tools
- **Analytics**: AI-powered insights, technical indicators (RSI, MA), backtesting
- **Social**: Community forums, leaderboards, follow/copy trading, competitions
- **Security**: AES-256 encryption, MFA (TOTP), JWT tokens, fraud detection
- **UI**: Dark/light themes, responsive dashboard, 60+ screens, accessibility support
- **Reporting**: Tax reports, compliance exports, performance summaries (CSV/PDF)
- **Gamification**: Badges, achievements, experience points, daily challenges

## Project Structure

```
src/
├── App.java                     # Main entry point, screen manager
├── DashboardScreen.java         # Real-time market overview
├── TradingScreen.java           # Order execution interface
├── PortfolioScreen.java         # Portfolio management
├── AnalyticsReportsScreen.java  # Charts, AI insights, reports
├── CommunityScreen.java         # Forums, leaderboards, trading feeds
├── RealTimeStockAPI.java        # Yahoo Finance API integration (rate-limited)
├── AIAnalytics.java             # ML models, sentiment analysis, predictions
├── model/
│   ├── User.java                # User profiles, gamification stats
│   ├── Portfolio.java           # Portfolio metadata, positions
│   ├── Position.java            # Holdings with cost basis
│   ├── Transaction.java         # Trade records, audit trails
│   └── Stock.java               # Stock data, market info
├── com/stockportfolio/utils/
│   ├── DatabaseManager.java     # JDBC, H2, connection pooling
│   ├── ThemeManager.java        # UI theming
│   └── SettingsManager.java     # Configuration
└── [50+ additional classes for trading, security, APIs, etc.]
```

## JDBC Implementation

### Connection Management
```
DatabaseManager (Singleton)
├── HikariDataSource (Connection Pool)
│   ├── Connection Pool Size: 5-10 connections
│   ├── Connection Timeout: 30 seconds
│   ├── Idle Timeout: 10 minutes
│   └── Max Lifetime: 30 minutes
├── H2 Database URL: jdbc:h2:./data/stockportfolio
└── Credentials: username "sa", empty password
```

### How JDBC is Applied

1. **Initialization**
   ```java
   // DatabaseManager uses HikariCP for pooling
   HikariConfig config = new HikariConfig();
   config.setJdbcUrl("jdbc:h2:./data/stockportfolio;...");
   config.setMaximumPoolSize(10);
   config.setMinimumIdle(5);
   dataSource = new HikariDataSource(config);
   ```

2. **Operations Pattern**
   ```java
   // CRUD operations use try-with-resources and PreparedStatements
   try (Connection conn = dataSource.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)) {
       pstmt.setString(1, parameter);
       pstmt.setDouble(2, amount);
       ResultSet rs = pstmt.executeQuery();
       while (rs.next()) {
           // Process results
       }
   } catch (SQLException e) {
       // Error handling
   }
   ```

3. **Key Features**
   - **Connection Pooling**: HikariCP manages connection reuse, reduces overhead
   - **Prepared Statements**: Prevents SQL injection, improves performance
   - **Try-with-Resources**: Automatic resource cleanup
   - **Caching**: Guava Cache for frequently accessed data
   - **Thread Safety**: Synchronized getInstance(), connection pool handles concurrency
   - **Auto Schema Creation**: Tables created on first run with demo data

4. **Database Tables**
   - `users` - User authentication, profiles, gamification stats
   - `portfolios` - Portfolio metadata, values, benchmarks
   - `positions` - Holdings, cost basis, quantities
   - `transactions` - Trade records with timestamps
   - `stocks` - Stock metadata, market data
   - `watchlist_items` - User watchlists
   - `shared_portfolios` - Social trading
   - `competitions` - Leaderboard data

## Quick Start

### Prerequisites
- Java 8+ (JDK 11+ recommended)
- Maven 3.8+
- Internet connection (for stock data APIs)

### Build & Run
```bash
# Compile
mvn clean compile

# Run
mvn exec:java -Dexec.mainClass="App"

# Or use batch file (Windows)
RunStockPortfolio.bat

# Build JAR
mvn clean package
java -jar target/stock-portfolio-manager-1.1.0.jar
```

### Demo Login
- **Username**: demo
- **Password**: demo123

## API Dependencies
- **Market Data**: Yahoo Finance, Alpha Vantage
- **News**: NewsAPI, Bloomberg Terminal
- **Crypto**: CoinGecko
- **Economic**: FRED, World Bank
- **Email**: JavaMail
- **SMS**: Twilio (optional)
- **Forex**: Forex API

## Database Files
- **Location**: `./data/stockportfolio.h2.db`
- **Type**: H2 embedded database (file-based)
- **Backup**: Included in `./data/` directory

## Configuration

### Environment Variables (Optional)
- `ALPHA_VANTAGE_API_KEY` - For advanced stock data
- `NEWS_API_KEY` - For news integration
- `COINGECKO_API_KEY` - For cryptocurrency data

### Settings
- Located in `SettingsScreen.java`
- Persistent theme, notification preferences
- API rate limits: 60 requests/minute (Yahoo Finance)

## Performance Features
- **Asynchronous Loading**: CompletableFuture for non-blocking UI
- **Rate Limiting**: Semaphore-based API throttling
- **Caching**: Guava Cache for market data
- **Connection Pooling**: HikariCP reuses DB connections
- **Lazy Loading**: Dashboard loads data progressively

## Security Features
- AES-256 encryption for sensitive data
- SHA-256 hashing with salt for passwords
- MFA: TOTP-based OTP system
- JWT tokens with refresh rotation
- Fraud detection algorithms
- Rate limiting & DDoS protection
- Comprehensive audit logging

## Testing
```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=SystemIntegrationTest
```

## Docker Deployment
```bash
# Build Docker image
docker build -t stock-portfolio-manager .

# Run container
docker run -p 8080:8080 stock-portfolio-manager
```

## Development Paths

| Path | Purpose |
|------|---------|
| `/src` | All Java source files |
| `/data` | H2 database files |
| `/lib` | External JAR dependencies |
| `/target` | Build output |
| `.vscode/` | Debug/launch configurations |

## Useful Commands

| Command | Purpose |
|---------|---------|
| `mvn clean` | Remove build artifacts |
| `mvn compile` | Compile source code |
| `mvn test` | Run unit tests |
| `mvn package` | Create JAR |
| `mvn dependency:tree` | View dependencies |

## Troubleshooting

| Issue | Solution |
|-------|----------|
| "Database connection failed" | Check `./data/` directory exists and is writable |
| "API rate limit exceeded" | Application auto-throttles; wait 60s |
| "Stock data not loading" | Verify internet connection, check Yahoo Finance API |
| "UI not updating" | Ensure 30-second refresh cycle; check database connection |
| "Out of memory" | Increase JVM heap: `java -Xmx2g -jar ...` |

## File Format Support
- **Import/Export**: CSV, PDF
- **Backup**: H2 database native format
- **Configuration**: Properties files, environment variables

## Version Info
- **Current**: v1.1.0
- **Java Target**: 1.8+
- **Build Status**: ~95% complete, production-ready

## License & Support
Refer to project documentation for additional details.

---
**Last Updated**: 2026 | **Author**: Portfolio Development Team
