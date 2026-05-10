package com.shaalevikas.app

data class NeedItem(
    var id: String             = "",
    var title: String          = "",
    var description: String    = "",
    var costEstimate: Double   = 0.0,
    var fundsCollected: Double = 0.0,
    var imageUrl: String       = "",
    var afterImageUrl: String  = "",
    var isCompleted: Boolean   = false,
    var createdAt: Long        = 0L
)