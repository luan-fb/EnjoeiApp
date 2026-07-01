package com.luan.enjoeitest.di

import com.luan.enjoeitest.BuildConfig
import com.luan.enjoeitest.data.remote.ImageUrlBuilder
import com.luan.enjoeitest.data.remote.api.ProductApi
import com.luan.enjoeitest.data.remote.mapper.ProductMapper
import com.luan.enjoeitest.data.repository.ProductRepositoryImpl
import com.luan.enjoeitest.domain.repository.ProductRepository
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

val dataModule = module {

    single { ImageUrlBuilder(baseUrl = BuildConfig.PHOTO_BASE_URL.trimEnd('/')) }

    single { get<Retrofit>().create<ProductApi>() }

    single { ProductMapper(get()) }

    single<ProductRepository> { ProductRepositoryImpl(api = get(), mapper = get(), dispatchers = get()) }
}
