package com.kebulalfarid.management.ui.owner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.owner.*
import kotlinx.coroutines.launch

class OwnerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OwnerRepository(OwnerApiClient.create(application))

    private val _periodFilter = MutableLiveData(OwnerPeriodFilter.defaultMonth())
    val periodFilter: LiveData<OwnerPeriodFilter> = _periodFilter

    private val _dashboardState = MutableLiveData<OwnerUiState<OwnerDashboardData>>()
    val dashboardState: LiveData<OwnerUiState<OwnerDashboardData>> = _dashboardState

    private val _productionState = MutableLiveData<OwnerUiState<OwnerProductionData>>()
    val productionState: LiveData<OwnerUiState<OwnerProductionData>> = _productionState

    private val _inventoryState = MutableLiveData<OwnerUiState<OwnerInventoryData>>()
    val inventoryState: LiveData<OwnerUiState<OwnerInventoryData>> = _inventoryState

    private val _movementsState = MutableLiveData<OwnerUiState<OwnerStockMovementsData>>()
    val movementsState: LiveData<OwnerUiState<OwnerStockMovementsData>> = _movementsState

    private val _minStockState = MutableLiveData<OwnerUiState<OwnerMinStockData>>()
    val minStockState: LiveData<OwnerUiState<OwnerMinStockData>> = _minStockState

    private val _salesSummaryState = MutableLiveData<OwnerUiState<OwnerSalesSummaryData>>()
    val salesSummaryState: LiveData<OwnerUiState<OwnerSalesSummaryData>> = _salesSummaryState

    private val _transactionsState = MutableLiveData<OwnerUiState<OwnerTransactionsData>>()
    val transactionsState: LiveData<OwnerUiState<OwnerTransactionsData>> = _transactionsState

    private val _salesProductsState = MutableLiveData<OwnerUiState<OwnerSalesProductsData>>()
    val salesProductsState: LiveData<OwnerUiState<OwnerSalesProductsData>> = _salesProductsState

    private val _financeSummaryState = MutableLiveData<OwnerUiState<OwnerFinanceSummaryData>>()
    val financeSummaryState: LiveData<OwnerUiState<OwnerFinanceSummaryData>> = _financeSummaryState

    private val _financeIncomeState = MutableLiveData<OwnerUiState<OwnerFinanceIncomeData>>()
    val financeIncomeState: LiveData<OwnerUiState<OwnerFinanceIncomeData>> = _financeIncomeState

    private val _financeExpensesState = MutableLiveData<OwnerUiState<OwnerFinanceExpensesData>>()
    val financeExpensesState: LiveData<OwnerUiState<OwnerFinanceExpensesData>> = _financeExpensesState

    private val _profileState = MutableLiveData<OwnerUiState<OwnerProfileData>>()
    val profileState: LiveData<OwnerUiState<OwnerProfileData>> = _profileState

    private val _exportState = MutableLiveData<OwnerUiState<OwnerExportResult>?>()
    val exportState: LiveData<OwnerUiState<OwnerExportResult>?> = _exportState

    private val _logoutDone = MutableLiveData<Boolean>()
    val logoutDone: LiveData<Boolean> = _logoutDone

    fun setPeriodFilter(newFilter: OwnerPeriodFilter) {
        _periodFilter.value = newFilter
    }

    fun resetPeriodFilter() {
        _periodFilter.value = OwnerPeriodFilter.defaultMonth()
    }

    fun currentFilter(): OwnerPeriodFilter = _periodFilter.value ?: OwnerPeriodFilter.defaultMonth()

    fun loadDashboard() {
        _dashboardState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getDashboard(currentFilter()).fold(
                onSuccess = { _dashboardState.postValue(OwnerUiState.Success(it)) },
                onFailure = { _dashboardState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat dashboard")) }
            )
        }
    }

    fun loadProduction(search: String? = null) {
        _productionState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getProduction(currentFilter(), search).fold(
                onSuccess = { data ->
                    if (data.history.isEmpty()) {
                        _productionState.postValue(OwnerUiState.Empty("Belum terdapat riwayat produksi pada periode ini."))
                    } else {
                        _productionState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _productionState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat produksi")) }
            )
        }
    }

    fun loadInventory(search: String? = null) {
        _inventoryState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getInventory(search).fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _inventoryState.postValue(OwnerUiState.Empty("Tidak ditemukan data bahan baku."))
                    } else {
                        _inventoryState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _inventoryState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat bahan baku")) }
            )
        }
    }

    fun loadInventoryMovements(search: String? = null) {
        _movementsState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getInventoryMovements(currentFilter(), search).fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _movementsState.postValue(OwnerUiState.Empty("Belum terdapat riwayat mutasi stok pada periode ini."))
                    } else {
                        _movementsState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _movementsState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat mutasi stok")) }
            )
        }
    }

    fun loadMinimumStock() {
        _minStockState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getMinimumStock().fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _minStockState.postValue(OwnerUiState.Empty("Semua stok bahan baku dalam kondisi aman."))
                    } else {
                        _minStockState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _minStockState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat stok minimum")) }
            )
        }
    }

    fun loadSalesSummary() {
        _salesSummaryState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getSalesSummary(currentFilter()).fold(
                onSuccess = { _salesSummaryState.postValue(OwnerUiState.Success(it)) },
                onFailure = { _salesSummaryState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat ringkasan penjualan")) }
            )
        }
    }

    fun loadTransactions(search: String? = null) {
        _transactionsState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getSalesTransactions(currentFilter(), search).fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _transactionsState.postValue(OwnerUiState.Empty("Belum terdapat data transaksi pada periode ini."))
                    } else {
                        _transactionsState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _transactionsState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat transaksi")) }
            )
        }
    }

    fun loadSalesProducts(search: String? = null) {
        _salesProductsState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getSalesProducts(currentFilter(), search).fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _salesProductsState.postValue(OwnerUiState.Empty("Belum terdapat data menu terjual pada periode ini."))
                    } else {
                        _salesProductsState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _salesProductsState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat rincian menu")) }
            )
        }
    }

    fun loadFinanceSummary() {
        _financeSummaryState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getFinanceSummary(currentFilter()).fold(
                onSuccess = { _financeSummaryState.postValue(OwnerUiState.Success(it)) },
                onFailure = { _financeSummaryState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat ringkasan keuangan")) }
            )
        }
    }

    fun loadFinanceIncome(search: String? = null) {
        _financeIncomeState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getFinanceIncome(currentFilter(), search).fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _financeIncomeState.postValue(OwnerUiState.Empty("Belum terdapat data pemasukan pada periode ini."))
                    } else {
                        _financeIncomeState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _financeIncomeState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat pemasukan")) }
            )
        }
    }

    fun loadFinanceExpenses(search: String? = null) {
        _financeExpensesState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getFinanceExpenses(currentFilter(), search).fold(
                onSuccess = { data ->
                    if (data.items.isEmpty()) {
                        _financeExpensesState.postValue(OwnerUiState.Empty("Belum terdapat data pengeluaran pada periode ini."))
                    } else {
                        _financeExpensesState.postValue(OwnerUiState.Success(data))
                    }
                },
                onFailure = { _financeExpensesState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat pengeluaran")) }
            )
        }
    }

    fun loadProfile() {
        _profileState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.getProfile().fold(
                onSuccess = { _profileState.postValue(OwnerUiState.Success(it)) },
                onFailure = { _profileState.postValue(OwnerUiState.Error(it.message ?: "Gagal memuat profil")) }
            )
        }
    }

    fun exportReport(type: String, format: String) {
        _exportState.value = OwnerUiState.Loading
        viewModelScope.launch {
            repository.downloadExport(getApplication(), type, format, currentFilter()).fold(
                onSuccess = { _exportState.postValue(OwnerUiState.Success(it)) },
                onFailure = { _exportState.postValue(OwnerUiState.Error(it.message ?: "Export gagal")) }
            )
        }
    }

    fun clearExportState() {
        _exportState.value = null
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { repository.logout() }
            _logoutDone.postValue(true)
        }
    }
}
