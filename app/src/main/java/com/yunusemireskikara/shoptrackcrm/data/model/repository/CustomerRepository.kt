package com.yunusemireskikara.shoptrackcrm.data.model.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.yunusemireskikara.shoptrackcrm.data.model.model.Customer
import com.yunusemireskikara.shoptrackcrm.data.model.model.Transaction
import com.yunusemireskikara.shoptrackcrm.data.model.remote.FirebaseService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await


class CustomerRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val customersRef = firestore.collection("customers")
    private val auth = FirebaseAuth.getInstance()

    private fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: throw IllegalStateException("Kullanıcı giriş yapmamış")
    }

    suspend fun addCustomer(customer: Customer) {
        val userId = getCurrentUserId()
        val doc = customersRef.document()
        val newCustomer = customer.copy(id = doc.id, userId = userId)
        doc.set(newCustomer).await()
    }

    suspend fun updateCustomer(customer: Customer) {
        val userId = getCurrentUserId()
        if (customer.userId != userId) throw IllegalStateException("Bu müşteriyi güncelleme yetkiniz yok")
        customersRef.document(customer.id).set(customer).await()
    }

    suspend fun deleteCustomer(customerId: String) {
        val userId = getCurrentUserId()
        val ref = customersRef.document(customerId)
        val snapshot = ref.get().await()
        val customer = snapshot.toObject(Customer::class.java)
        if (customer == null || customer.userId != userId) throw IllegalStateException("Bu müşteriyi silme yetkiniz yok")
        // Silme: önce işlemler alt koleksiyonunu temizle
        val txCollection = ref.collection("transactions").get().await()
        txCollection.documents.forEach { it.reference.delete() }
        ref.delete().await()
    }
    
    fun getCustomerById(id: String): Flow<Customer?> = callbackFlow {
        val userId = getCurrentUserId()
        val ref = FirebaseService.firestore
            .collection("customers")
            .document(id)

        val listener = ref.addSnapshotListener { snapshot, _ ->
            val customer = snapshot?.toObject(Customer::class.java)
            // Sadece kendi müşterisini görebilir
            if (customer != null && customer.userId == userId) {
                trySend(customer)
            } else {
                trySend(null)
            }
        }

        awaitClose { listener.remove() }
    }
    
    suspend fun getCustomers(): List<Customer> {
        val userId = getCurrentUserId()
        // Sadece kullanıcının kendi müşterilerini getir
        return customersRef
            .whereEqualTo("userId", userId)
            .get()
            .await()
            .toObjects(Customer::class.java)
    }
    suspend fun addTransaction(
        customerId: String,
        amount: Double,
        description: String
    ) {
        val userId = getCurrentUserId()
        val customerRef = FirebaseService.firestore
            .collection("customers")
            .document(customerId)

        FirebaseService.firestore.runTransaction { transaction ->
            val snapshot = transaction.get(customerRef)
            val customer = snapshot.toObject(Customer::class.java)
            
            // Güvenlik kontrolü: Sadece kendi müşterisine işlem ekleyebilir
            if (customer == null || customer.userId != userId) {
                throw IllegalStateException("Bu müşteriye erişim yetkiniz yok")
            }
            
            val currentDebt = snapshot.getDouble("totalDebt") ?: 0.0
            val newDebt = currentDebt + amount

            transaction.update(customerRef, "totalDebt", newDebt)

            val txRef = customerRef
                .collection("transactions")
                .document()

            val tx = Transaction(
                id = txRef.id,
                customerId = customerId,
                amount = amount,
                description = description
            )

            transaction.set(txRef, tx)
        }.await()
    }
    fun getTransactions(customerId: String): Flow<List<Transaction>> = callbackFlow {
        val ref = FirebaseService.firestore
            .collection("customers")
            .document(customerId)
            .collection("transactions")
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val listener = ref.addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents
                ?.mapNotNull { it.toObject(Transaction::class.java) }
                ?: emptyList()

            trySend(list)
        }

        awaitClose { listener.remove() }
    }

    suspend fun getTotalCustomersCount(): Int {
        val userId = getCurrentUserId()
        return customersRef
            .whereEqualTo("userId", userId)
            .get()
            .await()
            .size()
    }

    suspend fun getTotalDebt(): Double {
        val userId = getCurrentUserId()
        val customers = customersRef
            .whereEqualTo("userId", userId)
            .get()
            .await()
            .toObjects(Customer::class.java)
        return customers.sumOf { it.totalDebt }
    }

    suspend fun getTodayPayments(): Double {
        val userId = getCurrentUserId()
        val customers = customersRef
            .whereEqualTo("userId", userId)
            .get()
            .await()
            .toObjects(Customer::class.java)
        
        // Bugünün başlangıcı (00:00:00)
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis
        
        // Bugünün sonu (23:59:59)
        calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
        val todayEnd = calendar.timeInMillis
        
        var totalPayments = 0.0
        
        for (customer in customers) {
            val transactions = customersRef
                .document(customer.id)
                .collection("transactions")
                .whereGreaterThanOrEqualTo("timestamp", todayStart)
                .whereLessThan("timestamp", todayEnd)
                .get()
                .await()
                .toObjects(Transaction::class.java)
            
            totalPayments += transactions
                .filter { it.amount < 0 } // Ödemeler negatif
                .sumOf { kotlin.math.abs(it.amount) }
        }
        
        return totalPayments
    }

}