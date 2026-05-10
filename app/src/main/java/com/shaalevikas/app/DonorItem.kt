package com.shaalevikas.app

data class DonorItem(
    val id        : String = "",
    val name      : String = "",
    val amount    : Double = 0.0,
    val needId    : String = "",
    val needTitle : String = "",
    val pledgedAt : Long   = 0L
)