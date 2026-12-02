package io.github.bigb904.tradingterminal.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.Map;
import java.util.Random;

/** Sample data for the demo: 2011 market quotes and one demo account. */
public class DummyDataStore {
    public static final String DEMO_PIN = "1234";

    /** Settled cash per account, before pending withdrawal requests. */
    public static final Map<String, Double> ACCOUNT_BALANCES = Map.of(
        "CKHI000", 316.00,
        "CKHI001", 50000.00
    );

    public static final ObservableList<WithdrawalRecord> WITHDRAWAL_RECORDS = FXCollections.observableArrayList(
        new WithdrawalRecord("CKHI000", LocalDate.of(2011, 7, 7), 680000.00, 680000.00, "Bank Transfer", "", "Approved"),
        new WithdrawalRecord("CKHI000", LocalDate.of(2011, 6, 19), 45000.00, 45000.00, "Cheque Delivery", "Registered postal address", "Approved"),
        new WithdrawalRecord("CKHI000", LocalDate.of(2011, 5, 12), 120000.00, 0.00, "Cheque Pickup", "Insufficient settled balance", "Declined")
    );

    /**
     * Cash that can still be withdrawn: the balance minus requests that are
     * still in process. (The original ignored pending requests, so the same
     * money could be requested again and again.)
     */
    public static double availableBalance(String account) {
        double pending = WITHDRAWAL_RECORDS.stream()
            .filter(r -> r.getAccountNo().equals(account) && "In-Process".equals(r.getStatus()))
            .mapToDouble(WithdrawalRecord::getAmountRequested)
            .sum();
        return Math.max(0.0, ACCOUNT_BALANCES.getOrDefault(account, 0.0) - pending);
    }

    /**
     * Ten levels of sample market depth around a quote's last price, so the
     * depth panes follow the selected scrip. Seeded by the scrip, so a scrip
     * always shows the same book.
     */
    public static ObservableList<MarketDepthRow> depthFor(MarketQuote quote, boolean byPrice) {
        DecimalFormat price = new DecimalFormat("0.00");
        DecimalFormat volume = new DecimalFormat("#,##0");
        Random rnd = new Random(quote.getScrip().hashCode() * 31L + (byPrice ? 1 : 2));
        double last = quote.getLastPrice();
        double tick = last < 10 ? 0.01 : last < 100 ? 0.05 : 0.25;
        ObservableList<MarketDepthRow> rows = FXCollections.observableArrayList();
        double bid = last, ask = last + tick;
        for (int level = 0; level < 10; level++) {
            String buyVol = volume.format(50L * (1 + rnd.nextInt(400)));
            String sellVol = volume.format(50L * (1 + rnd.nextInt(400)));
            if (byPrice) {
                rows.add(new MarketDepthRow(String.valueOf(1 + rnd.nextInt(12)), buyVol, price.format(bid),
                                            price.format(ask), sellVol, String.valueOf(1 + rnd.nextInt(12))));
                bid -= tick;
                ask += tick;
            } else {
                rows.add(new MarketDepthRow("dc", buyVol, price.format(bid), price.format(ask), sellVol, "dc"));
                // several orders often sit at the same price
                if (rnd.nextInt(3) == 0) bid -= tick;
                if (rnd.nextInt(3) == 0) ask += tick;
            }
        }
        return rows;
    }

    public static ObservableList<MarketQuote> createProfile1Quotes() {
        return FXCollections.observableArrayList(
            new MarketQuote("REG", "NBP", "National Bank of Pakistan - Commercial Banks", 41.30, -2.17, "", "", "41.30", "770,918", 41.31, 41.30, 1244519, 41.30, 43.47, 41, "", "", "", ""),
            new MarketQuote("REG", "ENGRO", "Engro Corporation Limited - Chemicals", 112.50, -5.22, "112.45", "1", "112.50", "6,611", 114.41, 111.86, 662694, 112.60, 117.72, 81, "", "", "#ffff99", "#ffff99"),
            new MarketQuote("REG", "OGDC", "Oil & Gas Development Company - Oil & Gas", 125.25, -3.72, "125.01", "232", "125.25", "110", 126.00, 124.15, 124480, 125.05, 128.97, 19, "", "#80ffcc", "", ""),
            new MarketQuote("REG", "LOTPTA", "Lotte Pakistan PTA Limited - Chemicals", 10.70, -0.43, "10.69", "390", "10.70", "98,775", 10.85, 10.57, 1233750, 10.73, 11.13, 29, "", "", "", ""),
            new MarketQuote("REG", "DGKC", "D.G. Khan Cement Company - Construction", 20.00, -0.63, "20.05", "5,000", "20.10", "2,500", 20.39, 20.00, 201761, 20.07, 20.63, 14, "", "", "", "#80ffcc"),
            new MarketQuote("REG", "LUCK", "Lucky Cement Limited - Construction", 71.00, -0.93, "71.01", "2,000", "71.10", "4,172", 71.25, 70.60, 68389, 71.01, 71.93, 8, "", "", "", ""),
            new MarketQuote("REG", "NCL", "Nishat Chunian Limited - Personal Goods", 16.55, -0.72, "16.50", "7,595", "16.55", "62", 16.99, 16.45, 41958, 16.53, 17.27, 3, "", "", "", ""),
            new MarketQuote("REG", "NML", "Nishat Mills Limited - Personal Goods", 40.35, -1.66, "40.30", "270", "40.35", "1,035", 41.05, 40.05, 136098, 40.31, 42.01, 11, "", "", "", ""),
            new MarketQuote("REG", "EFOODS", "Engro Foods Limited. - Food Producers", 22.90, -0.20, "22.90", "107", "22.95", "2,000", 23.00, 22.25, 11105, 22.87, 23.10, 2, "", "", "", ""),
            new MarketQuote("REG", "AKBL", "Askari Bank Limited - Commercial Banks", 9.25, -0.32, "9.25", "145", "9.40", "1,000", 9.52, 9.25, 19100, 9.32, 9.57, 2, "", "", "", ""),
            new MarketQuote("REG", "BAFL", "Bank Alfalah Limited - Commercial Banks", 9.80, -0.16, "9.80", "613", "9.84", "50", 9.81, 9.70, 168537, 9.73, 9.96, 3, "", "", "", ""),
            new MarketQuote("REG", "GGL", "Ghani Global Glass - Chemicals", 10.70, -0.25, "10.70", "172", "10.95", "5,000", 10.70, 10.70, 10, 10.70, 10.95, 1, "", "", "", ""),
            new MarketQuote("REG", "ANL", "Azgard Nine Limited - Personal Goods", 4.50, -0.19, "4.48", "200", "4.50", "54", 4.59, 4.33, 601627, 4.48, 4.69, 15, "", "", "", ""),
            new MarketQuote("REG", "ATRL", "Attock Refinery Limited - Oil & Gas", 113.65, -3.71, "113.65", "2,273", "113.74", "2,000", 114.55, 111.50, 361347, 113.21, 117.36, 59, "#80ffcc", "#80ffcc", "", "#ffff99"),
            new MarketQuote("REG", "PRL", "Pakistan Refinery Limited - Oil & Gas", 58.48, -3.07, "", "", "58.48", "9,929", 59.88, 58.48, 15577, 58.64, 61.55, 4, "", "", "", ""),
            new MarketQuote("REG", "NRL", "National Refinery Limited - Oil & Gas", 354.49, -7.20, "354.50", "32", "354.68", "200", 355.49, 348.00, 77493, 352.37, 361.69, 28, "#80ffcc", "#ffff99", "#80ffcc", "#80ffcc")
        );
    }

    public static ObservableList<PortfolioHolding> createPortfolioHoldings() {
        return FXCollections.observableArrayList(
            new PortfolioHolding("REG", "BAHL", "Bank Al-Habib Limited - Commercial Banks", 915, 26.24, 29.29, 0.20, 29.26, 2500, 29.29, 99, "OPN"),
            new PortfolioHolding("REG", "EFUL", "EFU Life Assurance - Life Insurance", 566, 78.00, 68.39, 3.16, 67.10, 34, 68.37, 100, "OPN"),
            new PortfolioHolding("REG", "ENGRO", "Engro Corporation Limited. - Chemicals Sector", 220, 145.75, 135.21, 2.17, 135.22, 500, 135.30, 8, "OPN"),
            new PortfolioHolding("REG", "GAIL", "Ghani Automobile Industries - Auto", 3500, 4.40, 3.21, 0.00, 3.11, 726, 3.45, 1500, "OPN"),
            new PortfolioHolding("REG", "HBL", "Habib Bank Limited - Commercial Banks", 319, 89.39, 117.50, 0.40, 117.50, 1795, 117.59, 100, "OPN"),
            new PortfolioHolding("REG", "HMB", "Habib Metropolitan Bank - Commercial Banks", 870, 19.67, 17.85, 0.07, 17.86, 5000, 17.97, 8500, "OPN"),
            new PortfolioHolding("REG", "HUBC", "Hub Power Company - Electricity", 1000, 32.03, 40.30, 0.32, 40.30, 5865, 40.33, 1000, "OPN"),
            new PortfolioHolding("REG", "JSCL", "Jahangir Siddiqui & Co - Financial Services", 1031, 12.50, 5.70, 0.08, 5.71, 2000, 5.72, 3950, "OPN"),
            new PortfolioHolding("REG", "KESC", "Karachi Electric Supply Co - Electricity", 3000, 2.27, 1.89, -0.01, 1.89, 2848, 1.92, 2, "OPN"),
            new PortfolioHolding("REG", "LOTPTA", "Lotte Pakistan PTA Limited - Chemicals", 1000, 8.05, 12.79, 0.01, 12.78, 78314, 12.79, 10000, "OPN"),
            new PortfolioHolding("REG", "NIB", "NIB Bank Limited - Commercial Banks", 4000, 3.06, 1.40, 0.00, 1.39, 1, 1.40, 9593, "OPN"),
            new PortfolioHolding("REG", "NJLIC", "New Jubilee Life Insurance - Insurance", 3500, 39.00, 54.95, 1.45, 54.95, 16, 55.00, 1000, "OPN"),
            new PortfolioHolding("REG", "DAKOT", "Dandot Cement Co - Construction", 1000, 17.09, 13.51, 0.10, 13.51, 2600, 13.63, 500, "OPN")
        );
    }

    public static ObservableList<OrderHistoryRecord> createOrderHistory() {
        return FXCollections.observableArrayList(
            new OrderHistoryRecord("CKHI000", "ABC", "BUY", "OGDC", 2, 128.24, 256.72, LocalDate.of(2011, 8, 15)),
            new OrderHistoryRecord("CKHI000", "ABC", "BUY", "OGDC", 2, 130.00, 259.73, LocalDate.of(2011, 8, 18)),
            new OrderHistoryRecord("CKHI000", "ABC", "SELL", "ANL", 50, 4.79, 241.49, LocalDate.of(2011, 8, 22)),
            new OrderHistoryRecord("CKHI000", "ABC", "BUY", "ANL", 25, 4.80, 118.99, LocalDate.of(2011, 8, 30)),
            new OrderHistoryRecord("CKHI000", "ABC", "SELL", "ANL", 25, 5.07, 125.16, LocalDate.of(2011, 9, 8)),
            new OrderHistoryRecord("CKHI000", "ABC", "BUY", "ENGRO", 2, 134.90, 270.04, LocalDate.of(2011, 9, 12))
        );
    }

    public static ObservableList<MarketDepthRow> createDepthByOrder() {
        return FXCollections.observableArrayList(
            new MarketDepthRow("dc", "100", "4.46", "4.49", "925", "dc"),
            new MarketDepthRow("dc", "10,000", "4.46", "4.49", "2,000", "dc"),
            new MarketDepthRow("dc", "1,530", "4.45", "4.49", "5,000", "dc"),
            new MarketDepthRow("dc", "1,000", "4.45", "4.49", "300", "dc"),
            new MarketDepthRow("dc", "10", "4.45", "4.50", "3,582", "dc"),
            new MarketDepthRow("dc", "1,400", "4.45", "4.52", "2,000", "dc"),
            new MarketDepthRow("dc", "50", "4.43", "4.52", "7,500", "dc"),
            new MarketDepthRow("dc", "1,000", "4.42", "4.54", "5,000", "dc"),
            new MarketDepthRow("dc", "500", "4.42", "4.55", "25,000", "dc"),
            new MarketDepthRow("dc", "200", "4.42", "4.57", "15,000", "dc")
        );
    }

    public static ObservableList<MarketDepthRow> createDepthByPrice() {
        return FXCollections.observableArrayList(
            new MarketDepthRow("2", "10,100", "4.46", "4.49", "8,225", "4"),
            new MarketDepthRow("4", "3,940", "4.45", "4.50", "3,582", "1"),
            new MarketDepthRow("1", "50", "4.43", "4.52", "9,500", "2"),
            new MarketDepthRow("4", "6,700", "4.42", "4.54", "5,000", "1"),
            new MarketDepthRow("1", "300", "4.41", "4.55", "25,000", "1"),
            new MarketDepthRow("13", "19,200", "4.40", "4.57", "15,000", "1"),
            new MarketDepthRow("1", "50", "4.38", "4.59", "5,071", "2"),
            new MarketDepthRow("2", "2,550", "4.37", "4.60", "9,150", "5"),
            new MarketDepthRow("3", "8,500", "4.36", "4.63", "5,000", "1"),
            new MarketDepthRow("10", "55,802", "4.35", "4.64", "5,000", "1")
        );
    }
}
