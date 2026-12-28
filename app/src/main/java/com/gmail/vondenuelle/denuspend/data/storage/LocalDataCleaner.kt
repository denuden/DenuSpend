package com.gmail.vondenuelle.denuspend.data.storage

import android.content.Context
import android.util.Log
import coil3.SingletonImageLoader
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/**
 * Removes what a deleted account leaves on the phone. Photos and cached images go right away.
 * Firestore's offline copy can only be cleared before Firestore is first used, so a marker file asks the next app start to do it.
 */
class LocalDataCleaner @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val marker get() = File(context.noBackupFilesDir, "clear_offline_data")

    // Never throws: the account is already gone, so a leftover file must not look like a failed delete
    fun onAccountDeleted() {
        try {
            marker.createNewFile()
            context.getExternalFilesDir("camera_pictures")?.deleteRecursively()
            val images = SingletonImageLoader.get(context)
            images.memoryCache?.clear()
            images.diskCache?.clear()
        } catch (e: Exception) {
            Log.e("LocalDataCleaner", "onAccountDeleted failed", e)
        }
    }

    /**
     * Call first thing on app start. Skipped while someone is signed in (a new account made without closing the app),
     * because clearing would also drop what they saved offline. It runs on the next start that's signed out.
     */
    fun clearOfflineDataIfNeeded(auth: FirebaseAuth, firestore: FirebaseFirestore) {
        if (!marker.exists() || auth.currentUser != null) return
        firestore.clearPersistence()
            .addOnSuccessListener { marker.delete() }
            .addOnFailureListener { Log.e("LocalDataCleaner", "clearPersistence failed", it) }
    }
}
