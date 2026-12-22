package com.emailapp.core.data.repository

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.emailapp.core.data.db.dao.AccountDao
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Instant
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureAccountRepository @Inject constructor(
    context: Context,
    private val accountDao: AccountDao
) : AccountRepository {

    private companion object {
        const val KEY_ALIAS = "secure_token_key"
        const val DATASTORE_NAME = "secure_token_store"
        const val GCM_IV_LENGTH = 12
        const val GCM_TAG_BITS = 128
    }

    private val Context.secureTokenStore by preferencesDataStore(DATASTORE_NAME)
    private val appContext = context.applicationContext

    override suspend fun getAccount(id: String): Account? = accountDao.getAccount(id)

    override suspend fun getAllAccounts(): List<Account> = accountDao.getAllAccounts()

    override val allAccountsFlow: Flow<List<Account>> = accountDao.getAllAccountsFlow()

    override suspend fun getDefaultAccount(): Account? = accountDao.getDefaultAccount()

    override suspend fun getAccountsByProvider(provider: Account.Provider): List<Account> =
        accountDao.getAccountsByProvider(provider.id)

    override suspend fun getEnabledAccounts(): List<Account> = accountDao.getEnabledAccounts()

    override suspend fun insertAccount(account: Account) = accountDao.insertAccount(account)

    override suspend fun updateAccount(account: Account) = accountDao.updateAccount(account)

    override suspend fun deleteAccount(id: String) {
        accountDao.deleteAccountById(id)
        deleteToken(id)
    }

    override suspend fun setDefaultAccount(id: String) = accountDao.setDefaultAccount(id)

    override suspend fun setSyncEnabled(accountId: String, enabled: Boolean) =
        accountDao.setSyncEnabled(accountId, enabled)

    override suspend fun updateLastSyncedAt(accountId: String, timestamp: Instant) =
        accountDao.updateLastSyncedAt(accountId, timestamp.epochMilliseconds)

    suspend fun storeToken(accountId: String, token: String) {
        val key = stringPreferencesKey("token_$accountId")
        appContext.secureTokenStore.edit { preferences ->
            preferences[key] = encrypt(token)
        }
    }

    suspend fun getToken(accountId: String): String? {
        val key = stringPreferencesKey("token_$accountId")
        val prefs = appContext.secureTokenStore.data.first()
        return prefs[key]?.let { decrypt(it) }
    }

    suspend fun deleteToken(accountId: String) {
        val key = stringPreferencesKey("token_$accountId")
        appContext.secureTokenStore.edit { preferences ->
            preferences.remove(key)
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keystore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (keystore.containsAlias(KEY_ALIAS)) {
            return keystore.getKey(KEY_ALIAS, null) as SecretKey
        }
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(plaintext: String): String {
        val key = getOrCreateSecretKey()
        val iv = ByteArray(GCM_IV_LENGTH)
        SecureRandom().nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = iv + encrypted
        return android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP)
    }

    private fun decrypt(ciphertext: String): String? {
        return try {
            val decoded = android.util.Base64.decode(ciphertext, android.util.Base64.NO_WRAP)
            val iv = decoded.copyOfRange(0, GCM_IV_LENGTH)
            val encrypted = decoded.copyOfRange(GCM_IV_LENGTH, decoded.size)
            val key = getOrCreateSecretKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }
}
