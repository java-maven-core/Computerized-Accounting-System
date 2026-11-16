package com.cas.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Chart of accounts entry.
 *
 * In production this object is loaded by {@code AccountRepository} (repository layer);
 * sample data is provided so the starter UI runs standalone without a database.
 */
public class Account {

    private final String code;
    private final String name;

    public Account(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }

    /** Demo chart of accounts. Replace with a repository call. */
    public static ObservableList<Account> sampleAccounts() {
        return FXCollections.observableArrayList(
                new Account("1010", "Cash in Bank"),
                new Account("1015", "Petty Cash"),
                new Account("1200", "Accounts Receivable"),
                new Account("1500", "Office Equipment"),
                new Account("2010", "Accounts Payable"),
                new Account("3010", "Owner's Capital"),
                new Account("4010", "Sales Revenue"),
                new Account("5010", "Salaries and Wages Expense"),
                new Account("5020", "Rent Expense"),
                new Account("5030", "Utilities Expense")
        );
    }
}
