package com.yunusemireskikara.shoptrackcrm.data.model.repository

import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import com.yunusemireskikara.shoptrackcrm.data.model.model.User
import com.yunusemireskikara.shoptrackcrm.data.model.remote.FirebaseService
import kotlinx.coroutines.tasks.await


class AuthRepository {

    private val auth = FirebaseService.auth
    private val firestore = FirebaseFirestore.getInstance()
    private val usersRef = firestore.collection("users")

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { exception ->
                onError(getTurkishErrorMessage(exception))
            }
    }

    fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                // Kullanıcı bilgilerini Firestore'a kaydet
                val user = User(
                    uid = result.user?.uid ?: "",
                    email = email,
                    firstName = firstName,
                    lastName = lastName
                )
                usersRef.document(result.user?.uid ?: "")
                    .set(user)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { exception ->
                        onError("Kullanıcı bilgileri kaydedilemedi: ${exception.message}")
                    }
            }
            .addOnFailureListener { exception ->
                onError(getTurkishErrorMessage(exception))
            }
    }
    
    suspend fun getCurrentUser(): User? {
        val currentUser = auth.currentUser ?: return null
        return try {
            val document = usersRef.document(currentUser.uid).get().await()
            document.toObject(User::class.java) ?: User(
                uid = currentUser.uid,
                email = currentUser.email ?: ""
            )
        } catch (e: Exception) {
            // Eğer Firestore'da yoksa, sadece email ile User oluştur
            User(
                uid = currentUser.uid,
                email = currentUser.email ?: ""
            )
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun getTurkishErrorMessage(exception: Throwable): String {
        if (exception is FirebaseAuthException) {
            return when (exception.errorCode) {
                "ERROR_WRONG_PASSWORD" -> "Şifre yanlış. Lütfen tekrar deneyin."
                "ERROR_INVALID_EMAIL" -> "Geçersiz e-posta adresi. Lütfen doğru formatta girin."
                "ERROR_USER_NOT_FOUND" -> "Bu e-posta adresi ile kayıtlı kullanıcı bulunamadı."
                "ERROR_USER_DISABLED" -> "Bu hesap devre dışı bırakılmış."
                "ERROR_TOO_MANY_REQUESTS" -> "Çok fazla deneme yapıldı. Lütfen bir süre sonra tekrar deneyin."
                "ERROR_OPERATION_NOT_ALLOWED" -> "Bu işlem şu anda kullanılamıyor."
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Bu e-posta adresi zaten kullanılıyor. Giriş yapmayı deneyin."
                "ERROR_WEAK_PASSWORD" -> "Şifre çok zayıf. En az 6 karakter olmalıdır."
                "ERROR_INVALID_CREDENTIAL" -> "E-posta veya şifre hatalı. Lütfen kontrol edin."
                "ERROR_NETWORK_REQUEST_FAILED" -> "İnternet bağlantısı yok. Lütfen bağlantınızı kontrol edin."
                "ERROR_INTERNAL_ERROR" -> "Bir hata oluştu. Lütfen daha sonra tekrar deneyin."
                else -> {
                    // Error code'a göre değilse mesaj içeriğine bak
                    val msg = (exception.message ?: exception.localizedMessage ?: "").lowercase()
                    when {
                        msg.contains("credential is incorrect") ||
                        msg.contains("malformed") ||
                        msg.contains("expired") ||
                        msg.contains("supplied auth credential") -> 
                            "E-posta veya şifre hatalı. Lütfen kontrol edin."
                        else -> "E-posta veya şifre hatalı. Lütfen bilgilerinizi kontrol edin."
                    }
                }
            }
        }
        
        // Genel hata mesajları - hem message hem localizedMessage'ı kontrol et
        val errorMessage = exception.message ?: ""
        val localizedMessage = exception.localizedMessage ?: ""
        val combinedMessage = "$errorMessage $localizedMessage".lowercase()
        
        return when {
            combinedMessage.contains("wrong-password") || 
            combinedMessage.contains("incorrect password") -> 
                "Şifre yanlış. Lütfen tekrar deneyin."
            
            combinedMessage.contains("invalid-email") -> 
                "Geçersiz e-posta adresi. Lütfen doğru formatta girin."
            
            combinedMessage.contains("user-not-found") -> 
                "Bu e-posta adresi ile kayıtlı kullanıcı bulunamadı."
            
            combinedMessage.contains("user-disabled") -> 
                "Bu hesap devre dışı bırakılmış."
            
            combinedMessage.contains("too-many-requests") -> 
                "Çok fazla deneme yapıldı. Lütfen bir süre sonra tekrar deneyin."
            
            combinedMessage.contains("email-already-in-use") -> 
                "Bu e-posta adresi zaten kullanılıyor. Giriş yapmayı deneyin."
            
            combinedMessage.contains("weak-password") -> 
                "Şifre çok zayıf. En az 6 karakter olmalıdır."
            
            combinedMessage.contains("invalid-credential") ||
            combinedMessage.contains("auth credential is incorrect") ||
            combinedMessage.contains("credential is incorrect") ||
            combinedMessage.contains("malformed") ||
            combinedMessage.contains("expired") ||
            combinedMessage.contains("supplied auth credential") -> 
                "E-posta veya şifre hatalı. Lütfen kontrol edin."
            
            combinedMessage.contains("network") || 
            combinedMessage.contains("connection") -> 
                "İnternet bağlantısı yok. Lütfen bağlantınızı kontrol edin."
            
            else -> "E-posta veya şifre hatalı. Lütfen bilgilerinizi kontrol edin."
        }
    }
}
