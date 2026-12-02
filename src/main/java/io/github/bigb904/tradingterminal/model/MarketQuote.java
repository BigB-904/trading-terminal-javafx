package io.github.bigb904.tradingterminal.model;

import javafx.beans.property.*;

public class MarketQuote {
    private final StringProperty mkt = new SimpleStringProperty();
    private final StringProperty scrip = new SimpleStringProperty();
    private final StringProperty companyName = new SimpleStringProperty();
    private final DoubleProperty lastPrice = new SimpleDoubleProperty();
    private final DoubleProperty change = new SimpleDoubleProperty();
    private final StringProperty buy = new SimpleStringProperty();
    private final StringProperty bVol = new SimpleStringProperty();
    private final StringProperty sell = new SimpleStringProperty();
    private final StringProperty sVol = new SimpleStringProperty();
    private final DoubleProperty high = new SimpleDoubleProperty();
    private final DoubleProperty low = new SimpleDoubleProperty();
    private final LongProperty totalVolume = new SimpleLongProperty();
    private final DoubleProperty average = new SimpleDoubleProperty();
    private final DoubleProperty closePrice = new SimpleDoubleProperty();
    private final IntegerProperty totTrd = new SimpleIntegerProperty();
    private final StringProperty buyHighlight = new SimpleStringProperty("");
    private final StringProperty bVolHighlight = new SimpleStringProperty("");
    private final StringProperty sellHighlight = new SimpleStringProperty("");
    private final StringProperty sVolHighlight = new SimpleStringProperty("");

    public MarketQuote(String mkt, String scrip, String companyName, double lastPrice, double change,
                       String buy, String bVol, String sell, String sVol,
                       double high, double low, long totalVolume, double average, double closePrice, int totTrd,
                       String buyHl, String bVolHl, String sellHl, String sVolHl) {
        this.mkt.set(mkt);
        this.scrip.set(scrip);
        this.companyName.set(companyName);
        this.lastPrice.set(lastPrice);
        this.change.set(change);
        this.buy.set(buy);
        this.bVol.set(bVol);
        this.sell.set(sell);
        this.sVol.set(sVol);
        this.high.set(high);
        this.low.set(low);
        this.totalVolume.set(totalVolume);
        this.average.set(average);
        this.closePrice.set(closePrice);
        this.totTrd.set(totTrd);
        this.buyHighlight.set(buyHl);
        this.bVolHighlight.set(bVolHl);
        this.sellHighlight.set(sellHl);
        this.sVolHighlight.set(sVolHl);
    }

    public String getMkt() { return mkt.get(); }
    public StringProperty mktProperty() { return mkt; }
    public String getScrip() { return scrip.get(); }
    public StringProperty scripProperty() { return scrip; }
    public String getCompanyName() { return companyName.get(); }
    public double getLastPrice() { return lastPrice.get(); }
    public DoubleProperty lastPriceProperty() { return lastPrice; }
    public double getChange() { return change.get(); }
    public DoubleProperty changeProperty() { return change; }
    public String getBuy() { return buy.get(); }
    public StringProperty buyProperty() { return buy; }
    public String getBVol() { return bVol.get(); }
    public StringProperty bVolProperty() { return bVol; }
    public String getSell() { return sell.get(); }
    public StringProperty sellProperty() { return sell; }
    public String getSVol() { return sVol.get(); }
    public StringProperty sVolProperty() { return sVol; }
    public double getHigh() { return high.get(); }
    public DoubleProperty highProperty() { return high; }
    public double getLow() { return low.get(); }
    public DoubleProperty lowProperty() { return low; }
    public long getTotalVolume() { return totalVolume.get(); }
    public LongProperty totalVolumeProperty() { return totalVolume; }
    public double getAverage() { return average.get(); }
    public DoubleProperty averageProperty() { return average; }
    public double getClosePrice() { return closePrice.get(); }
    public DoubleProperty closePriceProperty() { return closePrice; }
    public int getTotTrd() { return totTrd.get(); }
    public IntegerProperty totTrdProperty() { return totTrd; }
    public String getBuyHighlight() { return buyHighlight.get(); }
    public String getBVolHighlight() { return bVolHighlight.get(); }
    public String getSellHighlight() { return sellHighlight.get(); }
    public String getSVolHighlight() { return sVolHighlight.get(); }
}
