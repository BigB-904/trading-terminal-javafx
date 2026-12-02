# Trading Terminal (JavaFX)

A desktop stock-trading terminal built in JavaFX for my Software Design and Architecture course (Assignment 2). It recreates the seven main screens of a broker's trading terminal: a partial-password login, a live-style market monitor with market depth, a portfolio view, order history, and cash withdrawal requests and statements. Everything runs on sample data from the Pakistan Stock Exchange in 2011.

![Market monitor with the OGDC market depth](docs/dashboard.png)

> The screens follow the layout of the AKD TradeCast desktop terminal, which the assignment asked us to recreate. The broker's name, logos and copyright notice have been replaced with neutral ones. This project is not affiliated with AKD Securities, and no real accounts, orders or money are involved.

## The seven screens

| Screen | How to open it | What it does |
| --- | --- | --- |
| Login | First screen | User ID plus a partial-password challenge: you type only four randomly chosen characters of the password |
| Market monitor | F12 | Watch lists with live-style quotes, a scrip search, and a message window with activity, orders, announcements and news |
| Market depth | Select a scrip | Ten levels of buy and sell orders, by order and by price, for the selected scrip |
| Portfolio watch | Toolbar | Holdings with average price, current worth and profit or loss; liquidate one holding or all of them |
| Order history | Alt+O | Filter past orders by account, type, scrip and date range; print or save as PDF |
| Withdrawal statement | Alt+W | Past cash withdrawal requests and their status, behind a PIN |
| Withdrawal request | Alt+R | Request cash by cheque delivery, cheque pickup or bank transfer, checked against the available balance |

Ctrl+R restores the default four-pane layout.

<p>
  <img src="docs/login.png" alt="Login screen with the partial-password challenge" width="49%">
  <img src="docs/withdrawal-request.png" alt="Cash withdrawal request form" width="31%">
</p>

## Run it

Requirements: JDK 17 or newer and Maven.

```bash
mvn javafx:run     # start the app
mvn test           # run the unit tests
```

In IntelliJ IDEA, open the folder as a Maven project and run `io.github.bigb904.tradingterminal.Launcher`.

**Demo login:** User ID `CKHI000`, password `qaZs12qG`. The login asks for four of its characters, picked at random each time; the **Auto-Fill Demo** button fills them in for you. The demo PIN for withdrawals is `1234`.

## How it is built

- **Model and view are separate.** `model/` holds plain data classes with JavaFX properties, and `ui/` holds one class per screen or pane. The views never create data themselves.
- **`DummyDataStore` stands in for the back end.** Quotes, holdings, order history and withdrawals come from one in-memory store, so a real data source could replace it without touching the screens.
- **Observable lists drive the tables.** Filters (scrip search, order history, withdrawal statement) are `FilteredList` predicates, and a submitted withdrawal request shows up in the statement immediately because both use the same list.
- **Shared helpers:** `Dialogs` keeps message boxes attached to their window, and `Printing` sends a table to the system print dialog, scaled to fit the page.

## Changes since the version I submitted

- **Branding:** the real broker's name, logo, domain, email address and copyright footer are replaced with neutral ones.
- **Login:** the "Invalid login credentials" error showed before any attempt, and any user ID was accepted. The error now appears only after a failed attempt, the user ID is checked, and the password positions are random instead of always the 3rd, 5th, 7th and 8th.
- **Withdrawals:** requests never reduced the available balance, so the same money could be requested repeatedly. Pending requests now count against the balance.
- **PINs:** both PIN fields came pre-filled with `1234`, and any PIN was accepted. They now start empty and are checked.
- **Market depth:** both depth panes always showed the same scrip's orders. They now show the book for whichever scrip you select.
- **PDF and Print:** these buttons showed a "done" message without doing anything. They now open the system print dialog; choose a PDF printer to save a PDF.
- **Smaller fixes:** the message window scrolls to the newest message, message boxes stay on top of their window, and the build has no compiler warnings.

## Project structure

```
src/main/java/io/github/bigb904/tradingterminal/
  TradingTerminalApp.java   JavaFX application: login, then the dashboard
  Launcher.java             plain main() for IDEs
  model/                    MarketQuote, MarketDepthRow, PortfolioHolding,
                            OrderHistoryRecord, WithdrawalRecord, DummyDataStore
  ui/                       LoginStage, MainDashboardStage, MyWatchesPane,
                            PortfolioWatchPane, MarketDepthPane, MessageWindowPane,
                            OrderHistoryWindow, WithdrawalRequestWindow,
                            WithdrawalStatementWindow, Dialogs, Printing
src/main/resources/.../terminal.css   the classic desktop look
src/test/java/.../LogicTest.java      login check, balances, market depth
src/test/java/.../tools/Screenshots.java   regenerates the images in docs/
```

## License

[MIT](LICENSE)
