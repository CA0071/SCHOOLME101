package com.grademasterafrica.tutor.di

import android.content.Context
import com.grademasterafrica.tutor.channels.Channel
import com.grademasterafrica.tutor.channels.ChannelManager
import com.grademasterafrica.tutor.channels.FeishuChannel
import com.grademasterafrica.tutor.channels.MatrixChannel
import com.grademasterafrica.tutor.channels.NotificationChannel
import com.grademasterafrica.tutor.channels.SlackChannel
import com.grademasterafrica.tutor.channels.SmsChannel
import com.grademasterafrica.tutor.channels.TeamsChannel
import com.grademasterafrica.tutor.channels.TelegramChannel
import com.grademasterafrica.tutor.channels.WhatsAppChannel
import com.grademasterafrica.tutor.connectors.ConnectorManager
import com.grademasterafrica.tutor.data.prefs.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChannelModule {

    @Provides @Singleton @IntoSet
    fun provideTelegramChannel(
        connectorManager: ConnectorManager,
        httpClient: HttpClient,
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
        userPreferences: UserPreferences,
    ): Channel {
        return TelegramChannel(connectorManager, httpClient, context, userPreferences).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideSmsChannel(
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return SmsChannel(context).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideNotificationChannel(
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return NotificationChannel(context).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideMatrixChannel(
        connectorManager: ConnectorManager,
        httpClient: HttpClient,
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return MatrixChannel(connectorManager, httpClient, context).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideSlackChannel(
        connectorManager: ConnectorManager,
        httpClient: HttpClient,
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return SlackChannel(connectorManager, httpClient, context).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideFeishuChannel(
        connectorManager: ConnectorManager,
        httpClient: HttpClient,
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return FeishuChannel(connectorManager, httpClient, context).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideWhatsAppChannel(
        connectorManager: ConnectorManager,
        httpClient: HttpClient,
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return WhatsAppChannel(connectorManager, httpClient, context).also {
            it.channelManager = channelManager
        }
    }

    @Provides @Singleton @IntoSet
    fun provideTeamsChannel(
        connectorManager: ConnectorManager,
        httpClient: HttpClient,
        @ApplicationContext context: Context,
        channelManager: ChannelManager,
    ): Channel {
        return TeamsChannel(connectorManager, httpClient, context).also {
            it.channelManager = channelManager
        }
    }
}
