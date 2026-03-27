package com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.customer


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yunusemireskikara.shoptrackcrm.data.model.model.Customer
import com.yunusemireskikara.shoptrackcrm.data.model.model.Transaction
import com.yunusemireskikara.shoptrackcrm.data.model.repository.CustomerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch

class CustomerViewModel : ViewModel() {

    private val repository = CustomerRepository()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers = _customers.asStateFlow()
    
    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun clearError() {
        _error.value = null
    }

    fun loadCustomerById(id: String) {
        viewModelScope.launch {
            repository.getCustomerById(id)
                .catch { e ->
                    _error.value = "Müşteri bilgileri yüklenirken hata: ${getErrorMessage(e)}"
                }
                .collect {
                    _selectedCustomer.value = it
                }
        }
    }
    
    fun loadCustomers() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _customers.value = repository.getCustomers()
            } catch (e: Exception) {
                _error.value = "Müşteriler yüklenirken hata: ${getErrorMessage(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addCustomer(
        name: String,
        phone: String,
        note: String
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val customer = Customer(
                    name = name,
                    phone = phone,
                    note = note,
                    totalDebt = 0.0
                )
                repository.addCustomer(customer)
                loadCustomers()
            } catch (e: Exception) {
                _error.value = "Müşteri eklenirken hata: ${getErrorMessage(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.updateCustomer(customer)
                loadCustomers()
                _selectedCustomer.value = customer
            } catch (e: Exception) {
                _error.value = "Müşteri güncellenirken hata: ${getErrorMessage(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteCustomer(customerId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.deleteCustomer(customerId)
                loadCustomers()
                onDeleted()
            } catch (e: Exception) {
                _error.value = "Müşteri silinirken hata: ${getErrorMessage(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loadTransactions(customerId: String) {
        viewModelScope.launch {
            repository.getTransactions(customerId)
                .catch { e ->
                    _error.value = "İşlemler yüklenirken hata: ${getErrorMessage(e)}"
                }
                .collect {
                    _transactions.value = it
                }
        }
    }
    
    fun addDebt(customerId: String, amount: Double, description: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.addTransaction(customerId, amount, description)
                loadCustomerById(customerId)
                loadTransactions(customerId)
            } catch (e: Exception) {
                _error.value = "Borç eklenirken hata: ${getErrorMessage(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addPayment(customerId: String, amount: Double, description: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.addTransaction(customerId, -amount, description)
                loadCustomerById(customerId)
                loadTransactions(customerId)
            } catch (e: Exception) {
                _error.value = "Ödeme eklenirken hata: ${getErrorMessage(e)}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun getErrorMessage(exception: Throwable): String {
        val message = exception.message ?: "Bilinmeyen hata"
        return when {
            message.contains("PERMISSION_DENIED") -> {
                "Firestore API etkinleştirilmemiş. " +
                "Lütfen Firebase Console'da Firestore'u etkinleştirin: " +
                "https://console.firebase.google.com/project/shoptrackcrm/firestore"
            }
            message.contains("API has not been used") || message.contains("disabled") -> {
                "Firestore API etkinleştirilmemiş. " +
                "Lütfen şu linkten etkinleştirin: " +
                "https://console.developers.google.com/apis/api/firestore.googleapis.com/overview?project=shoptrackcrm"
            }
            message.contains("network") || message.contains("internet") -> {
                "İnternet bağlantısı yok. Lütfen bağlantınızı kontrol edin."
            }
            else -> message
        }
    }
}
