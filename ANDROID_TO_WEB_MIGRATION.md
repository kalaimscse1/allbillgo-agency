# Android-to-Web Migration Audit

## Scope and audit approach

The source of truth is `D:\RESB-PROJECT\AgencyOnline`; the target is `D:\test\allbillgo-wasm`. The Android project was read-only during this audit. Its existing worktree changes in `DayAnalysisReportScreen.kt`, `DayAnalysisPdfExport.kt`, `version.properties`, and `.idea/codeStyles/` were left untouched.

The audit inventoried all 351 Kotlin source paths, grouped screen/ViewModel/repository/model/network code, extracted all 94 routes and 448 Retrofit declarations, and inspected the authentication/session, networking, order/purchase calculation, printing, export, manifest, and Wasm architecture. This is a source inventory and initial gap analysis; it does not claim that every Android branch has been behaviorally tested.

## Android architecture and screen inventory

The Android application is a single `:app` module. `MainActivity.kt` hosts a Compose Navigation graph with 94 routes. `ui/screens` contains authentication, dashboard/profile, master data, order/sales, purchase, payment, physical stock, stock journal, reports, settings, print/template, and support screens. There are 77 ViewModels and 36 repositories; models and API payloads are in `model/` and `network/ApiService.kt`.

### All declared Android navigation routes

```text
splash, login, registration, dashboard, profile, reports, settings
form_settings, form_settings_add_edit, configuration_setting, configuration_add_edit,
form_settings_manager, tbl_settings_add_edit, customer_setting, customer_add_edit,
customer_group_setting, emp_id_setting, staff_setting, staff_add_edit, role_setting,
role_add_edit, printer_setting, printer_add_edit, tax_setting, tax_add_edit,
restaurant_profile_setting, general_settings, general_settings_add_edit, voucher_setting,
voucher_add_edit, counter_setting, counter_add_edit, unit_setting, unit_add_edit,
day_entry, modify_day_entry/{entry_no}, kitchen_category_setting, kitchen_category_add_edit,
voucher_type_setting, voucher_type_add_edit, change_password, change_company, reset_data
create_receipt, customer_payment, ledger, ledger_add_edit, group, group_add_edit,
menu_settings, menu_add_edit, menu_category_settings, menu_category_add_edit,
item_category_group_settings, item_category_group_add_edit, item_category_group_add_edit/,
menu_item_settings, menu_item_add_edit, inventory_setting, vehicle_setting,
vehicle_group_setting, godown_setting, inv_transaction, inv_transaction_setting,
scheme, scheme_details, debtor_setting, inv_area_group, inv_area, area_setting,
table_setting, debtor_add_edit, godown_add_edit, inv_area_group_add_edit,
inv_area_add_edit, inv_transaction_add_edit, scheme_add_edit, scheme_details_add_edit,
vehicle_group_add_edit, vehicle_add_edit, physical_stock, stock_journal,
stock_journal_list, support, purchase, purchase_list, purchase_return,
purchase_return_list, sales_list, sales_return, sales_return_list,
print_settings, template_screen, bluetooth
```

### Android feature and screen groups

| Android source area | Screens and business responsibilities |
|---|---|
| `screens/login`, `screens/splash`, `screens/profile` | Login, registration, OTP verification, company switching, password change, profile, session restoration |
| `screens/dashboard` | Dashboard and admin dashboard, role-dependent landing |
| `screens/masters` | Ledger/group, menu/category/item/category group, debtor and master-data editors |
| `screens/settings/common` | Customer/group, staff, role, counter, tax, unit, voucher/type, table, kitchen category, form/configuration, general settings, restaurant profile, reset |
| `screens/settings/inventory` | Godown, vehicle/group, debtor, area/group, schemes/details, transaction and inventory settings |
| `screens/order`, `screens/sales`, `screens/payment` | Receipt creation, sales edit/list, returns, customer payments; batches, barcode and serialized-item workflows |
| `screens/purchase` | Purchase create/edit/list, purchase returns, supplier and product details, receipt-image capture |
| `screens/physicalStock`, `screens/stockJournal` | Physical stock entry/edit and stock journal/list |
| `screens/reports` | Sales, purchase, inventory, category/item, profit, staff, GST B2B/B2C, HSN, day-book/day-entry and day-analysis reports |
| `screens/settings/common/printer`, `print`, `util` | Print settings/templates/preview, standard PDF print, thermal Bluetooth/USB/Wi-Fi print, PDF/Excel exports |
| `screens/support` | Support flow |

Additional Android-specific behaviors identified in the source include ML Kit barcode scanning and invoice OCR, Android camera/gallery/document launchers, Android permission prompts, and `FileProvider`-based document sharing.

## API and tenant contract inventory

`network/ApiService.kt` declares 448 Retrofit operations (232 GET, 86 POST, 73 PUT, 57 DELETE). In addition, `CountryApiService` declares two external country/state/calling-code requests and `WhatsAppApi` declares one external multipart message request. Android network setup uses Gson, OkHttp logging and a dynamic base-URL interceptor; the standard client has 120-second connect/read/write timeouts. Company-master and ordinary tenant API clients are distinct. Requests declare `X-Tenant-ID` on a large portion of tenant operations.

Endpoint families present in `ApiService.kt` (counts per family):

```text
auditing 2; auth 8; batches 5; billAmount 5; billnoid 1; branches 3;
company 3; companyMaster 4; configuration 5; customer 7; customer-details 1;
customer-groups 7; customerInfo 5; customerInfocustomerInfo 1;
day-analysis-report 2; dayClose 1; debtor 6; emp-details 1; emp-ids 6;
form-settings 6; godowns 8; gst-details 1; invDashboard 3; inventory-report 13;
inv-ledger-balance 2; inv-physical-stock 7; inv-physical-stock-product 7;
inv-transaction-details 4; inv-transactions 6; inv-transaction-settings 6;
itemDetails 4; itemMaster 17; ledger 15; logo 1; master 41; menu 37;
notify 1; print 1; printer 10; products 16; purchaseDetails 5;
purchaseReturnDetails 3; purchase-return-details 2; purchase-return-masters 1;
purchases 5; purchasesReturn 2; role 7; sales-details 5; sales-masters 4;
sales-return-details 4; sales-return-masters 3; scheme-details 6; schemes 7;
settings 58; table 15; tables 1; tmp-item-master 14; vehicle 1;
vehicle-details 6; vehicle-groups 7; vehicles 7; voucherDetails 6
```

Android default base URL is `http://72.61.172.248:5030/api/`, with the standard service able to substitute a saved base URL. The current Wasm `KtorApiClient` default is `http://72.61.172.248:5080/api/`; this mismatch is unresolved. The Wasm client also does not currently mirror all Android service contracts. Verify actual deployment and CORS/TLS configuration before changing the URL or claiming endpoint parity.

The Wasm Ktor implementation has 194 service overrides. Sales master/detail list, lookup, create, update, and detail-delete operations map to the corresponding Android `sales-masters` and `sales-details` routes; transaction settings use Android's `inv-transaction-settings/getByTransactionId/{transactionId}` route. Menu master flows now map to Android `menu`, `menu/menuItem`, `menu/itemCategory`, `menu/itemCategoryGroup`, and kitchen-category paths. Menu item import uses browser file selection and Ktor multipart; menu-item delete selects the Android batch/non-batch route based on inventory settings. Explicit unsupported operations include logout, token refresh, current-user lookup, physical-stock product lookup by stock ID, bulk physical-stock product creation, unbounded ledger entries, day-close history and lookup, stock and outstanding reports, backup status, and sync timestamp. There are further differences to verify in route, parameter, payload, and response mappings against the Android service.

## Business workflows and calculations to preserve

### Authentication and session

Android validates nonblank company/email, username, and password, looks up the company master using the company-master tenant, resolves the company master code, loads general settings, restaurant profile and inventory settings, then logs in using the resolved tenant. It stores the auth token, staff, settings, decimal places, and profile, and uses role-based landing/navigation. OTP and silent-login flows are also present. Android `SessionManager` uses `EncryptedSharedPreferences` when available and falls back to regular `SharedPreferences`.

The current Wasm login also resolves company master and loads settings/profile before login, and sends tenant/auth headers through Ktor. The web path has now been changed so it does not fill a missing response password from the typed password, sanitizes staff records on persistence and on reading legacy records, removes the duplicate access-token entry from the obsolete refresh-token key, and clears stored staff data on logout. The bearer access token remains in script-readable local storage. The backend currently has no mapped logout/current-user/token-refresh implementation; a robust HttpOnly-cookie session may require a backend contract change and must be documented rather than silently introduced.

### Sales and returns

The Android receipt flow loads transaction definitions, form settings, items, ledgers, customer/employee values, and tax rates. It maintains temporary reserved item quantities and validates selected batches and serialized product counts/IMEIs. GST supports tax-inclusive and tax-exclusive calculations, splitting CGST/SGST; transaction settings may add or subtract fixed/percentage values depending on debit/credit treatment. Sales and returns persist master/detail records and ledger postings.

The Wasm sales migration currently includes a Sales History screen with client-side date filtering, search/pagination, and bill-detail lookup; sales master/detail API and repository contracts; transaction-setting retrieval; exact endpoint mappings; and shared/tested helpers for GST, box/unit rate conversion, discounts, selected transaction-setting charges, and date-range bounds. The Ktor JSON configuration preserves Android Gson's mixed camelCase/snake_case field names, emits default-valued fields, and omits explicit nulls; focused tests cover login, transaction settings, and the sales `batchNumber` key. It does not yet include receipt creation or transaction orchestration: stock/batch/product movement, temporary-order reservation, transaction settings UI, customer/employee references, ledger postings, and partial-failure recovery remain unimplemented. The broader sales workflow is not migrated.

### Purchase, stock, and reporting

Purchase supports transaction-defined charges, supplier/cash ledger selection, batches and product details. Physical stock, inventory transactions, godowns, vehicles, schemes, and stock journal operations are represented by Android models, ViewModels, repositories and API methods. Reports include sales/purchase/inventory/GST/HSN/staff/day-analysis variants; Android exports PDF and Excel.

## Current Wasm implementation mapping

### Wasm architecture

- Shared code is in `composeApp/src/commonMain`; browser entry, JS HTTP, local storage, clipboard, and download adapters are in `wasmJsMain`.
- Navigation uses Decompose. Compose presentation state is managed by common ViewModels and Koin.
- The shared Material 3 light and dark palettes are aligned to the AllbillGo logo's navy/blue foundation with red and cyan accents; legacy screen color names remain mapped to the new brand colors, while semantic success/warning colors are preserved.
- Networking uses Ktor Client, Kotlin Serialization and a browser JS engine; tenant and bearer headers are added by `KtorApiClient`.
- Admin users can switch branches from the responsive drawer. The company-master code is persisted separately from the active branch tenant, the Android branch lookup route uses `KTS-COMPANY_MASTER`, and changing branch reloads the browser app to clear tenant-bound ViewModel state.
- Browser persistence uses local storage for session, user/settings, cached data and offline queue. Local storage is not equivalent to encrypted Android preferences.
- Build target is the Kotlin/Wasm browser executable; versions and dependencies are summarized in `BUILD_STATUS.md`.

### Existing Wasm screens

| Wasm screen group | Existing screen files | Android parity status |
|---|---|---|
| Authentication | `LoginScreen`, `RegistrationScreen`, `SplashScreen` | Basic UI exists; secure session/token lifecycle and full parity are pending |
| Shell/dashboard | `MainScreen`, `DashboardScreen` | Responsive shell and dashboard exist; permission/role parity requires verification |
| Inventory | `TransactionsScreen`, `PhysicalStockScreen`, `ProductsScreen`, `GodownsScreen` | Partial UI/API implementation; physical-stock details have unsupported API operations |
| Accounting | `LedgerScreen` (ledger masters plus existing ledger entries), `SchemesScreen`, `CustomersScreen`, `DayCloseScreen` | Ledger master CRUD and add-entry flows are mapped; unbounded ledger-entry history and day-close lookup/history remain unsupported |
| Sales | `SalesScreen` | Sales history date filtering, search, pagination, and per-bill line details are implemented; receipt creation, edits, returns, permissions, and posting workflows remain absent |
| Administration | `StaffManagementScreen`, `RoleManagementScreen`, `MenuManagementScreen`, `MenuMasterScreens` (menus, menu items, categories, category groups), `VoucherManagementScreen`, `VehicleManagementScreen`, `AreaManagementScreen`, `CounterManagementScreen` | Menu master endpoints and forms are mapped to Android contracts; live backend validation and end-to-end CRUD parity still require testing |
| Reports and system | `ReportsScreen`, `NotificationsScreen`, `BackupSyncScreen`, `SettingsScreen` | Partial; stock/outstanding reports, backup status/sync time, and full Android settings are not implemented |

The Android sales, sales-return, purchase, purchase-return, receipt/payment, stock-journal, broad report, print-template, support, and many common/inventory settings screens do not have corresponding Wasm screen flows yet. `AreaManagementScreen` still identifies group update as unimplemented; `MainScreen` contains a fallback for an unimplemented destination.

The menu migration adds separate drawer entries for Menus, Menu Items, Menu Categories, and Item Category Groups under Masters while leaving the existing inventory Products and generic Menu Management destinations intact. The new list pages support search/refresh and add/edit/delete; menu-item fields follow `TblMenuItemRequest`, and its Excel/CSV import adapts Android's document picker to a browser file input and Ktor multipart upload. Numeric response values for menu/category `order_by` and menu-item `tax_percentage` are handled by field-scoped string serializers; requests retain their Android-compatible wire representation, and global lenient JSON parsing is not enabled. The menu-item delete flow reads the active inventory settings before selecting the Android batch-specific endpoint. These screens compile and the browser tests cover wire field names and file-byte decoding, but live API behavior and the full CRUD/navigation flow have not been tested against the backend.

Ledger master management is available at the existing Ledger destination, with a Ledger Masters tab and the pre-existing Ledger Entries tab preserved. The master uses Android `master/ledger` routes, performs opening-balance create/update requests, and persists optional bank details using `master/bankDetails`. Group management is a new Groups entry under Masters and uses the Android `master/group` endpoints for group data, nature references, next code, ordering, duplicate checks, and CRUD. No Android files were modified; live API CRUD and tenant-specific responses still require backend verification.

## Android-to-browser platform mapping

| Android mechanism | Wasm/browser target | Status and constraint |
|---|---|---|
| Compose Navigation | Decompose stack/navigation | Implemented for the current subset; Android's 94 route graph is not fully represented |
| Hilt and Android ViewModels | Koin and common ViewModels | Core replacement exists; bindings and workflow parity are partial |
| Retrofit/Gson/OkHttp | Ktor Client/Kotlin Serialization | Implemented for a subset; endpoint/response differences and unsupported methods remain |
| Encrypted SharedPreferences | Browser storage plus backend session design | Current local storage is script-readable; do not persist passwords; HttpOnly-cookie support may require backend work |
| Android file/document picker | `<input type=file>`/browser file APIs | Menu-item spreadsheet import is migrated; remaining image/document workflows are pending |
| Android PDF/Excel export and `FileProvider` sharing | Browser download and print | Platform adapter exists for download, but report exports/receipt parity are not complete |
| Android `PrintManager`/PDF document | `window.print()` and browser PDF | Requires output/layout verification in supported browsers |
| Classic Bluetooth SPP, USB printer SDK, Wi-Fi thermal printing | Browser print, network printer, or backend bridge | Direct Android integration cannot be assumed to work in a browser |
| ML Kit barcode/OCR and camera intents | Browser camera APIs or supported browser libraries | Not implemented/verified |
| Android permissions/network monitor | Browser permission and online/offline APIs | Not fully migrated |
| Android locale/resource configuration | Compose/browser locale support | Partial; full setting behavior is pending |

## Testing and unresolved verification

The Wasm browser test suite passes with focused checks for password-free persisted staff records, login serialization, sales calculations/date filtering, and sales-detail wire serialization. Development and production webpack builds succeed when run separately. A headless Chrome startup smoke check rendered the Compose canvas without matching uncaught JavaScript/WebAssembly errors in captured stderr; it did not exercise navigation or live APIs. Production webpack reports a roughly 546 KiB JS bundle and 7.91 MiB Wasm binary; Gradle reports deprecated features for Gradle 9 compatibility. No evidence yet establishes full tenant-header/API integration, authentication expiration, CRUD behavior, exact business calculations beyond focused helpers, file upload/download, printing, responsive behavior, or Chrome/Edge/Firefox/Safari workflow and console cleanliness.

Release remains blocked on, at minimum:

1. Resolving the API base URL discrepancy, verifying browser CORS/TLS/tenant behavior, and agreeing on a secure browser session/token lifecycle with the backend.
2. Completing sales/billing and purchase/return workflows without replacing business logic with mock data.
3. Mapping each Android route, permission, API request/response, validation, and error state to a tested Wasm equivalent.
4. Providing browser-supported printing, file, OCR/barcode, and export behavior or documenting required external integration.
5. Running actual browser/API workflow checks and keeping development and production builds clean.
