package com.luan.enjoeitest.di

import com.luan.enjoeitest.domain.usecase.GetLikedProductsUseCase
import org.koin.dsl.module

val productsModule = module {
    factory { GetLikedProductsUseCase(repository = get()) }
}
