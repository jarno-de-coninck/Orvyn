package com.glasslauncher.data.repository

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Immutable
data class QuickContactInfo(
    val id: String,
    val name: String,
    val phoneNumber: String
)

@Singleton
class ContactRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun hasContactsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun searchContacts(query: String, limit: Int = 3): List<QuickContactInfo> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2 || !hasContactsPermission()) return@withContext emptyList()

        runCatching {
            val results = linkedMapOf<String, QuickContactInfo>()
            val uri = Uri.withAppendedPath(
                ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI,
                Uri.encode(trimmed)
            )
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                while (cursor.moveToNext() && results.size < limit) {
                    val id = cursor.getString(0) ?: continue
                    val name = cursor.getString(1)?.trim().orEmpty()
                    val phone = cursor.getString(2)?.trim().orEmpty()
                    if (name.isBlank() || phone.isBlank()) continue
                    if (id !in results) {
                        results[id] = QuickContactInfo(id = id, name = name, phoneNumber = phone)
                    }
                }
            }
            results.values.toList()
        }.getOrDefault(emptyList())
    }

    fun dialContact(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phoneNumber)}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWhatsApp(phoneNumber: String) {
        val normalized = phoneNumber.replace(Regex("[^\\d]"), "")
        val uri = Uri.parse("https://wa.me/${URLEncoder.encode(normalized, "UTF-8")}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }
}
