# Screen wiring (appdriver-agent `ph.com.guanzongroup.appdriver.agent.screen`)

| Class | Use |
|---|---|
| `ScreenInterface` | `setGRider`, `setIndustryID`, `setCompanyID`, `setCategoryID`; optional `setOnClose(Runnable)`, `hasUnsavedChanges()` |
| `ScreenEntry.of(controller, fxml, menuKeys...)` | one screen; `.withActions(...)`, `.withMonitors(...)` |
| `ScreenProvider` | per module: `getModule()` (user-rights module key), `getScreens()` |
| `ScreenRegistry` | ServiceLoader; finds a screen by menu object (`sObjectNm`) or menu code, `findByMonitor(...)` |
| `ScreenAction.of(key, label)` | a button user access can allow or deny |
| `ScreenAccess.of(app, screen).action(key, buttons...).apply()` | hides and disables denied buttons |
| `ScreenFooter.showCompany(label, app, companyId)` | footer company name (`Company.sCompnyNm`); hidden when none |
| `ScreenSignals.changed(json)` | passes the result through; a success tells cas-app to re-read the system monitor |
| `ScreenNavigator.open(key, screen -> ...)` | one screen opens another by a key the target registers |

## Provider (one per module)

```java
public class FundScreens implements ScreenProvider {
    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";
    private static final String FXML = "/ph/com/guanzongroup/cas/fund/ui/";

    //keep the keys the same as each screen's ScreenAccess calls (a test checks it)
    static final ScreenAction NEW = ScreenAction.of("NEW", "New");
    static final ScreenAction UPDATE = ScreenAction.of("UPDATE", "Update");
    static final ScreenAction VOID = ScreenAction.of("VOID", "Void");
    static final ScreenAction ATTACH = ScreenAction.of("ATTACH", "Add / remove attachments");

    @Override public String getModule() { return "cas-fund"; }

    @Override public List<ScreenEntry> getScreens() {
        List<ScreenEntry> laScreens = new ArrayList<>();
        laScreens.add(ScreenEntry.of(PaymentRequest_EntryController.class,
                FXML + "PaymentRequest_Entry.fxml", INTEGSYS + "PaymentRequest_EntryController")
                .withActions(NEW, UPDATE, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(PaymentRequest_HistoryController.class,
                FXML + "PaymentRequest_History.fxml", INTEGSYS + "PaymentRequest_HistoryController"));
        //a screen that opens a monitor's transactions claims it (cas-po PO History does this):
        //    .withMonitors("Undelivered Purchase Order")
        return laScreens;
    }
}
```

Register it: `src/main/resources/META-INF/services/ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider`, one class name per line.

## Controller parts

```java
private Runnable poOnClose;                       //cas-app's "close this tab"

@Override public void setOnClose(Runnable foOnClose) { poOnClose = foOnClose; }

@Override public boolean hasUnsavedChanges() {    //cas-app asks before closing the tab
    return pnEditMode == EditMode.ADDNEW || pnEditMode == EditMode.UPDATE;
}

private void closeScreen(javafx.scene.Node foNode) {
    if (poOnClose != null) poOnClose.run();
    else if (foNode.getScene() != null) ((Stage) foNode.getScene().getWindow()).close();
}

@Override public void setGRider(GRiderCAS foApp) {
    poApp = foApp;
    JFXUtil.setApplicationDriver(foApp);          //replaces integsys GUI.oApp
}

//in initialize(), after the screen's own setup:
ScreenAccess.of(poApp, this)
        .action("NEW", btnNew)
        .action("UPDATE", btnUpdate)
        .action("VOID", btnVoid)
        .action("ATTACH", btnAddAttachment, btnRemoveAttachment)
        .apply();
ScreenFooter.showCompany(lblSource, poApp, psCompanyID);

//every status-changing call:
poJSON = ScreenSignals.changed(poController.SaveTransaction());
poJSON = ScreenSignals.changed(poController.ConfirmTransaction(""));

//opened from the system monitor (only when the provider claims the monitor):
public void retrieveBySystemMonitor(String fsTransNo) {
    Platform.runLater(() -> { /* OpenTransaction(fsTransNo), then load master, details, attachments, buttons like Browse */ });
}
```

Window-level keys (e.g. F5 attachments) are added only while this screen's tab is showing; never `scene.setOnKeyPressed` for the whole window.

## Footer FXML

```xml
<HBox fx:id="hbButtons" alignment="CENTER_LEFT" spacing="8.0" styleClass="screen-footer">
  <children>
    <Label fx:id="lblSource" styleClass="footer-source"/>
    <Region HBox.hgrow="ALWAYS"/>
    <Button fx:id="btnNew" styleClass="button_process" text="New" mnemonicParsing="false">
      <graphic><FontAwesomeIconView glyphName="PLUS" size="14"/></graphic>
    </Button>
    <!-- Browse, Update, Save, Cancel, Print, the screen's own buttons ... -->
    <Region styleClass="footer-divider"/>
    <Button fx:id="btnClose" styleClass="button_process" text="Close" mnemonicParsing="false">
      <graphic><FontAwesomeIconView glyphName="TIMES" size="14"/></graphic>
    </Button>
  </children>
</HBox>
```

Needs `<?import javafx.scene.layout.Region?>`, `<?import javafx.scene.layout.HBox?>` and `<?import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView?>`.

## Screen test (one per module)

- every provider entry: the controller class loads, the FXML resource exists on the classpath;
- the keys in `.withActions(...)` equal the keys of the screen's `ScreenAccess` `.action("...")` calls (read from the source);
- the provider is listed in the META-INF/services file.
