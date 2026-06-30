package com.luan.enjoeitest.data.remote.mapper

import com.luan.enjoeitest.data.remote.ImageUrlBuilder
import com.luan.enjoeitest.data.remote.dto.ProductDto
import com.luan.enjoeitest.data.remote.dto.ProductsResponseDto
import com.luan.enjoeitest.domain.model.PagedProducts
import com.luan.enjoeitest.domain.model.Product
import kotlin.math.roundToInt

class ProductMapper(private val imageUrlBuilder: ImageUrlBuilder) {

    fun toDomain(dto: ProductDto): Product = Product(
        id = dto.id,
        title = dto.title,
        imageUrl = imageUrlBuilder.build(dto.imagePublicId),
        listedPrice = dto.price.listed,
        salePrice = dto.price.sale,
        discountPercent = discountPercent(dto.price.listed, dto.price.sale)
    )

    fun toDomain(response: ProductsResponseDto): PagedProducts = PagedProducts(
        items = response.products.map(::toDomain),
        nextPage = response.pagination.nextPage
    )

    private fun discountPercent(listed: Double, sale: Double?): Int? {
        if (sale == null || sale >= listed) return null
        return (((listed - sale) / listed) * 100).roundToInt()
    }
}
