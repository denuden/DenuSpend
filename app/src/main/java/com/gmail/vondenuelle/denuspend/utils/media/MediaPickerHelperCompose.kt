package com.gmail.vondenuelle.denuspend.utils.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MediaPickerHelperCompose(
    private val context: Context,
    private val viewModel: MediaPickerViewModel,
    // ActivityResultLaunchers are provided from Compose
    private val takePictureLauncher: ActivityResultLauncher<Uri>,
    private val photoPickerLauncher: ActivityResultLauncher<PickVisualMediaRequest>,
    private val permissionLauncher: ActivityResultLauncher<Array<String>>,
) {

    private val appContext = context.applicationContext


    /*** Camera & Gallery ***/
    private fun openCamera() {
        val cameraUri = createCameraUri(context)

        // Save URI in ViewModel
        viewModel.setTempPendingCameraUri(cameraUri)
        takePictureLauncher.launch(cameraUri)
    }

    // Android's own picker only hands over the photo that was picked, so it needs no permission
    fun openPhotoPicker() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    /*** Permissions ***/
    fun checkPermissionsAndOpenCamera() {
        if (hasCameraPermission()) openCamera()
        else permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
    }


    // Check if CAMERA permission is granted
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
}
