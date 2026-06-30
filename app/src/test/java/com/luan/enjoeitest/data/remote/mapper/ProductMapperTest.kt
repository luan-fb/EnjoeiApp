package com.luan.enjoeitest.data.remote.mapper

import com.google.common.truth.Truth.assertThat
import com.luan.enjoeitest.data.remote.ImageUrlBuilder
import com.luan.enjoeitest.data.remote.dto.PaginationDto
import com.luan.enjoeitest.data.remote.dto.PriceDto
import com.luan.enjoeitest.data.remote.dto.ProductDto
import com.luan.enjoeitest.data.remote.dto.ProductsResponseDto
import org.junit.Test

class ProductMapperTest {

    private val imageUrlBuilder = ImageUrlBuilder(baseUrl = "https://photos.test/public")
    private val mapper = ProductMapper(imageUrlBuilder)

    @Test
    fun `maps product without sale price to null sale and null discount`() {
        val dto = productDto(listed = 100.0, sale = null)

        val product = mapper.toDomain(dto)

        assertThat(product.salePrice).isNull()
        assertThat(product.discountPercent).isNull()
    }

    @Test
    fun `maps product with sale equal to listed to null discount`() {
        val dto = productDto(listed = 80.0, sale = 80.0)

        val product = mapper.toDomain(dto)

        assertThat(product.salePrice).isEqualTo(80.0)
        assertThat(product.discountPercent).isNull()
    }

    @Test
    fun `maps product with sale greater than listed to null discount (defensive)`() {
        val dto = productDto(listed = 50.0, sale = 80.0)

        val product = mapper.toDomain(dto)

        assertThat(product.discountPercent).isNull()
    }

    @Test
    fun `derives discount percent rounded when sale is below listed`() {
        // (80 - 56) / 80 = 0.30 → 30%
        val dto = productDto(listed = 80.0, sale = 56.0)

        val product = mapper.toDomain(dto)

        assertThat(product.salePrice).isEqualTo(56.0)
        assertThat(product.discountPercent).isEqualTo(30)
    }

    @Test
    fun `discount percent rounds half up`() {
        // (100 - 67) / 100 = 0.33 → 33%
        val dto = productDto(listed = 100.0, sale = 67.0)

        val product = mapper.toDomain(dto)

        assertThat(product.discountPercent).isEqualTo(33)
    }

    @Test
    fun `builds full image url from public id via ImageUrlBuilder`() {
        val dto = productDto(imagePublicId = "abc123")

        val product = mapper.toDomain(dto)

        assertThat(product.imageUrl).isEqualTo("https://photos.test/public/500x500/abc123")
    }

    @Test
    fun `maps id and title verbatim`() {
        val dto = productDto(id = 42L, title = "vestido off white")

        val product = mapper.toDomain(dto)

        assertThat(product.id).isEqualTo(42L)
        assertThat(product.title).isEqualTo("vestido off white")
    }

    @Test
    fun `maps response to PagedProducts with next page from pagination`() {
        val response = ProductsResponseDto(
            products = listOf(productDto(id = 1L), productDto(id = 2L)),
            pagination = pagination(nextPage = 3)
        )

        val paged = mapper.toDomain(response)

        assertThat(paged.items).hasSize(2)
        assertThat(paged.items.map { it.id }).containsExactly(1L, 2L).inOrder()
        assertThat(paged.nextPage).isEqualTo(3)
    }

    @Test
    fun `maps response with null next_page to null nextPage (end reached)`() {
        val response = ProductsResponseDto(
            products = listOf(productDto(id = 1L)),
            pagination = pagination(nextPage = null)
        )

        val paged = mapper.toDomain(response)

        assertThat(paged.nextPage).isNull()
    }

    @Test
    fun `maps response with empty products list`() {
        val response = ProductsResponseDto(
            products = emptyList(),
            pagination = pagination(nextPage = null)
        )

        val paged = mapper.toDomain(response)

        assertThat(paged.items).isEmpty()
        assertThat(paged.nextPage).isNull()
    }

    private fun productDto(
        id: Long = 1L,
        title: String = "produto",
        imagePublicId: String = "img",
        listed: Double = 100.0,
        sale: Double? = null
    ) = ProductDto(
        id = id,
        title = title,
        imagePublicId = imagePublicId,
        price = PriceDto(listed = listed, sale = sale)
    )

    private fun pagination(nextPage: Int?) = PaginationDto(
        totalEntries = 1262,
        pageSize = 40,
        currentPage = 1,
        prevPage = null,
        nextPage = nextPage
    )
}
