package com.cas.controller;

import com.cas.model.Account;
import com.cas.model.JournalEntryLine;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.net.URL;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controller for JournalEntryView.fxml.
 *
 * Thin by design: input handling and UI updates only.
 * Accounting rules (balancing, posting, audit) belong in PostingService — see TODOs below.
 */
public class JournalEntryController implements Initializable {

    private static final DecimalFormat MONEY = new DecimalFormat("₱ #,##0.00");

    private final ObservableList<JournalEntryLine> lines = FXCollections.observableArrayList();

    // --- Header -----------------------------------------------------------------
    @FXML private TextField txtEntryNo;
    @FXML private DatePicker dpDate;
    @FXML private TextField txtReference;
    @FXML private TextField txtMemo;

    // --- Lines table ------------------------------------------------------------
    @FXML private TableView<JournalEntryLine> tblLines;
    @FXML private TableColumn<JournalEntryLine, String> colAccountCode;
    @FXML private TableColumn<JournalEntryLine, String> colAccountName;
    @FXML private TableColumn<JournalEntryLine, String> colDescription;
    @FXML private TableColumn<JournalEntryLine, BigDecimal> colDebit;
    @FXML private TableColumn<JournalEntryLine, BigDecimal> colCredit;

    // --- Line entry row ---------------------------------------------------------
    @FXML private ComboBox<Account> cmbAccount;
    @FXML private TextField txtDescription;
    @FXML private TextField txtDebit;
    @FXML private TextField txtCredit;

    // --- Totals / status --------------------------------------------------------
    @FXML private Label lblTotalDebit;
    @FXML private Label lblTotalCredit;
    @FXML private Label lblBalanceStatus;
    @FXML private Label lblStatus;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Demo data only — replace with AccountRepository.findAll().
        cmbAccount.setItems(Account.sampleAccounts());

        colAccountCode.setCellValueFactory(new PropertyValueFactory<>("accountCode"));
        colAccountName.setCellValueFactory(new PropertyValueFactory<>("accountName"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDebit.setCellValueFactory(new PropertyValueFactory<>("debit"));
        colCredit.setCellValueFactory(new PropertyValueFactory<>("credit"));

        // Accounting convention: zero amounts are left blank in the cell.
        colDebit.setCellFactory(col -> moneyCell());
        colCredit.setCellFactory(col -> moneyCell());

        tblLines.setItems(lines);

        attachMoneyMask(txtDebit);
        attachMoneyMask(txtCredit);

        dpDate.setValue(LocalDate.now());
        txtEntryNo.setText("JE-0001");
        lblStatus.setText("Ready. Add at least two lines; debits must equal credits before posting.");
    }

    // --- Handlers ---------------------------------------------------------------

    @FXML
    private void handleAddLine() {
        Account account = cmbAccount.getValue();
        if (account == null) {
            warn("Select an account first.");
            return;
        }
        BigDecimal debit = parseAmount(txtDebit.getText());
        BigDecimal credit = parseAmount(txtCredit.getText());
        if (debit.signum() > 0 && credit.signum() > 0) {
            warn("A line cannot have both debit and credit amounts.");
            return;
        }
        if (debit.signum() == 0 && credit.signum() == 0) {
            warn("Enter an amount on either the debit or the credit side.");
            return;
        }

        lines.add(new JournalEntryLine(
                account.getCode(),
                account.getName(),
                txtDescription.getText() == null ? "" : txtDescription.getText().trim(),
                debit,
                credit));

        cmbAccount.setValue(null);
        txtDescription.clear();
        txtDebit.clear();
        txtCredit.clear();
        cmbAccount.requestFocus();
        refreshTotals();
    }

    @FXML
    private void handlePost() {
        if (lines.isEmpty()) {
            warn("Cannot post an empty journal entry.");
            return;
        }
        BigDecimal[] totals = totals();
        if (totals[0].compareTo(totals[1]) != 0) {
            warn("Entry is out of balance. Debits (₱ " + totals[0] + ") must equal credits (₱ " + totals[1] + ").");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Post journal entry " + txtEntryNo.getText()
                        + "? Posted entries cannot be deleted - only reversed.",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Confirm Posting");
        confirm.showAndWait().ifPresent(button -> {
            if (button == ButtonType.OK) {
                // TODO: replace this stub with PostingService.post(...) executed inside a
                // javafx.concurrent.Task. The service must, in ONE database transaction:
                //   1. insert the entry header and all lines (ACID - all or nothing),
                //   2. append to the immutable audit trail (user, timestamp, action),
                //   3. reserve the next sequence number (gap-free, never reused).
                lblStatus.setText("Entry " + txtEntryNo.getText() + " posted (stub - wire to PostingService).");
                resetForm(true);
            }
        });
    }

    @FXML
    private void handleClear() {
        if (lines.isEmpty()) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Discard all unsaved lines?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Confirm Clear");
        confirm.showAndWait().ifPresent(button -> {
            if (button == ButtonType.OK) {
                resetForm(true);
            }
        });
    }

    @FXML
    private void handleExit() {
        Stage stage = (Stage) lblStatus.getScene().getWindow();
        stage.close();
    }

    // --- Helpers ----------------------------------------------------------------

    /** Right-aligned, peso-formatted cell; blank when the amount is zero. */
    private TableCell<JournalEntryLine, BigDecimal> moneyCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                boolean blank = empty || item == null || item.signum() == 0;
                setText(blank ? null : MONEY.format(item));
                setAlignment(Pos.CENTER_RIGHT);
            }
        };
    }

    /** Restrict a text field to plain decimal amounts (digits, comma, 2-decimal places). */
    private void attachMoneyMask(TextField field) {
        field.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("[0-9,]*\\.?[0-9]{0,2}") ? change : null));
    }

    private BigDecimal parseAmount(String text) {
        if (text == null || text.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(text.replace(",", ""));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /** @return {totalDebit, totalCredit} */
    private BigDecimal[] totals() {
        BigDecimal totalDebit = lines.stream().map(JournalEntryLine::getDebit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = lines.stream().map(JournalEntryLine::getCredit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new BigDecimal[]{totalDebit, totalCredit};
    }

    private void refreshTotals() {
        BigDecimal[] totals = totals();
        lblTotalDebit.setText(MONEY.format(totals[0]));
        lblTotalCredit.setText(MONEY.format(totals[1]));

        boolean empty = lines.isEmpty();
        boolean balanced = !empty && totals[0].compareTo(totals[1]) == 0
                && totals[0].signum() > 0;

        lblBalanceStatus.setText(empty ? "" : (balanced ? "Balanced ✓" : "Out of balance ✗"));
        lblBalanceStatus.getStyleClass().removeAll("balanced", "unbalanced");
        lblBalanceStatus.getStyleClass().add(balanced ? "balanced" : "unbalanced");

        lblStatus.setText(empty
                ? "Ready."
                : lines.size() + " line(s). "
                        + (balanced ? "Ready to post." : "Debits must equal credits before posting."));
    }

    private void resetForm(boolean newNumber) {
        lines.clear();
        cmbAccount.setValue(null);
        txtDescription.clear();
        txtDebit.clear();
        txtCredit.clear();
        txtReference.clear();
        txtMemo.clear();
        dpDate.setValue(LocalDate.now());
        if (newNumber) {
            // TODO: ask the database for the next sequence number; never compute it client-side.
            txtEntryNo.setText("JE-0001");
        }
        refreshTotals();
    }

    private void warn(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        alert.setHeaderText("Check your entry");
        alert.showAndWait();
    }
}
