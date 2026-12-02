package io.github.bigb904.tradingterminal.model;

import javafx.beans.property.*;

public class PortfolioHolding {
    private final StringProperty mkt = new SimpleStringProperty();
    private final StringProperty scrip = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final IntegerProperty netQuantity = new SimpleIntegerProperty();
    private final DoubleProperty avgPrice = new SimpleDoubleProperty();
    private final DoubleProperty currentPrice = new SimpleDoubleProperty();
    private final DoubleProperty change = new SimpleDoubleProperty();
    private final DoubleProperty buy = new SimpleDoubleProperty();
    private final IntegerProperty bVol = new SimpleIntegerProperty();
    private final DoubleProperty sell = new SimpleDoubleProperty();
    private final IntegerProperty sVol = new SimpleIntegerProperty();
    private final StringProperty state = new SimpleStringProperty();

    public PortfolioHolding(String mkt, String scrip, String description, int netQuantity,
                            double avgPrice, double currentPrice, double change,
                            double buy, int bVol, double sell, int sVol, String state) {
        this.mkt.set(mkt);
        this.scrip.set(scrip);
        this.description.set(description);
        this.netQuantity.set(netQuantity);
        this.avgPrice.set(avgPrice);
        this.currentPrice.set(currentPrice);
        this.change.set(change);
        this.buy.set(buy);
        this.bVol.set(bVol);
        this.sell.set(sell);
        this.sVol.set(sVol);
        this.state.set(state);
    }

    public String getMkt() { return mkt.get(); }
    public StringProperty mktProperty() { return mkt; }
    public String getScrip() { return scrip.get(); }
    public StringProperty scripProperty() { return scrip; }
    public String getDescription() { return description.get(); }
    public int getNetQuantity() { return netQuantity.get(); }
    public IntegerProperty netQuantityProperty() { return netQuantity; }
    public double getAvgPrice() { return avgPrice.get(); }
    public DoubleProperty avgPriceProperty() { return avgPrice; }
    public double getCurrentPrice() { return currentPrice.get(); }
    public DoubleProperty currentPriceProperty() { return currentPrice; }
    public double getInvestment() { return netQuantity.get() * avgPrice.get(); }
    public double getCurrentWorth() { return netQuantity.get() * currentPrice.get(); }
    public double getProfitLoss() { return getCurrentWorth() - getInvestment(); }
    public double getChange() { return change.get(); }
    public DoubleProperty changeProperty() { return change; }
    public double getBuy() { return buy.get(); }
    public int getBVol() { return bVol.get(); }
    public double getSell() { return sell.get(); }
    public int getSVol() { return sVol.get(); }
    public String getState() { return state.get(); }
    public StringProperty stateProperty() { return state; }
}
