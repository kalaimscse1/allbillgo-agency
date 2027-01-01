package com.resb.agencyonline.presentation.navigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.navigate
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.router.stack.replaceCurrent
import com.arkivanov.decompose.value.Value

sealed interface AppDestination {
    data object Splash : AppDestination { operator fun invoke() = this }
    data object Login : AppDestination { operator fun invoke() = this }
    data object Registration : AppDestination { operator fun invoke() = this }
    data object Main : AppDestination { operator fun invoke() = this }
}

sealed interface MainDestination {
    data object Dashboard : MainDestination { operator fun invoke() = this }
    data object Sales : MainDestination { operator fun invoke() = this }
    data object SalesEntry : MainDestination { operator fun invoke() = this }
    data object PurchaseEntry : MainDestination { operator fun invoke() = this }
    data object Inventory : MainDestination { operator fun invoke() = this }
    data object Transactions : MainDestination { operator fun invoke() = this }
    data object PhysicalStock : MainDestination { operator fun invoke() = this }
    data object Products : MainDestination { operator fun invoke() = this }
    data object Godowns : MainDestination { operator fun invoke() = this }
    data object Ledger : MainDestination { operator fun invoke() = this }
    data object Groups : MainDestination { operator fun invoke() = this }
    data object Schemes : MainDestination { operator fun invoke() = this }
    data object Customers : MainDestination { operator fun invoke() = this }
    data object DayClose : MainDestination { operator fun invoke() = this }
    data object Reports : MainDestination { operator fun invoke() = this }
    data object Settings : MainDestination { operator fun invoke() = this }
    data object MenuManagement : MainDestination { operator fun invoke() = this }
    data object MenuSettings : MainDestination { operator fun invoke() = this }
    data object MenuItems : MainDestination { operator fun invoke() = this }
    data object MenuCategories : MainDestination { operator fun invoke() = this }
    data object ItemCategoryGroups : MainDestination { operator fun invoke() = this }
    data object StaffManagement : MainDestination { operator fun invoke() = this }
    data object VoucherManagement : MainDestination { operator fun invoke() = this }
    data object VehicleManagement : MainDestination { operator fun invoke() = this }
    data object RoleManagement : MainDestination { operator fun invoke() = this }
    data object AreaManagement : MainDestination { operator fun invoke() = this }
    data object CounterManagement : MainDestination { operator fun invoke() = this }
    data object Notifications : MainDestination { operator fun invoke() = this }
    data object BackupSync : MainDestination { operator fun invoke() = this }
}

internal fun <T> stackAfterDestinationSelection(stack: List<T>, destination: T): List<T> {
    if (stack.lastOrNull() == destination) return stack

    val existingIndex = stack.indexOfLast { it == destination }
    return if (existingIndex >= 0) stack.take(existingIndex + 1) else stack + destination
}

class AppNavigator(componentContext: ComponentContext) {
    private val navigation = StackNavigation<AppDestination>()
    val router: StackNavigation<AppDestination> = navigation
    val childStack: Value<ChildStack<AppDestination, AppChild>> =
        componentContext.childStack(
            source = navigation,
            serializer = null,
            initialConfiguration = AppDestination.Splash,
            handleBackButton = true,
        ) { destination, childContext ->
            when (destination) {
                AppDestination.Splash -> SplashComponent(childContext)
                AppDestination.Login -> LoginComponent(childContext)
                AppDestination.Registration -> RegistrationComponent(childContext)
                AppDestination.Main -> MainComponent(childContext)
            }
        }

    sealed interface AppChild
    sealed interface MainChild {
        val destination: MainDestination
    }

    class SplashComponent(componentContext: ComponentContext) :
        AppChild, ComponentContext by componentContext

    class LoginComponent(componentContext: ComponentContext) :
        AppChild, ComponentContext by componentContext

    class RegistrationComponent(componentContext: ComponentContext) :
        AppChild, ComponentContext by componentContext

    class MainComponent(componentContext: ComponentContext) :
        AppChild, ComponentContext by componentContext {
        private val navigation = StackNavigation<MainDestination>()
        private val router: StackNavigation<MainDestination> = navigation
        val childStack: Value<ChildStack<MainDestination, MainChild>> =
            componentContext.childStack(
                source = navigation,
                serializer = null,
                initialConfiguration = MainDestination.Dashboard,
                handleBackButton = true,
            ) { destination, childContext ->
                when (destination) {
                    MainDestination.Dashboard -> DashboardComponent(childContext)
                    MainDestination.Sales -> SalesComponent(childContext)
                    MainDestination.SalesEntry -> SalesEntryComponent(childContext)
                    MainDestination.PurchaseEntry -> PurchaseEntryComponent(childContext)
                    MainDestination.Inventory -> InventoryComponent(childContext)
                    MainDestination.Transactions -> TransactionsComponent(childContext)
                    MainDestination.PhysicalStock -> PhysicalStockComponent(childContext)
                    MainDestination.Products -> ProductsComponent(childContext)
                    MainDestination.Godowns -> GodownsComponent(childContext)
                    MainDestination.Ledger -> LedgerComponent(childContext)
                    MainDestination.Groups -> GroupsComponent(childContext)
                    MainDestination.Schemes -> SchemesComponent(childContext)
                    MainDestination.Customers -> CustomersComponent(childContext)
                    MainDestination.DayClose -> DayCloseComponent(childContext)
                    MainDestination.Reports -> ReportsComponent(childContext)
                    MainDestination.Settings -> SettingsComponent(childContext)
                    MainDestination.MenuManagement -> MenuManagementComponent(childContext)
                    MainDestination.MenuSettings -> MenuSettingsComponent(childContext)
                    MainDestination.MenuItems -> MenuItemsComponent(childContext)
                    MainDestination.MenuCategories -> MenuCategoriesComponent(childContext)
                    MainDestination.ItemCategoryGroups -> ItemCategoryGroupsComponent(childContext)
                    MainDestination.StaffManagement -> StaffManagementComponent(childContext)
                    MainDestination.VoucherManagement -> VoucherManagementComponent(childContext)
                    MainDestination.VehicleManagement -> VehicleManagementComponent(childContext)
                    MainDestination.RoleManagement -> RoleManagementComponent(childContext)
                    MainDestination.AreaManagement -> AreaManagementComponent(childContext)
                    MainDestination.CounterManagement -> CounterManagementComponent(childContext)
                    MainDestination.Notifications -> NotificationsComponent(childContext)
                    MainDestination.BackupSync -> BackupSyncComponent(childContext)
                }
            }

        fun navigateTo(destination: MainDestination) {
            router.navigate { stack -> stackAfterDestinationSelection(stack, destination) }
        }

        fun pop() {
            router.pop()
        }

        fun popTo(destination: MainDestination) {
            router.navigate { stack ->
                val destinationIndex = stack.indexOfLast { it == destination }
                if (destinationIndex >= 0) stack.take(destinationIndex + 1) else stack
            }
        }

        fun replace(destination: MainDestination) {
            router.replaceCurrent(destination)
        }
    }

    class DashboardComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Dashboard
    }
    class SalesComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Sales
    }
    class SalesEntryComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.SalesEntry
    }
    class PurchaseEntryComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.PurchaseEntry
    }
    class InventoryComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Inventory
    }
    class TransactionsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Transactions
    }
    class PhysicalStockComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.PhysicalStock
    }
    class ProductsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Products
    }
    class GodownsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Godowns
    }
    class LedgerComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Ledger
    }
    class GroupsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Groups
    }
    class SchemesComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Schemes
    }
    class CustomersComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Customers
    }
    class DayCloseComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.DayClose
    }
    class ReportsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Reports
    }
    class SettingsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Settings
    }
    class MenuManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.MenuManagement
    }
    class MenuSettingsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.MenuSettings
    }
    class MenuItemsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.MenuItems
    }
    class MenuCategoriesComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.MenuCategories
    }
    class ItemCategoryGroupsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.ItemCategoryGroups
    }
    class StaffManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.StaffManagement
    }
    class VoucherManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.VoucherManagement
    }
    class VehicleManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.VehicleManagement
    }
    class RoleManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.RoleManagement
    }
    class AreaManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.AreaManagement
    }
    class CounterManagementComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.CounterManagement
    }
    class NotificationsComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.Notifications
    }
    class BackupSyncComponent(componentContext: ComponentContext) :
        MainChild, ComponentContext by componentContext {
        override val destination = MainDestination.BackupSync
    }
}
