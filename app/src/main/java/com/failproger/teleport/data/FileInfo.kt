package com.failproger.teleport.data

import kotlinx.serialization.Serializable

@Serializable
data class FileInfo(
    val uuid: String,
    val name: String,
    val size: Long
)