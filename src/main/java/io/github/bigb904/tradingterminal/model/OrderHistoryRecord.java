package io.github.bigb904.tradingterminal.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class OrderHistoryRecord {
    private final StringProperty accountNo = new SimpleStringProperty();
    private final StringProperty clientName = new SimpleStringProperty();
    private final StringProperty type = new SimpleStringProperty();
    private final StringProperty scrip = new SimpleStringProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final DoubleProperty grossRate = new SimpleDoubleProperty();
    private final DoubleProperty netAmount = new SimpleDoubleProperty();
    private final ObjectProperty<LocalDate> clearingDate = new SimpleObjectProperty<>();

    public OrderHistoryRecord(String accountNo, String clientName, String type, String scrip,
                              int quantity, double grossRate, double netAmount, LocalDate clearingDate) {
        this.accountNo.set(accountNo);
        this.clientName.set(clientName);
        this.type.set(type);
        this.scrip.set(scrip);
        this.quantity.set(quantity);
        this.grossRate.set(grossRate);
        this.netAmount.set(netAmount);
        this.clearingDate.set(clearingDate);
    }

    public String getAccountNo() { return accountNo.get(); }
    public String getClientName() { return clientName.get(); }
    public String getType() { return type.get(); }
    public String getScrip() { return scrip.get(); }
    public StringProperty scripProperty() { return scrip; }
    public int getQuantity() { return quantity.get(); }
    public IntegerProperty quantityProperty() { return quantity; }
    public double getGrossRate() { return grossRate.get(); }
    public DoubleProperty grossRateProperty() { return grossRate; }
    public double getNetAmount() { return netAmount.get(); }
    public DoubleProperty netAmountProperty() { return netAmount; }
    public LocalDate getClearingDate() { return clearingDate.get(); }
    public ObjectProperty<LocalDate> clearingDateProperty() { return clearingDate; }
}
