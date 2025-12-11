package com.unhas.skripsi_xmpp

data class MlxSample(
    val i: Int,
    val t: Long,
    val Ta: Float,
    val To: Float,
    val v: Int
)

data class MaxSample(
    val i: Int,
    val t: Long,
    val HR: Float,
    val SpO2: Float,
    val v: Int
)

data class Esp32Payload(
    val src: String,
    val mlxCount: Int,
    val maxCount: Int,
    val mlx: List<MlxSample>,
    val max: List<MaxSample>
)
