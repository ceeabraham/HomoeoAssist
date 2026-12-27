package com.homeoassist.security

import android.content.Context
import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.securityDataStore by preferencesDataStore(name = "security")

@Singleton
class PinStore @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun hasPin(): Boolean = context.securityDataStore.data.first()[ENCRYPTED_PIN] != null

    suspend fun savePin(pin: String) {
        require(pin.length == 4 && pin.all { it.isDigit() }) { "PIN must be 4 digits" }
        val encrypted = KeystoreCrypto.encrypt(PIN_ALIAS, pin.toByteArray())
        context.securityDataStore.edit { preferences -> preferences[ENCRYPTED_PIN] = encrypted }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val encrypted = context.securityDataStore.data.first()[ENCRYPTED_PIN] ?: return false
        return try {
            String(KeystoreCrypto.decrypt(PIN_ALIAS, encrypted), Charsets.UTF_8) == pin
        } catch (error: Exception) {
            false
        }
    }

    private companion object {
        const val PIN_ALIAS = "homeoassist_pin"
        val ENCRYPTED_PIN = byteArrayPreferencesKey("encrypted_pin")
    }
}
