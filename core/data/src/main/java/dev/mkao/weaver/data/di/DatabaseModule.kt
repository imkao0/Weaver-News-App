package dev.mkao.weaver.data.di

import androidx.room.Room
import dev.mkao.weaver.data.database.MIGRATION_1_2
import dev.mkao.weaver.data.database.MIGRATION_2_3
import dev.mkao.weaver.data.database.MIGRATION_3_4
import dev.mkao.weaver.data.database.MIGRATION_4_5
import dev.mkao.weaver.data.database.NewsDao
import dev.mkao.weaver.data.database.NewsDatabase
import dev.mkao.weaver.data.database.RecentSearchDao
import dev.mkao.weaver.data.database.TableUpdateDao
import dev.mkao.weaver.data.database.VideoDao
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            get(),
            NewsDatabase::class.java,
            NewsDatabase.DATABASE_NAME,
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            .build()
    }

    single<NewsDao> { get<NewsDatabase>().articleDao() }
    single<RecentSearchDao> { get<NewsDatabase>().recentSearchDao() }
    single<TableUpdateDao> { get<NewsDatabase>().tableUpdateDao() }
    single<VideoDao> { get<NewsDatabase>().videoDao() }
}
