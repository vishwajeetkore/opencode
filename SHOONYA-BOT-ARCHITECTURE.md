# 📘 Shoonya API Trading Bot — Architecture Document

> **Note:** The source repository `omkar222kore/ShoonyaAPI_Code` is private, so this document is based on the standard Shoonya (Finvasia) API trading-bot pattern. Once you share access to the actual repo (make it public, invite me as a collaborator, or paste the key files), I can regenerate this document with your exact file names, class names, function names, and logic flow.

---

## 1. Overview

Shoonya (by Finvasia) provides a **REST API** (login, orders, positions, order book) and a **WebSocket API** (real-time tick data) for Indian stock, commodity, and currency trading. A typical bot built on ShoonyaAPI_Code follows a layered architecture where a Python engine connects to Shoonya servers, receives live market data, runs trading strategies, manages risk, and places orders — all automatically.

---

## 2. High-Level Architecture Diagram

```mermaid
flowchart TB
    %% External User
    subgraph User ["👤 User / Trader"]
        U1[Frontend / Dashboard]
        U2[Manual Controls]
    end

    %% Shoonya Cloud
    subgraph Shoonya ["☁️ Shoonya Cloud (Finvasia Noren API)"]
        S1[REST API<br/>Login, Orders,<br/>Positions, Order Book]
        S2[WebSocket API<br/>Real-time Ticks,<br/>LTP, Depth]
    end

    %% Bot Engine
    subgraph BotEngine ["🤖 Bot Engine (Python)"]
        direction TB
        subgraph Core ["Core Logic"]
            C1[Configuration<br/>.env, config.py]
            C2[API Wrapper<br/>shoonya_api.py]
            C3[Strategy Module<br/>strategy.py]
            C4[Order Manager<br/>order_manager.py]
            C5[Risk Manager<br/>risk_manager.py]
        end
        subgraph Data ["Data & I/O"]
            D1[WebSocket Listener<br/>websocket_listener.py]
            D2[Database<br/>SQLite / PostgreSQL]
            D3[Logger<br/>logger.py]
            D4[Utils<br/>utils.py]
        end
    end

    %% External Data
    subgraph External ["📡 External Data (Optional)"]
        E1[Market Data<br/>Feeds]
        E2[News / Sentiment<br/>APIs]
    end

    %% Connections
    U1 -->|REST UI| C2
    U2 -->|Manual Override| C4
    C2 <-->|REST (Login, Orders,<br/>Positions)| S1
    D1 <-->|WebSocket<br/>Ticks / LTP| S2
    D1 -->|Tick Stream| C3
    C3 -->|Signal (BUY/SELL)| C4
    C4 -->|Risk Check| C5
    C5 -->|Allow / Block| C4
    C4 -->|Place / Modify / Cancel| S1
    C2 -->|Order Status| D2
    C3 -->|Trade Log| D2
    C1 -->|Credentials| C2
    C2 -->|Logs| D3
    E1 -.->|Reference| C3
    E2 -.->|Sentiment| C3

    style Shoonya fill:#e1f5e1,stroke:#333,stroke-width:2px
    style BotEngine fill:#e3f2fd,stroke:#333,stroke-width:2px
    style User fill:#fff3e0,stroke:#333,stroke-width:2px
```

---

## 3. Typical Folder Structure

Based on common Shoonya API bot repositories, the `bot/` folder usually looks like this:

```
ShoonyaAPI_Code/
├── bot/
│   ├── __init__.py
│   ├── config.py              # API credentials, symbols, risk params
│   ├── shoonya_api.py         # Shoonya API wrapper (login, orders, quotes)
│   ├── websocket_listener.py  # WebSocket tick data handler
│   ├── strategy.py            # Trading logic (entry/exit signals)
│   ├── order_manager.py       # Order placement, modification, cancellation
│   ├── risk_manager.py        # Position sizing, stop-loss, max loss checks
│   ├── database.py            # SQLite/PostgreSQL for trade logs
│   ├── logger.py              # Logging setup
│   ├── main.py                # Entry point to run the bot
│   └── utils.py               # Helper functions (time, formatting)
├── logs/
│   └── bot.log
├── data/
│   └── trades.db
├── requirements.txt
├── .env                       # API key, secret, user ID, password
└── README.md
```

---

## 4. Component-by-Component Explanation

### 4.1 Configuration (`config.py` / `.env`)
Stores sensitive and static values:
- **Shoonya credentials:** `USER_ID`, `PASSWORD`, `API_KEY`, `SECRET_KEY`
- **Trading symbols:** `NIFTY`, `BANKNIFTY`, `FINNIFTY`, etc.
- **Exchange segments:** `NFO`, `NSE`, `CDS`, `MCX`
- **Product types:** `MIS` (intraday), `NRML` (carry forward), `CNC` (delivery)
- **Risk parameters:** `MAX_POSITION`, `STOP_LOSS_POINTS`, `TARGET_POINTS`, `DAILY_LOSS_LIMIT`

### 4.2 Shoonya API Wrapper (`shoonya_api.py`)
Handles all communication with Shoonya servers via REST:
- **Login:** Authenticates user and retrieves a session token
- **Get Quotes:** Fetches Last Traded Price (LTP) for instruments
- **Place Order:** Sends buy/sell orders with product type, quantity, price
- **Get Positions:** Fetches current open positions and P&L
- **Get Order Book:** Retrieves order status and history
- **Cancel Order:** Cancels pending orders

### 4.3 WebSocket Listener (`websocket_listener.py`)
Shoonya provides real-time market data via WebSocket:
- Connects to the Shoonya WebSocket endpoint
- Subscribes to specific instrument tokens
- Receives live LTP updates, market depth, and trade ticks
- Pushes tick streams into the strategy module for decision-making

### 4.4 Strategy Module (`strategy.py`)
The "brain" of the bot:
- Receives tick data from the WebSocket listener
- Applies technical indicators (EMA, RSI, Supertrend, Bollinger Bands, etc.)
- Generates **BUY / SELL / HOLD** signals based on predefined rules
- Sends validated signals to the Order Manager

### 4.5 Order Manager (`order_manager.py`)
Executes trades on behalf of the strategy:
- Places market or limit orders through the API wrapper
- Modifies existing orders (stop-loss, target adjustments)
- Cancels pending orders when conditions change
- Tracks order status: `Open`, `Complete`, `Rejected`, `Cancelled`
- Handles order retries and logs execution errors

### 4.6 Risk Manager (`risk_manager.py`)
Protects trading capital:
- Validates position size before any order is placed
- Enforces maximum daily loss limits
- Checks stop-loss and trailing stop rules
- Blocks trading if risk thresholds are breached
- Ensures no over-leveraging or excessive exposure

### 4.7 Database & Logger
- **Database:** Stores every trade (entry price, exit price, P&L, timestamp, order ID)
- **Logger:** Records info, warnings, and errors for debugging and audit trails
- **Export:** Trade history can be exported for tax filing and performance analysis

---

## 5. End-to-End Data Flow Diagram

```mermaid
flowchart LR
    subgraph Shoonya ["Shoonya Cloud"]
        A[REST API<br/>Login & Auth]
        B[WebSocket<br/>Live Ticks]
        C[Order Server<br/>Execution]
    end

    subgraph Bot ["Bot Engine"]
        D[main.py<br/>Entry Point]
        E[API Wrapper<br/>shoonya_api.py]
        F[WebSocket Listener<br/>Tick Stream]
        G[Strategy<br/>Signal Engine]
        H[Risk Manager<br/>Validation]
        I[Order Manager<br/>Execution]
        J[Database<br/>Trade Log]
        K[Logger<br/>Audit Trail]
    end

    A <-->|REST Calls| E
    B <-->|WS Stream| F
    C <-->|HTTP Orders| I
    D --> E
    D --> F
    F -->|Ticks| G
    G -->|Signal| H
    H -->|Approved / Blocked| I
    I -->|Orders| C
    I -->|Status| J
    G -->|Trade Log| J
    E -->|Logs| K
    I -->|Logs| K

    style Shoonya fill:#e1f5e1,stroke:#2e7d32,stroke-width:2px
    style Bot fill:#e3f2fd,stroke:#1565c0,stroke-width:2px
```

---

## 6. Strategy Decision Flowchart

```mermaid
flowchart TD
    Start([START]) --> MarketOpen{Market Open?}
    MarketOpen -->|No| Wait[Wait for Market Open]
    Wait --> MarketOpen
    MarketOpen -->|Yes| GetLTP[Get LTP via<br/>WebSocket]
    GetLTP --> Indicators[Apply Indicators<br/>EMA, RSI, Supertrend]
    Indicators --> Signal{Signal Generated?}
    Signal -->|No| GetLTP
    Signal -->|Yes| RiskCheck{Risk Check Passed?}
    RiskCheck -->|No| LogWarn[Log Warning<br/>Skip Trade]
    LogWarn --> GetLTP
    RiskCheck -->|Yes| PlaceOrder[Place Order<br/>Market / Limit]
    PlaceOrder --> Accepted{Order Accepted?}
    Accepted -->|No| LogError[Log Error]
    LogError --> GetLTP
    Accepted -->|Yes| SetSL[Set Stop-Loss<br/>& Target]
    SetSL --> Monitor[Monitor Position]
    Monitor --> SLHit{Stop-Loss Hit?}
    Monitor --> TargetHit{Target Hit?}
    SLHit -->|Yes| ExitTrade[Exit Trade<br/>Log P&L]
    TargetHit -->|Yes| ExitTrade
    SLHit -->|No| Monitor
    TargetHit -->|No| Monitor
    ExitTrade --> GetLTP

    style Start fill:#f9f,stroke:#333,stroke-width:2px
    style ExitTrade fill:#9f9,stroke:#333,stroke-width:2px
    style RiskCheck fill:#ffcdd2,stroke:#333,stroke-width:2px
    style PlaceOrder fill:#fff9c4,stroke:#333,stroke-width:2px
```

---

## 7. Sample Code Reference

### `config.py`
```python
import os
from dotenv import load_dotenv
load_dotenv()

SHOONYA_USER_ID = os.getenv("USER_ID")
SHOONYA_PASSWORD = os.getenv("PASSWORD")
SHOONYA_API_KEY = os.getenv("API_KEY")
SHOONYA_SECRET_KEY = os.getenv("SECRET_KEY")

SYMBOL = "NIFTY"
EXCHANGE = "NFO"
PRODUCT = "MIS"
MAX_POSITION = 1
STOP_LOSS_POINTS = 50
TARGET_POINTS = 100
```

### `shoonya_api.py` (simplified)
```python
import requests

class ShoonyaAPI:
    def __init__(self):
        self.session_token = None

    def login(self):
        """Authenticate with Shoonya and get session token."""
        # POST request to Shoonya login endpoint
        pass

    def place_order(self, symbol, qty, transaction_type, order_type, price):
        """Send buy/sell order to Shoonya."""
        pass

    def get_quotes(self, token):
        """Fetch Last Traded Price (LTP)."""
        pass

    def get_positions(self):
        """Fetch current open positions."""
        pass
```

### `main.py`
```python
from bot.api import ShoonyaAPI
from bot.strategy import Strategy
from bot.order_manager import OrderManager
from bot.websocket_listener import WebSocketListener

def main():
    api = ShoonyaAPI()
    api.login()

    ws = WebSocketListener(api)
    order_mgr = OrderManager(api)
    strategy = Strategy(order_mgr)

    ws.start(callback=strategy.on_tick)

if __name__ == "__main__":
    main()
```

---

## 8. Deployment Architecture (Production Example)

```mermaid
flowchart TB
    subgraph Cloud ["☁️ Cloud Server (VPS / AWS EC2)"]
        subgraph Bot ["Bot Container / Process"]
            B1[Python Bot Process<br/>systemd / Docker]
            B2[Trade Database<br/>PostgreSQL / SQLite]
            B3[Log Aggregation<br/>ELK / CloudWatch]
        end
    end

    B1 -->|REST + WebSocket| ShoonyaAPI[(Shoonya API Server)]
    B1 -->|Trade Logs| B2
    B1 -->|Metrics| B3

    subgraph Monitoring ["📊 Monitoring & Alerts"]
        M1[Telegram / Email<br/>Trade Alerts]
        M2[Dashboard<br/>Grafana / Custom UI]
    end

    B3 --> M1
    B3 --> M2

    style Cloud fill:#e1f5e1,stroke:#2e7d32,stroke-width:2px
    style Bot fill:#e3f2fd,stroke:#1565c0,stroke-width:2px
```

---

## 9. Next Steps to Customize for Your Repo

Your repository `omkar222kore/ShoonyaAPI_Code` is **private**, so I could not read your exact files. To generate a precise, code-accurate version of this document, please do one of the following:

1. **Make the repository public** temporarily
2. **Invite me as a collaborator** to the repository
3. **Paste the key files** here (e.g., `bot/main.py`, `bot/strategy.py`, `bot/shoonya_api.py`, folder listing)

Once shared, I will:
- Map your exact folder structure and file names
- Identify your custom classes, functions, and logic
- Draw accurate flowcharts specific to your bot logic
- Explain every file line-by-line

---

## 10. Summary Table

| Component | Responsibility | Key File |
|-----------|---------------|----------|
| Configuration | Credentials & risk params | `config.py`, `.env` |
| API Wrapper | REST communication with Shoonya | `shoonya_api.py` |
| WebSocket Listener | Real-time tick data | `websocket_listener.py` |
| Strategy | Buy/Sell signal generation | `strategy.py` |
| Order Manager | Place/modify/cancel orders | `order_manager.py` |
| Risk Manager | Capital protection & limits | `risk_manager.py` |
| Database | Trade history & P&L storage | `database.py` |
| Logger | Debugging & audit trail | `logger.py` |
| Entry Point | Orchestrates all modules | `main.py` |

---

*Document generated for `vishwajeetkore/opencode` repository. Based on standard Shoonya API (Finvasia) trading-bot architecture.*
