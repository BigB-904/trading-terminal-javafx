package io.github.bigb904.tradingterminal.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class WithdrawalRecord {
    private final StringProperty accountNo = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> requestedDate = new SimpleObjectProperty<>();
    private final DoubleProperty amountRequested = new SimpleDoubleProperty();
    private final DoubleProperty amountApproved = new SimpleDoubleProperty();
    private final StringProperty withdrawalMode = new SimpleStringProperty();
    private final StringProperty comments = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();

    public WithdrawalRecord(String accountNo, LocalDate requestedDate, double amountRequested,
                            double amountApproved, String withdrawalMode, String comments, String status) {
        this.accountNo.set(accountNo);
        this.requestedDate.set(requestedDate);
        this.amountRequested.set(amountRequested);
        this.amountApproved.set(amountApproved);
        this.withdrawalMode.set(withdrawalMode);
        this.comments.set(comments);
        this.status.set(status);
    }

    public String getAccountNo() { return accountNo.get(); }
    public LocalDate getRequestedDate() { return requestedDate.get(); }
    public ObjectProperty<LocalDate> requestedDateProperty() { return requestedDate; }
    public double getAmountRequested() { return amountRequested.get(); }
    public DoubleProperty amountRequestedProperty() { return amountRequested; }
    public double getAmountApproved() { return amountApproved.get(); }
    public DoubleProperty amountApprovedProperty() { return amountApproved; }
    public String getWithdrawalMode() { return withdrawalMode.get(); }
    public StringProperty withdrawalModeProperty() { return withdrawalMode; }
    public String getComments() { return comments.get(); }
    public StringProperty commentsProperty() { return comments; }
    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
}
