package com.cas.model;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.math.BigDecimal;

/**
 * One line of a journal entry.
 *
 * Rules enforced by the model design:
 * - Money is always {@link BigDecimal}, never double.
 * - JavaFX properties keep the TableView and totals in sync automatically.
 */
public class JournalEntryLine {

    private final StringProperty accountCode = new SimpleStringProperty(this, "accountCode");
    private final StringProperty accountName = new SimpleStringProperty(this, "accountName");
    private final StringProperty description = new SimpleStringProperty(this, "description");
    private final ObjectProperty<BigDecimal> debit = new SimpleObjectProperty<>(this, "debit", BigDecimal.ZERO);
    private final ObjectProperty<BigDecimal> credit = new SimpleObjectProperty<>(this, "credit", BigDecimal.ZERO);

    public JournalEntryLine(String accountCode, String accountName, String description,
                            BigDecimal debit, BigDecimal credit) {
        this.accountCode.set(accountCode);
        this.accountName.set(accountName);
        this.description.set(description);
        this.debit.set(debit == null ? BigDecimal.ZERO : debit);
        this.credit.set(credit == null ? BigDecimal.ZERO : credit);
    }

    public StringProperty accountCodeProperty() { return accountCode; }
    public StringProperty accountNameProperty() { return accountName; }
    public StringProperty descriptionProperty() { return description; }
    public ObjectProperty<BigDecimal> debitProperty() { return debit; }
    public ObjectProperty<BigDecimal> creditProperty() { return credit; }

    public String getAccountCode() { return accountCode.get(); }
    public void setAccountCode(String value) { accountCode.set(value); }

    public String getAccountName() { return accountName.get(); }
    public void setAccountName(String value) { accountName.set(value); }

    public String getDescription() { return description.get(); }
    public void setDescription(String value) { description.set(value); }

    public BigDecimal getDebit() { return debit.get(); }
    public void setDebit(BigDecimal value) { debit.set(value == null ? BigDecimal.ZERO : value); }

    public BigDecimal getCredit() { return credit.get(); }
    public void setCredit(BigDecimal value) { credit.set(value == null ? BigDecimal.ZERO : value); }
}
