package com.luan.enjoeitest.di

import com.luan.enjoeitest.domain.usecase.GetLikedProductsUseCase
import com.luan.enjoeitest.presentation.products.viewmodel.ProductListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val productsModule = module {
    factory { GetLikedProductsUseCase(repository = get()) }
    viewModel { ProductListViewModel(getLikedProducts = get(), dispatchers = get()) }
}
