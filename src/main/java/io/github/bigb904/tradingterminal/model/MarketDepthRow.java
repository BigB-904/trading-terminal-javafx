package io.github.bigb904.tradingterminal.model;

import javafx.beans.property.*;

public class MarketDepthRow {
    private final StringProperty buyFlag = new SimpleStringProperty();
    private final StringProperty buyVolume = new SimpleStringProperty();
    private final StringProperty buyPrice = new SimpleStringProperty();
    private final StringProperty sellPrice = new SimpleStringProperty();
    private final StringProperty sellVolume = new SimpleStringProperty();
    private final StringProperty sellFlag = new SimpleStringProperty();

    public MarketDepthRow(String buyFlag, String buyVolume, String buyPrice,
                          String sellPrice, String sellVolume, String sellFlag) {
        this.buyFlag.set(buyFlag);
        this.buyVolume.set(buyVolume);
        this.buyPrice.set(buyPrice);
        this.sellPrice.set(sellPrice);
        this.sellVolume.set(sellVolume);
        this.sellFlag.set(sellFlag);
    }

    public StringProperty buyFlagProperty() { return buyFlag; }
    public StringProperty buyVolumeProperty() { return buyVolume; }
    public StringProperty buyPriceProperty() { return buyPrice; }
    public StringProperty sellPriceProperty() { return sellPrice; }
    public StringProperty sellVolumeProperty() { return sellVolume; }
    public StringProperty sellFlagProperty() { return sellFlag; }
}
