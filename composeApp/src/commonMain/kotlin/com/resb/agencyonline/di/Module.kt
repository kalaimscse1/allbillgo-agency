package com.resb.agencyonline.di

import com.resb.agencyonline.core.network.KtorApiClient
import com.resb.agencyonline.core.storage.PlatformSessionManager
import com.resb.agencyonline.core.storage.SessionManager
import com.resb.agencyonline.data.api.ApiService
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.ApiRepositoryImpl
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.LocalRepositoryImpl
import com.resb.agencyonline.presentation.viewmodel.*
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.dsl.module

// Main application module
val appModule = module {
    // Core services
    single<SessionManager> { PlatformSessionManager() }
    single<ApiService> { KtorApiClient(sessionManager = get()) }

    // Repositories
    single<ApiRepository> { ApiRepositoryImpl(apiService = get()) }
    single<LocalRepository> { LocalRepositoryImpl(sessionManager = get()) }

    // ViewModels
    factory { SplashViewModel(apiRepository = get(), localRepository = get()) }
    factory { LoginViewModel(apiRepository = get(), localRepository = get()) }
    factory { DashboardViewModel(apiRepository = get(), localRepository = get()) }
    factory { SalesViewModel(apiRepository = get(), localRepository = get()) }
    factory { PurchaseEntryViewModel(apiRepository = get(), localRepository = get()) }
    factory { InventoryViewModel(apiRepository = get(), localRepository = get()) }
    factory { TransactionViewModel(apiRepository = get(), localRepository = get()) }
    factory { PhysicalStockViewModel(apiRepository = get(), localRepository = get()) }
    factory { ProductViewModel(apiRepository = get(), localRepository = get()) }
    factory { GodownViewModel(apiRepository = get(), localRepository = get()) }
    factory { LedgerViewModel(apiRepository = get(), localRepository = get()) }
    factory { LedgerMasterViewModel(apiRepository = get(), localRepository = get()) }
    factory { SchemeViewModel(apiRepository = get(), localRepository = get()) }
    factory { CustomerViewModel(apiRepository = get(), localRepository = get()) }
    factory { DayCloseViewModel(apiRepository = get(), localRepository = get()) }
    factory { SettingsViewModel(apiRepository = get(), localRepository = get()) }
    factory { ReportViewModel(apiRepository = get(), localRepository = get()) }
    factory { StaffViewModel(apiRepository = get(), localRepository = get()) }
    factory { MenuViewModel(apiRepository = get(), localRepository = get()) }
    factory { MenuMasterViewModel(apiRepository = get(), localRepository = get()) }
    factory { VoucherViewModel(apiRepository = get(), localRepository = get()) }
    factory { VehicleViewModel(apiRepository = get(), localRepository = get()) }
    factory { RoleViewModel(apiRepository = get(), localRepository = get()) }
    factory { AreaViewModel(apiRepository = get(), localRepository = get()) }
    factory { CounterViewModel(apiRepository = get(), localRepository = get()) }
    factory { NotificationViewModel(apiRepository = get(), localRepository = get()) }
    factory { BackupViewModel(apiRepository = get(), localRepository = get()) }
}

// Function to start Koin
fun startKoin() {
    org.koin.core.context.startKoin {
        modules(appModule)
    }
}

// Extension to get Koin scope
val Scope.viewModels: Scope get() = this
