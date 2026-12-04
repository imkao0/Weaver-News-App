package dev.mkao.weaver.data.di

import dev.mkao.weaver.data.repository.ArticleRepositoryImpl
import dev.mkao.weaver.data.repository.BookmarksRepositoryImpl
import dev.mkao.weaver.data.repository.HeadlinesRepositoryImpl
import dev.mkao.weaver.data.repository.SearchRepositoryImpl
import dev.mkao.weaver.data.repository.VideoRepositoryImpl
import dev.mkao.weaver.domain.repository.ArticleRepository
import dev.mkao.weaver.domain.repository.BookmarksRepository
import dev.mkao.weaver.domain.repository.HeadlinesRepository
import dev.mkao.weaver.domain.repository.SearchRepository
import dev.mkao.weaver.domain.repository.VideoRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<HeadlinesRepository> { HeadlinesRepositoryImpl(get(), get(), get(), get()) }
    single<SearchRepository> { SearchRepositoryImpl(get(), get()) }
    single<BookmarksRepository> { BookmarksRepositoryImpl(get()) }
    single<VideoRepository> { VideoRepositoryImpl(get(), get(), get(), get()) }
    single<ArticleRepository> { ArticleRepositoryImpl(get(), get(), get()) }
}
