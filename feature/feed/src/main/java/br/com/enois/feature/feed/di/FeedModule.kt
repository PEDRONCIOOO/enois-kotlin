package br.com.enois.feature.feed.di

import br.com.enois.feature.feed.data.api.FeedApi
import br.com.enois.feature.feed.data.repository.FeedRepositoryImpl
import br.com.enois.feature.feed.domain.repository.FeedRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FeedModule {

    @Binds
    @Singleton
    abstract fun bindFeedRepository(impl: FeedRepositoryImpl): FeedRepository

    companion object {
        @Provides
        @Singleton
        fun provideFeedApi(retrofit: Retrofit): FeedApi = retrofit.create(FeedApi::class.java)
    }
}
