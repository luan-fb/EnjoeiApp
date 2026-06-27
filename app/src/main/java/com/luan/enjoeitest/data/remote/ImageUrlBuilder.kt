package com.luan.enjoeitest.data.remote

class ImageUrlBuilder(private val baseUrl: String = "https://photos.enjoei.com.br/public") {
    fun build(imagePublicId: String, size: String = "500x500"): String =
        "$baseUrl/$size/$imagePublicId"
}
