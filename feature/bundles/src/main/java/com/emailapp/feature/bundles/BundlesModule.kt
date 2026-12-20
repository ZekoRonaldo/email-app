package com.emailapp.feature.bundles

import com.emailapp.core.domain.usecase.BundleUseCases
import com.emailapp.feature.bundles.ui.BundlesViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object BundlesModule {

    @Provides
    @Singleton
    fun provideBundlesViewModel(
        bundleUseCases: BundleUseCases
    ): BundlesViewModel {
        return BundlesViewModel(bundleUseCases)
    }
}