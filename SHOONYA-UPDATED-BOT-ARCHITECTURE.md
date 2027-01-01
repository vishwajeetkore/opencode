# Updated Bot (R8) — Full Architecture & Code Explanation

> **Source analyzed:** `https://github.com/vishwajeetkore/ShoonyaAPI_Code_Clone/tree/main/Updated_Bot`
> **Status:** Public repository; read directly via git clone. All module names, file names, class names, function names and logic below reflect the actual code in `Updated_Bot/`.
>
> **Push target:** `vishwajeetkore/opencode` → `docs/updated-bot-architecture/` + `SHOONYA-UPDATED-BOT-ARCHITECTURE.md`

---

## Table of contents

1. [Executive summary](#1-executive-summary)
2. [System context & high-level architecture](#2-system-context)
3. [Layered component architecture](#3-layered-components)
4. [Module-by-module code reference](#4-module-reference)
5. [Runtime flows](#5-runtime-flows)
6. [Strategy architecture — Short & PlusBuy Long](#6-strategy-architecture)
7. [Capital sizing & risk management](#7-capital-risk)
8. [Order execution & position lifecycle](#8-order-execution)
9. [Market data architecture — FYERS + Shoonya](#9-market-data)
10. [Authentication & live startup](#10-auth-startup)
11. [Concurrency, state & persistence](#11-concurrency-state)
12. [Dashboard & observability](#12-dashboard)
13. [Order webhook bridge & remote SL/TP listener](#13-webhook-bridge)
14. [End-of-day, recovery & failure handling](#14-eod-recovery)
15. [Deployment & launchers](#15-deployment)
16. [Data model](#16-data-model)
17. [Diagram inventory](#17-diagrams)
18. [Key design decisions & trade-offs](#18-design-decisions)

---

## 1. Executive summary

**Updated Bot (R8)** is a Windows-first, single-account intraday trading bot for Indian equities (NSE). It combines two data/broker providers:

| Role | Provider | Technology |
|---|---|---|
| **Execution / broker** | Shoonya (Finvasia Noren) | REST API over HTTPS (`trade.shoonya.com/NorenWClientWeb/`) |
| **Market data / history** | FYERS | REST history + quotes + WebSocket stream (`fyers_apiv3` SDK) |

The bot runs three strategy engines:

| Engine | Timeframe | Side | Scan window |
|---|---|---|---|
| Engine 1 (R8) | 5-minute | Short (SELL) | 09:25 – 09:55 |
| Engine 2 (D7 Final) | 15-minute | Short (SELL) | 10:00 – 12:00 |
| Engine 3 (D7 Final) | 15-minute | Long (BUY, "PlusBuy") | 12:15 – 14:30 |

Core design principles visible in the code:

- **Fail-closed:** position reconciliation, margin, and history availability must all succeed before new entries; failures halt entries while preserving exit capability.
- **Single-writer order path:** strategy → risk/capital → `enter_position` → `broker.place_order`. No module bypasses capital/margin checks.
- **Persist-before-send:** order intents and events are written to `state.json` before and after every broker call.
- **One WebSocket per session:** FYERS stream multiplexes LTP + in-memory candle building over a single socket.
- **Official candles for signals:** strategy signals are evaluated only on official FYERS 15-minute candles; WebSocket-built candles are used for LTP/exit monitoring only.
- **Event-driven monitor:** a 0.5-second P&L exit monitor tracks SL/TP/breakeven and EOD square-off.

---

## 2. System context & high-level architecture

[![Figure 1 — System context](docs/updated-bot-architecture/01-system-context.png)](docs/updated-bot-architecture/01-system-context.png)

*Figure 1 — System context. Source: [`docs/updated-bot-architecture/01-system-context.mmd`](docs/updated-bot-architecture/01-system-context.mmd).*

### How the pieces connect

1. **Trader / Operator** uses the Flask dashboard (port 5010) to start Paper/Live mode, edit capital, and stop the bot.
2. **`live_start.py`** is the launcher: it takes a file lock, checks for a duplicate running bot PID, refreshes Shoonya and FYERS tokens, runs preflight, then starts the bot, dashboard, and (optionally) the order webhook sender.
3. **`shoonya_scanner_bot.py` (`run()`)** is the orchestrator. It loads state, creates a `ShoonyaBroker`, captures the daily sizing balance, loads the symbol universe, connects the FYERS stream, reconciles live Shoonya positions, then enters a 0.5-second main loop that drives warm-up, pre-screens, scan slots, monitoring, and EOD square-off.
4. **`indicators.py`** is the strategy engine: it computes Bollinger Bands, RSI, ADX, VWAP, VSMA and evaluates Short / PlusBuy entry conditions.
5. **`fyers_data.py` / `fyers_stream.py`** supply market data: official history (REST), live quotes, NIFTY quote, and WebSocket LTP/in-memory candles.
6. **`broker.py` (`ShoonyaBroker`)** is the execution adapter: PlaceOrder, CancelOrder, OrderBook, PositionBook, Limits, GetQuotes, GetOrderMargin, wait_for_fill.
7. **`state.py`** persists everything: `state.json`, trades/scans/audit_bars CSVs, heartbeat, PID files, command file, capital settings.
8. **Order webhook bridge** (`order_webhook_sender.py` + `remote_sl_tp_listener.py`) forwards confirmed entries/exits to a remote listener and can execute remote SL/TP exits.

---

## 3. Layered component architecture

[![Figure 2 — Layered components](docs/updated-bot-architecture/02-layered-components.png)](docs/updated-bot-architecture/02-layered-components.png)

*Figure 2 — Layered component architecture. Source: [`docs/updated-bot-architecture/02-layered-components.mmd`](docs/updated-bot-architecture/02-layered-components.mmd).*

### Layer responsibilities

| Layer | Modules | Responsibility |
|---|---|---|
| **Presentation** | `dashboard.py` | Flask web UI: KPIs, P&L chart, open positions, closed trades, scan log, order events, logs, capital controls, Start Paper/Live/Stop buttons |
| **Control / Launch** | `live_start.py` | Startup lock, duplicate-PID guard, Shoonya/FYERS token refresh, preflight, spawn bot/dashboard/webhook sender |
| **Orchestrator** | `shoonya_scanner_bot.py` | Main loop, warm-up, pre-screen, scan slots, candidate evaluation, order entry, monitor thread, EOD |
| **Strategy** | `indicators.py` | Indicator computation + Short / PlusBuy entry condition evaluation (vectorized batch + scalar fallback) |
| **Market data** | `fyers_data.py`, `fyers_stream.py` | FYERS REST history/quotes and WebSocket LTP/candles; rate-limit token bucket |
| **Execution** | `broker.py` | Shoonya REST client: orders, positions, order book, limits, quotes, margin |
| **State & persist** | `state.py` | `state.json`, CSV logs, heartbeat, PID/command files, capital settings, token refresh helper |

---

## 4. Module-by-module code reference

### 4.1 `config.py` — central configuration & charge model

- Timezone: `IST = UTC+5:30`; `PAPER_TRADE` defaults from `SHOONYA_MODE` env (`paper` unless `live`).
- Credentials: reads `cred.yml` (Shoonya user/password/webhook) and `fyers_creds.json` (FYERS CLIENT_ID). Token files: `super_token.txt` (Shoonya), `token.txt` (FYERS).
- Primary capital config: loaded from `../Family_Bot/accounts/family.yml` section `primary:` (shared with Family_Bot); falls back to `state/capital.json`.
  - `sizing_mode`: `percent_margin` (80% rule) or `fixed`.
  - `use_percent` default 85%, `leverage` default 5x, `max_concurrent` default 4, `max_order_notional` default ₹10,00,000.
- Rate limits: `FYERS_MAX_REQ_PER_SEC = 4.6`, `FYERS_MAX_REQ_PER_MIN = 300`, `FYERS_WORKERS = 6`.
- Strategy parameters: `SL_PCT=0.014`, `TP_PCT=0.040`, `LONG_SL_PCT=0.014`, `LONG_TP_PCT=0.035`, `LONG_BE_TRIGGER_PCT=0.015`, `LONG_BE_LOCK_PCT=0.002`.
- Scan times: shorts `10:00–12:00` (15m), PlusBuy `12:15–14:30` (15m), 5m shorts `09:25–09:55`. EOD `15:05`, stop `15:10`.
- Charges (Shoonya equity-intraday): brokerage `min(₹5, 0.03% × leg value)` per leg, STT `0.025%` sell leg, exchange `0.00297%` both legs, SEBI `0.0001%`, stamp duty `0.003%` buy leg, GST `18%` on brokerage+exchange+SEBI. Implemented in `calculate_trade_charges()`.
- Paths: `DATA_DIR`, `STATE_DIR`, `TRADE_DIR`, `LOG_DIR`; daily log/trade/scan/audit file helpers.

### 4.2 `state.py` — persistence & process management

- **`state.json`**: daily bot state — `open_positions`, `order_events`, `traded_today`, `five_m_trades_today`, `completed_scans`, `completed_scans_5m`, `prescreen_incidents`, `halt_new_entries`, `nifty_last`, `paper`, `daily_available_balance`, `daily_balance_date/mode`. Atomic writes via temp-file + `os.replace`, guarded by `threading.RLock`.
- **CSV append helpers**: `append_trade` (trades CSV), `append_scan` (scans CSV), `append_audit_bars` (audit bars CSV), all with schema migration and file locks.
- **Trade fields**: Date, Time, Symbol, Side, TradingSymbol, Token, Qty, Entry_Time, Entry_Price, Exit_Time, Exit_Price, Exit_Reason, Exit_Order_ID, SL, TP, Gross_PnL, Charges, Est_Net_PnL, Order_ID, SL_Order_ID, SL_Order_Status, Mode.
- **Scan fields**: includes Nifty LTP/PrevClose/Pct, Evaluated, Bar_Timestamp, Ready_Pct, Stale_Count, Raw_Matches, Matched, Reject_Summary, Details, Condition_Audit, Action, Reason, Mode, Indicator_Symbol, and 8 indicator audit values (`i2_Low`, `i2_High`, `i2_UBB`, `i2_LBB`, `i1_Close`, `i1_UBB`, `i1_LBB`, `i1_VWAP`, `i1_RSI`, `i1_ADX`).
- **Capital settings**: `read_capital_settings()` prefers `family.yml` `primary:`; falls back to legacy `capital.json`. `write_capital_settings()` updates `family.yml` in place preserving comments (used by dashboard capital edits).
- **Token refresh**: `refresh_token()` runs `login_shoonya.py --headless --timeout 90 --save super_token.txt` (Selenium Chrome headless) and records `login.json` (status, duration, message).
- **PID management**: `write_pid`/`read_pid`/`clear_pid`/`pid_is_active` (Windows via `kernel32.OpenProcess`/`GetExitCodeProcess`; Linux via `/proc/PID/cmdline` and `os.kill(pid,0)`); `pid_matches_script` verifies a running PID belongs to a given script name (Windows via PowerShell `Win32_Process`; Linux via `/proc/PID/cmdline`).
- **Heartbeat/command**: `write_heartbeat`, `write_command`/`read_command`/`clear_command` (command values: `stop`).

### 4.3 `broker.py` — `ShoonyaBroker` (Shoonya REST adapter)

- Base URL: `https://trade.shoonya.com/NorenWClientWeb/`; form payload `jData=<JSON>&jKey=<token>`; `urllib.request` client with `User-Agent` header.
- `get_quote(exchange, token)` → `GetQuotes` endpoint; returns LTP dict or `None`.
- `get_quotes_batch(symbols)` → delegates to `fyers_data.get_quotes_batch`.
- `get_time_price_series(...)` → `TPSeries` endpoint (official history).
- `place_order(tsym, qty, side, remarks, price_type, price, trigger_price, product, validity)` → `PlaceOrder`. Paper mode returns a fake `PAPER_<ts>_<seq>` id. Live mode requires `stat == "Ok"` and extracts `norenordno`/`orderid`/`result`.
- `cancel_order(order_id)` → `CancelOrder`; treats "already cancelled"/"order not found" as success.
- `get_order_status(order_id)` → scans `OrderBook`.
- `get_order_book()` → `OrderBook`; normalizes list/dict responses.
- `get_positions()` → `PositionBook` with strict validation (`_validated_position_rows`). Treats Shoonya's `Error Occurred : 5 "no data"` as empty position book; other failures raise.
- `get_limits()` → `Limits`; `available_margin()` scans nested dicts for margin/cash keys.
- `get_order_margin(...)` → `GetOrderMargin`; `effective_leverage()` computes implied leverage from a 10-share sample (used for dynamic margin sizing in LIVE).
- `wait_for_fill(order_id, timeout)` → polls OrderBook until `COMPLETE`/`FILLED` or `REJECTED`/`CANCELED`/timeout.
- `position_qty(tsym)` → net quantity from PositionBook (used by remote SL/TP listener).

### 4.4 `fyers_data.py` — FYERS REST market data client

- Uses `fyers_apiv3.fyersModel.FyersModel` (`is_async=False`), one client per thread (`_THREAD_LOCAL`), keyed by `(token_path, client_id, token)`.
- Token handling: reads `token.txt`; if it contains `:`, takes the part after colon; otherwise tries to base64-decode the JWT payload to extract `app_id` (appended `-100` if no hyphen).
- **Rate limiting** (`_pace`): token-bucket style. Enforces `FYERS_MAX_REQ_PER_SEC` (4.6/s), `FYERS_MAX_REQ_PER_MIN` (300/min), and `FYERS_MIN_REQ_INTERVAL`. On a rate-limit response (code -360/-429/429 or "rate limit" text), cools down `FYERS_RATE_LIMIT_COOLDOWN_SEC` (2s) via `_RATE_LIMIT_UNTIL`; concurrent responses during cooldown are suppressed and counted.
- `get_quotes_batch(symbols)` → batched `/quotes` (chunks of 50) returning `{symbol: {lp, c}}`.
- `get_nifty_quote()` → `{lp, c}` for `NSE:NIFTY50-INDEX`.
- `get_symbol_quote(symbol)` → single-symbol quote.
- `fetch_fyers_bars(symbol, days_back, range_from, range_to, resolution)` → `_fetch_fyers_bars` → `/history` with `date_format=1`, `cont_flag=1`; normalizes epoch ms/s to IST timestamps; filters 09:15–15:25; dedupes.
- `fetch_fyers_15m / fetch_fyers_5m / fetch_fyers_index_15m` convenience wrappers.
- `refresh_fyers_cache(universe, days_back, only_symbols, max_workers, range_from/to, progress_callback, priority, resolution)` → ThreadPoolExecutor batch history fetch. Supports `priority` (background window via `_HISTORY_PRIORITY_CONDITION` so high-priority scans jump the queue) and `wave_size` (0 = continuous single pool, eliminating wave-join barriers). Returns `{normalized_symbol: DataFrame}`.
- Index candle fetch `fetch_fyers_index_15m_candle(bar_timestamp)` validates 15-minute alignment and returns the single candle's close.

### 4.5 `fyers_stream.py` — FYERS WebSocket stream

- Uses `fyers_apiv3.FyersWebsocket.data_ws.FyersDataSocket` with `access_token="<client_id>:<token>"`, `litemode=False`, `reconnect=True`, `reconnect_retry=50`.
- Connect frame handled by `on_connect` → subscribes to all universe symbols (`data_type="SymbolUpdate", channel=11`).
- `on_message` handles `sub` acks, `sf` (symbol feed/tick) via `_handle_tick`; ignores `cn`/`unsub`/`ful`/`pull`.
- `_handle_tick`: parses `ltp`, previous close, cumulative volume; builds in-memory 15-minute (or 5-minute) buckets via `_bar_time`; tracks open/high/low/close/volume per symbol; finalizes completed buckets via `_finalize` into `_BARS` and `_PENDING`. Keeps last 500 bars / 100 pending per symbol. NIFTY index ticks update `_LTP`/`_PREVIOUS_CLOSE` but are not bucketed.
- `_bar_flush_loop` (daemon): pre-rolls completed bars at `boundary + 0.5s` after each bar boundary.
- `get_ltp(symbol, max_age_sec)` → RAM LTP with age check. `get_nifty_quote(max_age_sec)` → RAM NIFTY quote.
- `consume(bar_timestamp)` → drains `_PENDING` for a specific bar timestamp (used to merge stream-built bars into the scan cache).
- `is_active()` → `_STARTED and _CONNECTED and bool(_SYMBOLS_SEEN)`.

### 4.6 `indicators.py` — strategy engine

- `compute_features(df)` → `_valid_ohlcv_frame` + Bollinger Bands (20 SMA ± 2×std), Wilder-seeded RSI(14), Wilder-seeded ADX(14), session VWAP, 21-bar VSMA. Returns NaN if <80 bars or <2 dates.
- `compute_features_batch(frames, bar_timestamp, include_oscillators)` → vectorized grouped computation across all symbols (rolling mean/std, grouped Wilder RSI/ADX, session VWAP/VSMA). Supports a fast "tail-20" path when `_r8_tail20_ready` attr is set (used by i2 pre-screen to preserve identical last-20 BB values).
- `entry_status(df, ...)` → scalar Short entry status: `INSUFFICIENT_HISTORY` / `MISSING_INDICATORS` / `INDICATOR_NA` / one of 11 fail labels / `PASS`.
- **Short entry conditions** (`_entry_conditions`): `PREV_LOW_BB` (prev Low ≥ prev UBB×0.9994), `PREV_HIGH_BB` (prev High ≥ prev UBB), `RSI_MIN` (≥60), `CLOSE_BELOW_BB`, `PRICE_MIN_80`, `PRICE_MAX_4250`, `RED_CANDLE` (close ≤ open), `CLOSE_NEAR_VWAP` (≤ VWAP×1.0005), `ADX_MIN` (≥22), `VOLUME_VSMA` (≥ VSMA×0.98), `TURNOVER_MIN` (≥ setup turnover), plus optional `DAY_CHG_MIN`.
- **Long (PlusBuy) entry conditions** (`_long_entry_conditions`): `PREV_LOW_LBB` (prev Low ≤ prev LBB), morning `PREV_HIGH_LBB` (≤ LBB×1.0006), `RSI_LONG` (≤40 morning / ≤42 afternoon), `CLOSE_ABOVE_LBB`, `PRICE_MIN_80`, `PRICE_MAX_4250`, `GREEN_CANDLE`, `CLOSE_ABOVE_VWAP` (≥ VWAP×0.9995), `ADX_22`, `VOLUME_VSMA`, `TURNOVER_MIN`, and morning `PLUSBUY_TRIGGER` (stock drop ≤−2.5% OR intra drop ≤−2.5% OR NIFTY > +0.50%).
- Batch variants: `entry_status_batch`, `five_m_entry_status_batch`, `long_entry_status_batch` (vectorized over `(current, previous)` pairs).
- `session_reference_prices(frame, target_date)` → prior-session close and today's open.
- `bar_turnover(bar)` → Close × Volume (float multiplication to avoid int32 overflow); `min_setup_turnover()` → config `MIN_SETUP_TURNOVER` (₹1 Cr legacy; ₹2 Cr short / ₹1.5 cr PlusBuy per engine overrides).

### 4.7 `shoonya_scanner_bot.py` — main bot engine (~4,340 lines)

This is the largest module. Key functions:

- **`run()`** — entry point. Parses `--paper/--live`, reads & applies capital settings, loads state, writes PID, clears command, constructs `ShoonyaBroker`, initializes daily sizing balance (80% rule), loads universe, starts FYERS stream, reconciles positions (fail-closed), starts the 0.5s monitor thread, then the main loop:
  - Handles `stop` command.
  - EOD: at `15:05` triggers `_run_eod_cycle`; waits for flat or `15:10` stop.
  - Warm-up at `09:05`: `start_official_warmup` (14-day history, 15m + optional 5m).
  - Pre-screen scheduling: starts `start_i2_prescreen` for due 5m and 15m slots in their pre-screen windows.
  - NIFTY quote prefetch for due slots.
  - Dispatches due scan slots: `run_scan` for 5m then 15m; on crash, re-raises (triggers emergency square-off in `finally`).
  - Marks slots completed, saves state, writes heartbeat every loop.
  - `finally`: stops monitor, emergency square-off on fatal error, stops FYERS stream, writes final heartbeat, clears PID.
- **Warm-up**: `start_official_warmup` / `_populate_official_history_cache` fetches 14-day history for the universe; `_ensure_official_history` backfills missing symbols on demand; unready symbols are tracked in `_UNREADY_BACKFILL_BY_KEY` and skipped after incidents.
- **Pre-screen**: `start_i2_prescreen` runs `build_i2_prescreen` in a daemon thread per scan slot. `build_i2_prescreen` ensures history, skips out-of-warmup-band symbols (price outside [₹72, ₹4675]), merges warmup + today's official i2 bars (`_merge_official_tail`, tail-20 optimized), evaluates `Low ≥ UBB×0.9994 AND High ≥ UBB AND price in [80,4250]`, returns matched shorts + optional longs. Incidents (unavailable symbols) are recorded; after `PRESCREEN_INCIDENT_HALT_COUNT=10`, `halt_new_entries=True` for the day.
- **Scan**: `run_scan(scan_hm, ...)` — waits for pre-screen result (`_wait_for_prescreen`), validates i2 timestamp match, runs NIFTY gate (`nifty_gate`), fetches i1 official history concurrently with NIFTY gate (ThreadPoolExecutor, max_workers=2), then `_process_side_orders`:
  - SELL first (shorts), then BUY (PlusBuy) reusing fetched frames.
  - Candidate evaluation via `evaluate_candidates` / `evaluate_five_m_candidates` / `evaluate_long_candidates` → `entry_status_batch`.
  - Crowd filter: `MAX_SIGNALS_PER_TS=2`; shorts allow `SHORT_ALLOW_CROWD_BAR` (take top 2 by `-DayChg × ln(1+Turn/1Cr)^0.70`); longs/others skip if >2.
  - Audit bars (`candidate_bar_audit_rows`) written to `audit_bars CSV` before entries — a failure blocks new entries (fail-closed).
  - Margin check: `broker.available_margin()` once per scan; 80% rule requires positive margin.
  - Per candidate: skip if 5m daily cap hit / already open / already traded / EOD active / slots full; fetch entry LTP (`_entry_ltp`: FYERS stream LTP or Shoonya quote fallback); `enter_position(...)`.
- **Entry**: `enter_position(...)` — capital sizing (80% rule: `daily_balance × allocation_ratio / active_slots × leverage`; fixed: `CAPITAL_PER_TRADE / slots × leverage`); dynamic leverage via `broker.effective_leverage()` (GetOrderMargin) when `DYNAMIC_MARGIN_SIZING_ENABLED`; `MAX_ORDER_NOTIONAL` cap; `qty = order_notional // ltp`; `ShoonyaBroker.place_order` (MKT); `wait_for_fill`; builds position dict with SL/TP/EOD; saves state; records order event.
- **Monitor**: `monitor_worker` (0.5s loop) → `square_off_engine_due` (5m EOD 14:30) + `monitor_positions` (SL/TP/breakeven per position using `monitor_ltp`: FYERS stream LTP or batched Shoonya quote; breakeven trigger at +1.5% locks SL to entry+0.2%). On SL/TP hit → `close_position`.
- **Exit**: `close_position(broker, bot_state, symbol, reason, fallback_price)` — claims position (`claim_position` sets `closing=True`), submits market exit via `broker.place_order(..., price_type="MKT")`, `wait_for_fill`, handles partial fills, records order event + `record_exit` (appends trade CSV with gross PnL, charges, net PnL), saves state.
- **EOD**: `square_off_all` (all positions at 15:05, stop at 15:10), `_run_eod_cycle` / `_emergency_square_off` (on fatal crash), `eod_control` (lock + done event + started/failed flags).
- **Reconciliation**: `reconcile_positions(broker, universe, bot_state)` — reads PositionBook, validates `netqty`/`netavgprc`, rejects positions outside the universe or with invalid avg price (fail-closed), rebuilds `open_positions` with default SL/TP, marks `traded_today`.

### 4.8 `live_start.py` — LIVE startup orchestrator

- `startup_lock()` → file lock on `state/live_start.lock` (`msvcrt.locking` Windows / `fcntl.flock` Linux).
- `start_live(ensure_dashboard=False)`:
  1. `_ensure_no_bot_running()` — PID check for `shoonya_scanner_bot.py`.
  2. `_order_webhook_config()` — validates `webhook_url` + `webhook_token` (both required if either set).
  3. `state.refresh_token()` — Shoonya login via Selenium (`login_shoonya.py`).
  4. `_refresh_fyers_token()` — `fyers_auto_login.py` (3 attempts).
  5. `_run_preflight()` — `preflight_live.py`.
  6. Optional `_start_dashboard_if_needed()` — `dashboard.py` on port 5010 (PID + respond check, won't kill unverified port owners).
  7. `_start_bot()` — `shoonya_scanner_bot.py --live`, waits for PID file.
  8. `_start_order_webhook_sender()` — `order_webhook_sender.py --exit-when-bot-stops`; on failure, stops the bot (`_stop_bot_after_failed_webhook_start`) and aborts (fail-closed).
- Fail-fast: any failure raises `RuntimeError` and the bot is NOT started.

### 4.9 `preflight_live.py` — live readiness check

Validates: capital settings (fixed_capital > 0, allocation_ratio 0–1, leverage > 0, max_concurrent ≥ 1, `primary.mode != paper`), `USER_ID` set, `FYERS_CLIENT_ID` set, Shoonya token valid (`GetQuotes` NIFTY token), Shoonya `available_margin() > 0`, FYERS token valid (`get_nifty_quote`), positions & order book accessible. Prints `LIVE_PREFLIGHT_OK` or `LIVE_PREFLIGHT_FAIL <reason>` and exits accordingly.

### 4.10 `dashboard.py` — Flask web dashboard (port 5010)

- `restrict_lan_dashboard_access`: loopback clients get full control; LAN clients only `/pnl`, `/api/pnl`, `/pnl/manifest.webmanifest`, `/pnl/icon.svg` (read-only P&L). 403 otherwise.
- `read_heartbeat()`: reads `heartbeat.json`, computes `heartbeat_age_sec`, health (`HEALTHY`/`STALE`/`OFFLINE`), validates bot PID matches.
- `_sanitize_log_line`: redacts bearer tokens, passwords, secrets, long tokens from logs.
- Routes: `/` (full SPA dashboard), `/api/pnl`, `/api/capital` (POST, updates `family.yml` primary.fixed_capital), `/api/pnl_history`, plus scan/log/order tables.
- P&L computation: `_closed_pnl_trade` / `_open_pnl_trade` using `config.calculate_trade_charges` / `estimate_charge_breakdown`; SL/TP target PnL; breakeven; move %. Open trades use `last_ltp` with freshness (`LTP_MAX_AGE_SEC=5s`).
- Frontend: single HTML + JS (CanvasJS chart), KPI cards (net P&L, NIFTY with gate meter, scan window slot dots, positions), open positions cards/table, closed trades table, scan log table, order events table, logs pane, slot dots for all configured scan slots, capital presets (1.1L / 3.4L / 9.07L), Start Paper / Start Live / Stop buttons.

### 4.11 `order_webhook_sender.py` — remote entry/exit webhook bridge

- `validate_webhook_destination(url, token)`: token ≥32 ASCII chars; URL absolute http(s); no credentials/fragment; non-loopback requires HTTPS.
- `webhook_endpoints(url)` → `/order-filled`, `/order-exit`.
- `run_once(...)`: reads `state.json`; if not paper and test time due → sends `TEST` to `/order-filled` (deduped per day). Sends completed entries (events with stage=ENTRY, status=COMPLETE, matched to open_positions) to `/order-filled`; sends completed exits (from today's trades CSV, Mode=LIVE, non-reconciled order id, with exit reason) to `/order-exit`. Deduped via `state/order_webhook_sent.json` (entries/exits/tests sets). Never sends PAPER trades.
- `main()` loop: polls every `ORDER_WHOOK_POLL_INTERVAL` (1s), retries test daily at 09:05, `--exit-when-bot-stops` does a final flush then exits. Writes/clears `order_webhook_sender.pid`.
- Logging: `logs/order_webhook_YYYY-MM-DD.log`.

### 4.12 `remote_sl_tp_listener.py` — remote SL/TP monitor & exit executor

- HTTP server (`ThreadingHTTPServer`) on `127.0.0.1:5001` (configurable), optional TLS (`--certfile`/`--keyfile` required for non-loopback).
- `validate_payload`: requires `signal_id, symbol, tsym, token, qty, entry_price, sl_price, tp_price`; qty integer > 0; prices > 0.
- `RemoteMonitor.accept(payload)`: dedupes against `state/remote_webhook_processed.json` (`signals` map: status monitoring/complete/manual_review). On accept, spawns a daemon thread `_monitor`.
- `_monitor`: reads remote position qty via `broker.position_qty(tsym)`; requires a short position `>= qty` (else `manual_review`). Polls LTP (`broker.get_quote`) every `poll_interval` (0.5s); on `ltp >= sl_price` → `SL_HIT`, or `ltp <= tp_price` → `TP_HIT`; places market BUY exit (`remarks="REMOTE_<reason>"`), `wait_for_fill`; if fill uncertain → `manual_review` with NO automatic retry (fail-closed, avoids duplicate BUYs); if complete → `complete`.
- `make_handler(token, monitor)`: POST `/order-filled`, HMAC token compare (`X-Webhook-Token`), 401/400/200/409 responses.

---

## 5. Runtime flows

### 5.1 Live startup & authentication

[![Figure 3 — Live startup & auth](docs/updated-bot-architecture/03-live-startup.png)](docs/updated-bot-architecture/03-live-startup.png)

*Figure 3 — Live startup sequence. Source: [`docs/updated-bot-architecture/03-live-startup.mmd`](docs/updated-bot-architecture/03-live-startup.mmd).*

Sequence: file lock → no-duplicate-PID → webhook config validation → Shoonya token refresh (Selenium headless → `super_token.txt`) → FYERS token refresh (`fyers_auto_login.py` → `token.txt`) → preflight (capital, margin, Shoonya token, FYERS token, positions, orders) → optional dashboard → bot boot (load state, apply capital, broker, daily sizing balance, universe, stream, reconcile, monitor) → main loop → optional webhook sender.

### 5.2 Strategy → order data flow

[![Figure 5 — Data flow](docs/updated-bot-architecture/05-data-flow.png)](docs/updated-bot-architecture/05-data-flow.png)

*Figure 5 — Data flow from market data through strategy to order execution and durable state. Source: [`docs/updated-bot-architecture/05-data-flow.mmd`](docs/updated-bot-architecture/05-data-flow.mmd).*

### 5.3 Strategy decision flow (Short & PlusBuy)

[![Figure 4 — Strategy decision](docs/updated-bot-architecture/04-strategy-decision.png)](docs/updated-bot-architecture/04-strategy-decision.png)

*Figure 4 — Per-scan-slot decision flow: pre-screen → NIFTY gate → candidate evaluation → capital/margin → entry → monitor → SL/TP/BE → exit → EOD. Source: [`docs/updated-bot-architecture/04-strategy-decision.mmd`](docs/updated-bot-architecture/04-strategy-decision.mmd).*

### 5.4 End-of-day & recovery

[![Figure 8 — EOD & recovery](docs/updated-bot-architecture/08-eod-recovery.png)](docs/updated-bot-architecture/08-eod-recovery.png)

*Figure 8 — EOD square-off and crash recovery. Source: [`docs/updated-bot-architecture/08-eod-recovery.mmd`](docs/updated-bot-architecture/08-eod-recovery.mmd).*

---

## 6. Strategy architecture — Short & PlusBuy Long

The bot runs two distinct setups on official FYERS 15-minute candles.

### 6.1 Short (SELL) — Engine 1 (5m) & Engine 2 (15m)

**Trigger bar:** `i2` = the 15-minute (or 5-minute) bar immediately before the scan's `i1` bar. Pre-screen runs ~14 minutes before each scan slot.

**i2 pre-screen filter** (applied to the whole universe):
1. `Low[i2] ≥ UBB[i2] × 0.9994` — previous bar's low at or just above upper Bollinger Band
2. `High[i2] ≥ UBB[i2]` — previous bar's high touches/exceeds UBB
3. Price in [₹80, ₹4250]
4. Optional band skip: prior-session close outside [₹72, ₹4675] (±10% buffer) → skipped

**Entry conditions** (evaluated on `i1` = the scan's 15-minute bar, all 11 must pass):
| # | Condition |
|---|---|
| 1 | `PREV_LOW_BB`: `Low[i1-1] ≥ UBB[i1-1] × 0.9994` |
| 2 | `PREV_HIGH_BB`: `High[i1-1] ≥ UBB[i1-1]` |
| 3 | `RSI_MIN`: `RSI[i1] ≥ 60` (5m: ≥65) |
| 4 | `CLOSE_BELOW_BB`: `Close[i1] ≤ UBB[i1]` |
| 5 | `PRICE_MIN_80`: `Close[i1] ≥ 80` |
| 6 | `PRICE_MAX_4250`: `Close[i1] ≤ 4250` |
| 7 | `RED_CANDLE`: `Close[i1] ≤ Open[i1]` |
| 8 | `CLOSE_NEAR_VWAP`: `Close[i1] ≤ VWAP[i1] × 1.0005` |
| 9 | `ADX_MIN`: `ADX[i1] ≥ 22` (5m: ≥25) |
| 10 | `VOLUME_VSMA`: `Volume[i1] ≥ VSMA[i1] × 0.98` |
| 11 | `TURNOVER_MIN`: `Close × Volume ≥ setup turnover` (5m: ₹3 Cr; 15m short: ₹2 Cr) |
| 12 (short only) | `DAY_CHG_MIN`: intraday % change ≥ 1.5% (5m) / ≥1.0% (15m) vs prior-session close |

**Ranking:** shorts sorted by `-DayChg × ln(1 + Turnover/1Cr)^0.70` (top 2 taken per slot when crowded).

**NIFTY gate (shorts only):** compares the official `i1` 15-minute NIFTY candle close vs previous-session close; if NIFTY change > +0.55% (5m: +0.50%), the short scan is blocked.

**SL/TP:** SL = entry × (1 + SL_PCT), TP = entry × (1 − TP_PCT). 5m engine: SL 1.2%, TP 3.2%, max 2 trades/day, EOD 14:30. 15m short: SL 1.4%, TP 4.0%.

### 6.2 PlusBuy Long (BUY) — Engine 3 (15m)

**Trigger bar:** `i1` = the scan's 15-minute bar (afternoon slots 12:15–14:30).

**Entry conditions** (all must pass):
| # | Condition |
|---|---|
| 1 | `PREV_LOW_LBB`: `Low[i1-1] ≤ LBB[i1-1]` |
| 2 (morning) | `PREV_HIGH_LBB`: `High[i1-1] ≤ LBB[i1-1] × 1.0006` |
| 3 | `RSI_LONG`: `RSI[i1] ≤ 40` (morning) / `≤ 42` (afternoon) |
| 4 | `CLOSE_ABOVE_LBB`: `Close[i1] ≥ LBB[i1]` |
| 5 | `PRICE_MIN_80` / `PRICE_MAX_4250` |
| 6 | `GREEN_CANDLE`: `Close[i1] ≥ Open[i1]` |
| 7 | `CLOSE_ABOVE_VWAP`: `Close[i1] ≥ VWAP[i1] × 0.9995` |
| 8 | `ADX_22`: `ADX[i1] ≥ 22` |
| 9 | `VOLUME_VSMA`: `Volume[i1] ≥ VSMA[i1] × 0.98` |
| 10 | `TURNOVER_MIN`: `Close × Volume ≥ ₹1.5 Cr` (PlusBuy) |
| 11 (morning) | `PLUSBUY_TRIGGER`: stock drop ≤ −2.5% vs prior close OR intra drop ≤ −2.5% vs session open OR NIFTY > +0.50% |

**SL/TP:** SL = entry × (1 − LONG_SL_PCT=1.4%), TP = entry × (1 + LONG_TP_PCT=3.5%). Breakeven: at +1.5% move, lock SL to entry + 0.2%.

### 6.3 Indicator computation

- Bollinger Bands: 20-period SMA ± 2× population stddev.
- RSI: Wilder's smoothed, seeded with the first 14-bar average gain/loss.
- ADX: Wilder's smoothed TR/+DI/−DI → DX → ADX.
- VWAP: cumulative turnover / cumulative volume, reset per session day.
- VSMA: 21-period volume SMA.
- All computed vectorized per symbol in `compute_features_batch`, with scalar fallback in `entry_status`.

---

## 7. Capital sizing & risk management

### 7.1 Sizing modes

**`percent_margin` (80% rule, default):**
1. Snapshot Shoonya `available_margin()` once per trading day (PAPER uses configured capital).
2. `capital_budget = margin × allocation_ratio` (default 85%, 15% cushion).
3. `margin_per_trade = capital_budget / active_slots` (default 4 slots).
4. `order_notional = margin_per_trade × leverage` (default 5x).
5. Capped by `MAX_ORDER_NOTIONAL` (₹10,00,000).
6. `qty = order_notional // entry_ltp`.

**`fixed`:** `margin_per_trade = fixed_capital / active_slots`; same leverage/cap/qty formula. No live margin fetch.

**Dynamic leverage (LIVE only):** if `DYNAMIC_MARGIN_SIZING_ENABLED`, queries `GetOrderMargin` for a 10-share sample; if implied leverage < `MIN_EFFECTIVE_LEVERAGE` (2.0) → skip order (`LOW_MARGIN_LEVERAGE`); else cap effective leverage at the queried value and reduce notional accordingly.

**Expanded slots:** if `USE_80_PERCENT_RULE`, `FOURTH_SLOT_CAPITAL_THRESHOLD > 0`, and daily balance ≥ threshold, `max_concurrent` expands to `EXPANDED_MAX_CONCURRENT` (4).

### 7.2 Risk checks (in `enter_position` and `run_scan`)

- EOD cutoff active → reject.
- Invalid LTP → reject.
- Daily balance unavailable (80% rule, LIVE) → reject.
- 5m daily cap reached (`FIVE_M_MAX_DAILY_TRADES=2`) → reject.
- Symbol already open / already traded today → reject.
- Open positions ≥ `slot_limit` → reject.
- Insufficient available margin vs `qty × price / effective_leverage` → reject.
- Halt flag (`halt_new_entries` after 10 pre-screen incidents) → stop scanning.

### 7.3 Kill switches & halts

- `halt_new_entries`: set when pre-screen incidents ≥ 10; blocks new entries but monitor/EOD keep running.
- `_EOD_ACTIVE`: set during EOD square-off; blocks new entries.
- Emergency square-off on fatal crash.

---

## 8. Order execution & position lifecycle

### 8.1 Order lifecycle

```
enter_position
   → capital/margin checks
   → ShoonyaBroker.place_order (MKT, remarks="BB_BLAST_SHORT"/"BB_PLUSBUY_LONG"/"BB_5M_SHORT")
   → wait_for_fill (poll OrderBook, 0.25s, up to 8s)
   → if COMPLETE/FILLED: store position {sl, tp, eod_time, order_id, ...} in state.json open_positions
   → else: record "entry fill not complete", no position
```

### 8.2 Position monitoring (0.5s loop)

For each open position:
- Fetch LTP (FYERS stream RAM LTP preferred; Shoonya `GetQuotes` fallback with 1s timeout; batched quote cache).
- Compute unrealized PnL + charges (`_compute_side_pnl`).
- **Breakeven (longs only):** if not triggered and `(ltp − entry)/entry ≥ 1.5%`, raise SL to `entry × 1.002` (0.2% lock), mark `be_triggered`.
- **SL hit:** `ltp ≥ sl_price` (short) or `ltp ≤ sl_price` (long) → reason `SL_HIT`.
- **TP hit:** `ltp ≤ tp_price` (short) or `ltp ≥ tp_price` (long) → reason `TP_HIT`.
- On hit → `close_position(...)`: market exit order, `wait_for_fill`, record trade, remove position.

### 8.3 Position reconciliation (startup, LIVE only)

`reconcile_positions` reads Shoonya `PositionBook`:
- `Error Occurred : 5 "no data"` → empty book (no open positions).
- Any other failure → retry once; if still fails → **refuse to start** (fail-closed, saves state for review).
- Each open position: `netqty` (sign = side), `netavgprc` (entry price). Invalid `netqty`/`netavgprc` or symbol outside universe → refuse startup.
- Rebuilds `open_positions` with default SL/TP; preserves saved SL/TP if side & qty match.

---

## 9. Market data architecture — FYERS + Shoonya

### 9.1 FYERS (market data — primary for signals)

- **History:** 14-day official 15-minute (and optional 5-minute) candles via `/history`, warmed up at 09:05, refreshed per scan slot. Rate-limited (4.6/s, 300/min).
- **Quotes:** `/quotes` for LTP + previous close (NIFTY gate + entry LTP fallback), batched in chunks of 50.
- **WebSocket:** `FyersDataSocket` for real-time LTP and in-memory candle building. Used for entry sizing LTP and the 0.5s exit monitor. **Not** used for signal evaluation (official candles only).
- **NIFTY gate:** official `i1` 15-minute close vs previous-session close (from `/quotes`), not WebSocket LTP.

### 9.2 Shoonya (execution — primary for orders)

- `GetQuotes` (LTP fallback), `TPSeries` (history fallback), `PlaceOrder`, `CancelOrder`, `OrderBook`, `PositionBook`, `Limits`, `GetOrderMargin`.
- All calls via `jData/jKey` form posts; `stat` parsed (HTTP 200 can still mean rejection).
- Rate limit: ~10 orders/sec (broker-enforced); client paces via config.

### 9.3 Symbol universe

- Preferred: `data/universe.json` (single verified symbol/token/tsym list shared by FYERS history and Shoonya orders), built by `build_universe_json.py` (fetches every Excel symbol, retries missing, keeps only symbols returning FYERS history).
- Fallback: `data/NSE_symbols_filtered.xlsx` (+ `data/nse_equity_master.xlsx` for the 82 missing stocks listed in `MISSING_82_STOCKS`).
- A malformed or duplicate universe JSON **fails startup** rather than silently switching sources.

---

## 10. Authentication & live startup

- **Shoonya:** `login_shoonya.py` driven by Selenium Chrome (headless), saves `super_token.txt`. `state.refresh_token()` wraps it and records `login.json`. Used at every live start.
- **FYERS:** `fyers_auto_login.py` refreshes `token.txt` (3 attempts). Token may be `CLIENT_ID:TOKEN` or a JWT (app_id extracted from payload).
- **Preflight** (`preflight_live.py`): gate that must pass before any live order path is enabled — validates capital, margin, both tokens, Shoonya quote, positions, order book.
- **Live start** (`live_start.py`): serialized with a file lock; duplicate-PID guard; fail-closed if the webhook sender cannot start.

---

## 11. Concurrency, state & persistence

- **Main loop:** single thread, 0.5s sleep; drives scan slots, warm-up, pre-screen triggers, NIFTY prefetches, EOD.
- **Pre-screen threads:** one daemon thread per due scan slot (`start_i2_prescreen`); results stored in `PRESCREEN_RESULTS` / `PRESCREEN_RESULTS_5M` with `PRESCREEN_IN_FLIGHT` guards.
- **Monitor thread:** `start_monitor_thread` → `monitor_worker` (0.5s) for SL/TP/BE/EOD.
- **FYERS history fetch:** `ThreadPoolExecutor` (6 workers) in `refresh_fyers_cache`; priority scans jump a background window (`_HISTORY_PRIORITY_CONDITION`).
- **Scan history fetch:** `run_scan` uses a 2-worker pool to fetch NIFTY quote and stock i1 history concurrently.
- **State:** `state.json` is the source of truth for open positions and order events; written atomically (temp + `os.replace`) under `threading.RLock`. Appends to trades/scans/audit CSVs with schema migration.
- **Persistence before side effects:** order intent saved to state before `place_order`; trade recorded after fill.

---

## 12. Dashboard & observability

- **Flask app** (`dashboard.py`) on port 5010, bound to `0.0.0.0`.
- **Access control:** loopback = full control (Start/Stop/capital); LAN = read-only `/pnl` and manifest/icon only (403 for everything else). Firewall rule for port 5010 (private subnet) documented but not applied automatically.
- **KPIs:** today net P&L (realized + open unrealized), NIFTY LTP with gate meter (≤+0.60%), scan window + slot dots (TRADED green / SKIPPED amber / next blue), positions (N/4), login status, last scan/action.
- **Tables:** open positions (cards + table), closed trades, scan log, order events, logs (sanitized/redacted).
- **Chart:** CanvasJS net P&L curve (total / realized / open series), 10:00–15:00 session axis, up to 5 hours of samples, resets on reload.
- **Capital controls:** input + presets (1.1L / 3.4L / 9.07L); writes to `family.yml` `primary.fixed_capital` preserving comments.
- **Logs:** date-stamped `logs/bot_live_YYYY-MM-DD.log`, `logs/live_start_*.log`, dashboard logs, webhook logs; raw FYERS candle payloads are NOT logged.

---

## 13. Order webhook bridge & remote SL/TP listener

Started only with LIVE when `webhook_url` + `webhook_token` are configured.

- **`order_webhook_sender.py`** (runs with the bot, exits when bot stops): polls `state.json` + trades CSV, sends:
  - `TEST` to `/order-filled` once daily at/after 09:05 (LIVE only, deduped per day).
  - Completed entries (`ENTRY`/`COMPLETE` matched to open positions) to `/order-filled`.
  - Completed exits (from trades CSV, Mode=LIVE) to `/order-exit`.
  - Deduped via `state/order_webhook_sent.json`; never sends PAPER trades; retries failed posts.
- **`remote_sl_tp_listener.py`** (separate HTTP server, 127.0.0.1:5001, optional TLS): receives `/order-filled` webhooks (HMAC token auth), validates payload, then monitors the remote short position via Shoonya `GetQuotes`; on SL/TP hit, places a market BUY exit (`REMOTE_SL_HIT`/`REMOTE_TP_HIT`). If the exit fill is uncertain, sets `manual_review` and **does not auto-retry** (fail-closed to avoid duplicate BUYs). All decisions persisted to `state/remote_webhook_processed.json`.

---

## 14. End-of-day, recovery & failure handling

[![Figure 8 — EOD & recovery](docs/updated-bot-architecture/08-eod-recovery.png)](docs/updated-bot-architecture/08-eod-recovery.png)

- **EOD square-off:** 5m Short positions at `14:30` (`square_off_engine_due`); all positions at `15:05` (`square_off_all`); hard stop at `15:10` (`STOP_TIME`). If still open at stop → `EOD_EXIT_FAILED`, critical log, manual intervention.
- **Crash recovery:** `run()`'s `finally` calls `_emergency_square_off` on fatal error (after runtime ready), then stops the FYERS stream and writes the final heartbeat (`CRASHED` / `EMERGENCY_SQUARE_OFF_FAILED`).
- **Timeout / unknown order:** `wait_for_fill` returning `None` → "entry fill not complete", no position created (no blind resend). Exits poll order status; unfilled/rejected exits are retried via the monitor loop.
- **Position reconciliation failure at startup** → bot refuses to start (state preserved for review).
- **WebSocket disconnect:** stream has `reconnect=True` (50 retries); monitor keeps running on REST quotes; entries block while feed is stale (`LTP_MAX_AGE_SEC=5s`).

---

## 15. Deployment & launchers

[![Figure 7 — Deployment](docs/updated-bot-architecture/07-deployment.png)](docs/updated-bot-architecture/07-deployment.png)

*Figure 7 — Deployment topology and launcher flow. Source: [`docs/updated-bot-architecture/07-deployment.mmd`](docs/updated-bot-architecture/07-deployment.mmd).*

### Launcher batch files (Windows, `Updated_Bot/`)

| File | Purpose |
|---|---|
| `SETUP.bat` | Installs Python 3.12 if missing, creates `.venv312`, installs `requirements.txt`, copies credential examples |
| `START_AUTO.bat` / `START_AUTO_LIVE.bat` | Shared LIVE-start flow: token refresh, preflight, dashboard + bot; registered as Task Scheduler `ShoonyaPrimary_Start` at 09:00 |
| `START_LIVE.bat` / `RUN_LIVE.bat` | Same flow, no forced dashboard start |
| `START_PAPER.bat` | Paper bot, no dashboard, needs locally generated broker tokens |
| `STOP_AUTO.bat` | 15:15 `ShoonyaPrimary_Stop`: graceful stop, then force-stops recorded bot/dashboard PIDs after identity check |
| `DEBUG_SHOONYA_LOGIN.bat` | Shoonya login test only (saves token), does not start the bot |
| `SCHEDULE.bat` | Registers weekday Task Scheduler jobs |

### Runtime files
- `cred.yml`, `fyers_creds.json` — credentials (gitignored)
- `../Family_Bot/accounts/family.yml` — primary sizing config (shared with Family_Bot)
- `logs/`, `state/`, `trades/`, `data/` — date-stamped runtime data

---

## 16. Data model

[![Figure 6 — Data model](docs/updated-bot-architecture/06-data-model.png)](docs/updated-bot-architecture/06-data-model.png)

*Figure 6 — Core data model. Source: [`docs/updated-bot-architecture/06-data-model.mmd`](docs/updated-bot-architecture/06-data-model.mmd).*

| Store | Format | Contents |
|---|---|---|
| `state/state.json` | JSON | open positions, order events, traded_today, completed scans, halt flag, daily balance, nifty_last |
| `trades/trades_YYYY-MM-DD.csv` | CSV | closed trades with entry/exit prices, SL/TP, gross PnL, charges, net PnL, order IDs |
| `trades/scans_YYYY-MM-DD.csv` | CSV | per-scan log: candidates, rejects, reason, indicator audit |
| `trades/audit_bars_YYYY-MM-DD.csv` | CSV | latest 25 OHLCV + indicators per scan candidate |
| `state/heartbeat.json` | JSON | phase, mode, P&L, stream stats, last scan |
| `state/login.json` | JSON | last Shoonya login status/duration |
| `state/command.json` | JSON | external command (`stop`) |
| `state/*.pid` | text | bot, dashboard, webhook sender PIDs |
| `logs/*.log` | text | date-stamped bot/live_start/dashboard/webhook logs |

---

## 17. Diagram inventory

| # | Diagram | Rendered | Editable source |
|---|---|---|---|
| 1 | System context | `01-system-context.png` | `01-system-context.mmd` |
| 2 | Layered components | `02-layered-components.png` | `02-layered-components.mmd` |
| 3 | Live startup & auth | `03-live-startup.png` | `03-live-startup.mmd` |
| 4 | Strategy decision flow | `04-strategy-decision.png` | `04-strategy-decision.mmd` |
| 5 | Data flow | `05-data-flow.png` | `05-data-flow.mmd` |
| 6 | Data model | `06-data-model.png` | `06-data-model.mmd` |
| 7 | Deployment | `07-deployment.png` | `07-deployment.mmd` |
| 8 | EOD & recovery | `08-eod-recovery.png` | `08-eod-recovery.mmd` |

All diagrams live in `docs/updated-bot-architecture/` in the `opencode` repo.

---

## 18. Key design decisions & trade-offs

| Decision | Rationale |
|---|---|
| **Official FYERS candles for signals** | WebSocket-built candles can be incomplete/late; official history guarantees reproducible backtest/live parity. WebSocket used only for fast LTP/exit monitoring. |
| **Fail-closed reconciliation** | If Shoonya PositionBook is unavailable at startup, the bot refuses to trade rather than guessing position state. |
| **Persist-before-send** | Order intent and events are written to `state.json` before/after each broker call so a crash never loses an order's intent. |
| **No blind retries on timeout** | A `PlaceOrder` timeout is treated as unknown; the bot reconciles via OrderBook by `remarks` before deciding to resend, preventing duplicates. |
| **Remote exits don't auto-retry** | Uncertain exit fills go to `manual_review` to avoid duplicate BUY orders on a short position. |
| **Single WebSocket per session** | FYERS allows one connection per session; multiplexing all symbols avoids connection-limit issues. |
| **80% margin cushion** | `use_percent=85%` keeps a 15% cushion against broker margin rejections and slippage. |
| **File-locked startup** | Prevents two live bot processes on the same account (which would double-trade). |

---

*Document generated from direct analysis of `vishwajeetkore/ShoonyaAPI_Code_Clone/tree/main/Updated_Bot`. Diagram sources and rendered PNGs are committed under `docs/updated-bot-architecture/` in the `vishwajeetkore/opencode` repository.*
