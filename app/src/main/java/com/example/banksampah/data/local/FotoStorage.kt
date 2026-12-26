package com.example.banksampah.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.IOException

object FotoStorage {

    private fun folder(context: Context): File =
        File(context.filesDir, "bukti_setoran").apply { mkdirs() }

    // Simpan: salin foto pilihan ke folder aplikasi, hasilnya path file
    fun simpan(context: Context, uri: Uri): String? {
        val file = File(folder(context), "setoran_${System.currentTimeMillis()}.jpg")
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { sumber ->
                file.outputStream().use { tujuan -> sumber.copyTo(tujuan) }
            }
            file.absolutePath
        } catch (e: IOException) {
            file.delete()
            null
        } catch (e: SecurityException) {
            file.delete()
            null
        }
    }

    // Baca: tampilkan lagi foto dari path, diperkecil agar hemat memori
    fun baca(path: String): Bitmap? {
        if (!File(path).exists()) return null
        val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, ukuran)

        var skala = 1
        while (maxOf(ukuran.outWidth, ukuran.outHeight) / skala > 1024) skala *= 2

        return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = skala })
    }

    fun hapus(path: String) {
        File(path).delete()
    }
}