package dev.mkao.weaver.di

import dev.mkao.weaver.features.bookmarks.BookmarkViewModel
import dev.mkao.weaver.features.categories.CategoriesViewModel
import dev.mkao.weaver.features.details.DetailViewModel
import dev.mkao.weaver.features.home.HomeViewModel
import dev.mkao.weaver.features.onboarding.OnboardingViewModel
import dev.mkao.weaver.features.search.SearchViewModel
import dev.mkao.weaver.features.settings.BlockedSourcesViewModel
import dev.mkao.weaver.features.settings.SettingsViewModel
import dev.mkao.weaver.features.videofeed.VideoFeedViewModel
import dev.mkao.weaver.features.videofeed.VideoPlayerViewModel
import dev.mkao.weaver.navigation.MainViewModel
import dev.mkao.weaver.work.RefreshNewsWorker
import org.koin.core.module.dsl.viewModelOf
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module

val appModule = module {
    workerOf(::RefreshNewsWorker)

    viewModelOf(::MainViewModel)
    viewModelOf(::BookmarkViewModel)
    viewModelOf(::CategoriesViewModel)
    viewModelOf(::DetailViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::BlockedSourcesViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::VideoFeedViewModel)
    viewModelOf(::VideoPlayerViewModel)
}
