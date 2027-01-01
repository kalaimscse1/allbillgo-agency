# Kotlin/Wasm Migration Status

## Current status

The Android source audit and initial Wasm gap analysis are complete. The Wasm application is an in-progress migration, not a production-ready equivalent of AgencyOnline. No Android source files were changed for this migration.

| Phase | Status | Evidence |
|---|---|---|
| Android project audit | Complete (static/source audit) | Single `:app` module; 351 Kotlin source files; architecture, routes, APIs, persistence, platform features, and major transaction calculations inventoried |
| Feature and screen inventory | Complete | 94 Android navigation routes and screen families documented in `ANDROID_TO_WEB_MIGRATION.md` |
| Wasm gap analysis | Complete (initial) | 27 Compose screen files, 27 main destinations, and unsupported API paths identified |
| Migration documentation | Complete (initial) | This file and `ANDROID_TO_WEB_MIGRATION.md` |
| Feature migration | In progress | Web covers a subset of administration, inventory, and accounting; sales history and calculation/API foundations are present, but receipt creation and important workflows remain absent |
| Production acceptance | Not met | No complete API/workflow/browser test suite; security and endpoint differences need resolution |

## Android source-of-truth inventory

Reference project: `D:\RESB-PROJECT\AgencyOnline`

- One Gradle module: `:app`.
- 351 Kotlin files under `app/src/main/java`: 271 UI, 45 models, 77 ViewModels, 36 repositories, 6 network, 3 print, 23 utility, 1 DI module, and 2 package-root files. (Counts overlap by package where repositories and ViewModels are under `ui`.)
- Two test sources are present, both example tests; they do not represent workflow coverage.
- `MainActivity.kt` declares 94 navigation routes, including edit/detail routes and settings/print routes.
- Android stack: Kotlin 2.0.21, AGP 8.9.2, Compose BOM 2024.10.00, compile/target SDK 35, min SDK 26, Retrofit/Gson/OkHttp, Hilt, lifecycle ViewModels/StateFlow, and Android Compose.
- `ApiService.kt` contains 448 Retrofit endpoint declarations; `CountryApiService` adds 2 external endpoints and `WhatsAppApi` adds 1 external endpoint.

### Business feature inventory

- Authentication, company/tenant lookup, registration, OTP, role-based landing, change company/password, and session restoration.
- Dashboard, company profile, staff/roles, counters, vouchers, forms/configuration, tables, tax/unit/kitchen settings, printer settings and templates, reset, and support.
- Customer/customer groups, ledger/groups/bank details, menu/category/category-group/items, scheme/details, debtor, inventory area/group, godown, vehicles/groups, batches, inventory transactions/settings, and physical stock.
- Sales receipt creation, sales listing/edit, sales returns, customer payments, bill numbering, batch selection, barcode scanning, serialized product/IMEI tracking, and temporary/reserved order quantities.
- Purchases, purchase edit/list, purchase returns, supplier selection, batch/product details, and receipt-image capture/OCR.
- Day close/entry, stock journal, sales/purchase/inventory/accounting/GST/HSN/staff reports, day analysis, PDF/Excel export, receipt printing, Bluetooth/USB/Wi-Fi thermal printing.

### Major business rules found

- Login resolves company master code, loads general/profile/inventory settings, sends that tenant to applicable API calls, and uses the first settings row.
- Sales supports inclusive/exclusive GST, CGST/SGST/IGST ledger postings, transaction-defined debit/credit and percentage charges, batch stock, reserved temporary quantities, and serial/IMEI validation.
- Purchase supports transaction-defined extra charges and debit/credit treatment, batches, product details, and supplier/cash ledger filtering.
- Android print templates preserve invoice sections, paper sizing, orientation, and thermal-printer-specific output. These are not equivalent to browser print by default.

## Existing Wasm application inventory

- `commonMain`: 84 Kotlin files; `wasmJsMain`: 9; `commonTest`: 5 (including menu-master serialization and browser-import codec tests).
- Kotlin 2.0.21, Compose Multiplatform 1.7.3, Ktor 3.0.0, Kotlin Serialization 1.7.3, Coroutines 1.8.0, Koin 4.0.0, and Decompose 3.1.0; `wasmJs` browser executable is configured.
- The 27 Compose screen files cover login/registration/splash, dashboard, sales history, inventory, products, godowns, transactions, physical stock, ledger masters and entries, ledger groups, schemes, customers, day close, reports, settings, staff, role, menu management, menu masters (menus/items/categories/category groups), voucher, vehicle, area, counter, notifications, and backup/sync.
- Shared Material 3 light/dark palettes now use the AllbillGo logo's navy/blue base with red and cyan accents. Existing screen color identifiers remain available as aliases; semantic success and warning colors remain unchanged.
- `MenuMasterScreens.kt` now adds menu group, menu item, menu category, and item-category-group management. The menu-item list includes Tamil-name search, edit/delete, a browser spreadsheet picker and multipart upload; its editor covers the Android request fields and reference lists. The existing inventory Products screen and generic Menu Management screen remain unchanged.
- The 27 main destinations are Dashboard, Sales, Inventory, Transactions, PhysicalStock, Products, Godowns, Ledger, Groups, Schemes, Customers, DayClose, Reports, Settings, MenuManagement, MenuSettings, MenuItems, MenuCategories, ItemCategoryGroups, StaffManagement, VoucherManagement, VehicleManagement, RoleManagement, AreaManagement, CounterManagement, Notifications, and BackupSync. The new Groups destination and menu destinations are nested under Masters. The Ledger destination now offers ledger master management alongside the existing ledger-entry workflow. Admin users retain the branch selector; branch changes persist the selected tenant and reload the app so view models cannot retain data from the previous tenant.
- `ApiService`/repository expose CRUD contracts across many of those features, but API declarations do not establish that every flow is complete or backend-compatible.

## API integration status

The Wasm `KtorApiClient` implements 213 `ApiService` methods. The ledger/group master flows map to Android's `master/ledger`, `master/group`, `master/bankDetails`, and `inv-ledger-balance` endpoints, including next-code/order lookup, duplicate checks, CRUD, group nature references, bank details, and opening-balance maintenance. Group and ledger master screens use the active tenant through the common `X-Tenant-ID` header. The menu masters use Android `menu`, `menu/menuItem`, `menu/itemCategory`, `menu/itemCategoryGroup`, and kitchen-category endpoints, including import and inventory-setting-dependent deletion. Sales master/detail operations map to Android `sales-masters` and `sales-details`; transaction settings use `inv-transaction-settings/getByTransactionId/{transactionId}`. Branch-list requests use the Android route and send `X-Tenant-ID: KTS-COMPANY_MASTER`; their path uses the separately persisted company-master code even after the active branch changes. Unsupported operations remain: logout, token refresh, current-user lookup, physical-stock product lookup by stock ID, bulk physical-stock product creation, ledger entries without a date range, day-close history and lookup, stock report, outstanding report, backup status, and sync timestamp. Some related methods have narrower fallbacks; see `KtorApiClient.kt`.

The Android ledger master list and form are now implemented in Wasm with search, refresh, group selection, contact/tax/address/opening-balance fields, debit/credit direction, optional bank details, active/default flags, duplicate validation, confirmation before deletion, and API-based create/update/delete. Creation maintains the opening-balance record and optional bank record; edits update those records as applicable. A separate Group destination under Masters supports search, group nature and parent selection, order, gross-profit behavior, active/default flags, CRUD, and protected default-group deletion. The prior ledger-entry list and add-entry flow remain available in the Ledger screen's second tab. Browser tests compile these screens; live server responses and end-to-end CRUD remain unverified.

The Ktor client uses Kotlin Serialization's default property names, emits default-valued fields, and omits explicit nulls to match Android's default Gson request behavior. This preserves the models' existing mixture of camelCase and snake_case wire keys. Focused tests cover login, transaction settings, and sales-detail naming. Shared calculation helpers cover inclusive/exclusive GST, box/unit rate conversion and discounts, and selected transaction-setting charges (including percentage calculations and debit/credit direction). These foundations are covered by common browser tests; they are not a completed sales transaction workflow.

The Sales History screen now loads sales masters, supports date-range filtering, client-side search and pagination, and fetches line details on selection. It is reachable from the responsive navigation drawer. It does not create, edit, return, or post sales transactions.

The Android menu master slice now has four drawer destinations under Masters: Menus, Menu Items, Menu Categories, and Item Category Groups. Their responsive list screens support search, refresh, active status, add/edit dialogs, validation, duplicate checks, confirmation before deletion, and the Android endpoint/field names. Menu-item import uses a browser file picker and sends the selected Excel/CSV bytes through the existing Ktor client as multipart; deletion first reads inventory settings and chooses the same batch-dependent endpoint as Android. These workflows compile and are covered by browser tests for payload wire names and file-byte decoding. Live backend behavior, CORS, and tenant-specific API responses have not been verified.

Menu responses that return numeric `order_by` and `tax_percentage` values are decoded as strings at those response fields only, preserving the existing model and request wire format without enabling lenient parsing globally.

The Android default API base is `http://72.61.172.248:5030/api/`; the Wasm client currently defaults to `http://72.61.172.248:5080/api/`. This difference is unresolved and must be confirmed against the deployed backend before claiming API parity. Browser CORS, TLS, and real-device/server behavior have not been verified.

## Security and browser-platform blockers

- The Wasm login no longer copies or persists the entered password. Persisted staff records are sanitized on write and legacy records are sanitized on read; the obsolete duplicate `refresh_token` storage key is removed. The bearer access token still uses script-readable local storage, so stronger session protection requires a reviewed browser/backend design.
- Browser local storage is script-readable. A backend-supported HttpOnly/Secure/SameSite cookie or another reviewed session design is required for stronger session protection. Do not silently alter the existing backend contract.
- Android uses encrypted SharedPreferences with a regular-preferences fallback; this encryption behavior is not available in the browser implementation.
- Android's direct Bluetooth/USB printer integration is platform-specific. Browser printing/download can replace document workflows, but direct thermal-printer access requires an explicitly supported browser/network-printing/backend path.
- Android camera barcode scanning and OCR use ML Kit; the menu-item barcode field is editable, but camera scanning and OCR browser replacements are not yet integrated.
- Menu-item Excel/CSV import now uses browser file selection; other Android file imports, image capture/upload, PDFs, and Excel exports still require browser alternatives and workflow testing.

## Tests and builds

- `:composeApp:wasmJsBrowserTest` passes with focused coverage for password-free persisted staff records, company-master code retention, deduplicated branch options, Android Gson-compatible request serialization (mixed-case login/transaction-setting keys, menu-item snake_case keys, numeric menu/category `order_by` and menu-item `tax_percentage` response decoding, default-valued fields, and explicit-null omission), imported-file byte decoding, sales GST/row/transaction-charge calculations, inclusive sales date filtering, and the sales-detail `batchNumber` wire key. The logo theme and new ledger/group screens compile in the browser test target. API contract, live tenant-header, full backend CRUD behavior, purchase math, printing, and responsive browser-flow coverage is absent.
- `:composeApp:wasmJsBrowserDevelopmentWebpack` and `:composeApp:wasmJsBrowserProductionWebpack` each completed successfully when run separately after the ledger/group master update. Running both webpack tasks in a single Gradle invocation failed Gradle's implicit dependency validation due to shared generated output; separate invocations avoid the conflict. Production webpack reports the JavaScript bundle at about 547 KiB and the Wasm binary at about 7.91 MiB; Gradle also reports deprecated features for Gradle 9 compatibility.
- Headless Chrome loaded the development page and rendered the Compose canvas; no uncaught JavaScript/WebAssembly error signatures were found in captured Chrome stderr. The PWA install banner appeared as configured. This was a startup smoke check, not a workflow or live-API test.
- No complete end-to-end API, navigation, validation, CRUD, responsive, or multi-browser test pass has been demonstrated.

## Next implementation order

1. Confirm the API base URL, CORS/TLS, tenant behavior, endpoint contracts, and a backend-supported secure browser session/token lifecycle; do not treat an access token as a refresh token.
2. Implement and verify the missing sales receipt workflow, including transaction-defined settings, stock/batch/product movements, ledger/customer/employee postings, and failure handling.
3. Migrate purchase/returns, remaining reports and master/settings screens, image/OCR functions, and print/download behavior in small verified increments.
4. Add focused contract/workflow tests and update this status only after each feature is actually implemented and tested.
