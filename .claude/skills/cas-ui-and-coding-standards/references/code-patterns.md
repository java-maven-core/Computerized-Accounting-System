# Code patterns (controllers, models, validators, poms)

## Module layout

```
ph.com.guanzongroup.cas.<module>
  controller/   transactions and parameters (extend appdriver Transaction / Parameter)
  model/        Model_<Table> (extend appdriver services.Model)
  validator/    one shared validator per family + factory by industry
  status/       status codes and static data
  services/     <Module>Models / <Module>Controllers factories
  utility/      Results, report viewers, small helpers
  hook/         interfaces found with ServiceLoader (to break module cycles)
  ui/           screen controllers + <Module>Screens provider + screen holder
  ui/model/     table row models
  ui/utility/   JFXUtil, SearchFields, EnterSearch, ScreenShortcuts, AutoSuggest
resources/ph/com/guanzongroup/cas/<module>/ui/*.fxml, .../css/StyleSheet.css + Tables.css + search-field.png
```

## Factories and holders

- `<Module>Models` / `<Module>Controllers` return a **new object per call**, with the same method names as the old factories (`ParamControllers.Measurement()`, ...), the same setup (application driver, branch, `setVerifyEntryNo(true)`, `setWithParent(false)`, log wrapper). Do not call `newRecord()` in the factory unless the old one did and a caller relies on it.
- A screen keeps **one** controller for its lifetime through a holder class (`ui.<Module>ScreenControllers`), because the factory gives a new one each call.

## Lazy reference records (models)

A related record is built and opened only when its accessor is called. Reference tables (Branch, Industry, Category, Company, Term, Client_Master, Brand, Color, Model, Measure, Account_Chart, ...) are cached in `ReferenceCache`; transaction records (inventory, stock requests, PO, quotations, payee, other documents) are never cached.

```java
private Model_Branch poBranch;                  //not built in initialize()

public Model_Branch Branch() throws GuanzonException, SQLException {
    if (poBranch == null) {
        poBranch = new ParamModels(poGRider).Branch();
    }
    return ModelReferences.load(poBranch, ModelReferences.text(getValue("sBranchCd")),
            "Branch", Model_Branch::getBranchCode);  //null table name = not cached
}
```

`ModelReferences.load`: empty id → initialize and return; already holding the id → return; cached → load from cache; else `openRecord`, cache on success (reference tables), initialize on failure. A parameter controller drops its cache entry in `saveComplete()`: `ReferenceCache.invalidate("Branch", poModel.getBranchCode())`. Never call a lazy accessor in a loop over list rows (N+1); lists use one join query.

## Transactions

- A shared abstract base per family (e.g. `QuotationTransaction`, `PurchaseOrder`) holds New / Open / Update / Save, searches, filters, audit and attachments; industries subclass it with hooks (`prepareIndustrySave`, `saveIndustryRecords`, `resetOthers`, `initOthers`, `prepareStatusChange`, `processStatusChange`).
- Status procedures go through one template, e.g. `changeStatus(status, remarks, event, successMessage, passParent, isReturn)`; each public procedure (`ConfirmTransaction`, `VoidTransaction`, ...) stays with its name and signature and becomes a one-line call.
- Approvals: an encoder's restricted change asks for an approving officer (`seekApproval`); after the officer signs in, check that officer's authority.

## Validators

- Identical industry copies → one shared validator with hooks (`validateNew`, `isSourceRequired()`, `validateConfirmed()`); a real difference is a small subclass.
- The factory keeps its name and the same industry codes; an unknown industry gets the shared rules (old factories returned null), unless that would change behaviour a caller relies on (then keep it and note it).
- Status-change rules live in the validator: `validateStatusChange(current, new)`.

## Hooks (no module cycles)

The lower module defines the interface and looks implementations up with `ServiceLoader`; the higher module implements it and registers it in `META-INF/services`. The hook runs inside the caller's database transaction; an error rolls it back. If no implementation is registered, the caller stops with a clear message instead of doing half the work.

## Database writes

Writes go through `poGRider.executeQuery(sql, table, branch, "", "")` inside `beginTrans` / `commitTrans` so they are logged for replication. Every sign-in (`logUser`) has a matching `logoutUser()`; tools that only need a connection do not sign in.

## Poms (library module)

```xml
<properties>
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  <maven.compiler.release>21</maven.compiler.release>
</properties>
<dependencies>
  <dependency><groupId>ph.com.guanzongroup</groupId><artifactId>appdriver-agent</artifactId><version>0.3-SNAPSHOT</version></dependency>
  <!-- screens: optional so library users do not inherit them -->
  <dependency><groupId>org.openjfx</groupId><artifactId>javafx-controls</artifactId><version>21.0.5</version><optional>true</optional></dependency>
  <dependency><groupId>org.openjfx</groupId><artifactId>javafx-fxml</artifactId><version>21.0.5</version><optional>true</optional></dependency>
  <dependency><groupId>de.jensd</groupId><artifactId>fontawesomefx-fontawesome</artifactId><version>4.7.0-9.1.2</version><optional>true</optional></dependency>
  <dependency><groupId>org.apache.pdfbox</groupId><artifactId>pdfbox</artifactId><version>2.0.29</version><optional>true</optional></dependency>
  <!-- tests -->
  <dependency><groupId>junit</groupId><artifactId>junit</artifactId><version>4.13.1</version><scope>test</scope></dependency>
  <dependency><groupId>org.mockito</groupId><artifactId>mockito-core</artifactId><version>5.7.0</version><scope>test</scope></dependency>
</dependencies>
```

cas-app declares the non-optional JavaFX, FontAwesomeFX, jfoenix 9.0.10 and every module it shows.

## Tests

Unit tests run without a database: Mockito (inline mocking is the default in Mockito 5), map-backed model mocks, an in-memory ResultSet, controllers with the framework calls replaced (`Test<Controller>` subclasses). JaCoCo where a coverage floor is agreed. Integration tests are `*IT`, run with `mvn verify -D<module>.it.config=<test config folder>`, skipped without it.
