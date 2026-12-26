package com.example.banksampah.ui.setoran

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.banksampah.data.local.FotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FotoPreview(path: String, modifier: Modifier = Modifier) {
    // Baca file di thread IO supaya layar tidak macet
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) { FotoStorage.baca(path) }
    }

    val gambar = bitmap
    if (gambar != null) {
        Image(
            bitmap = gambar.asImageBitmap(),
            contentDescription = "Foto bukti setoran",
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxWidth().height(160.dp)
        )
    } else {
        Text("Foto tidak tersedia di perangkat ini.", style = MaterialTheme.typography.bodySmall)
    }
}