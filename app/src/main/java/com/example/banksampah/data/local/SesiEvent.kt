package com.example.banksampah.data.local

import kotlinx.coroutines.flow.MutableSharedFlow

object SesiEvent {
    val berakhir = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
}