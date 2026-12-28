package com.gmail.vondenuelle.denuspend

import android.app.Application
import com.gmail.vondenuelle.denuspend.data.storage.LocalDataCleaner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

// Need a Context somewhere? Inject it with Hilt's @ApplicationContext instead of a static instance.
@HiltAndroidApp
class DenuSpendApp : Application() {

    @Inject lateinit var localDataCleaner: LocalDataCleaner
    @Inject lateinit var firebaseAuth: FirebaseAuth
    @Inject lateinit var firestore: FirebaseFirestore

    override fun onCreate() {
        super.onCreate()
        localDataCleaner.clearOfflineDataIfNeeded(firebaseAuth, firestore)
    }
}
