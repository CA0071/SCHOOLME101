package com.grademasterafrica.tutor.di

import android.content.Context
import com.grademasterafrica.tutor.connectors.ConnectorManager
import com.grademasterafrica.tutor.tools.AlarmTimerTool
import com.grademasterafrica.tutor.tools.AndroidTool
import com.grademasterafrica.tutor.tools.AppLauncherTool
import com.grademasterafrica.tutor.tools.BrightnessTool
import com.grademasterafrica.tutor.tools.CalendarTool
import com.grademasterafrica.tutor.tools.ChannelTool
import com.grademasterafrica.tutor.channels.ChannelManager
import com.grademasterafrica.tutor.tools.CallLogTool
import com.grademasterafrica.tutor.tools.SubAgentTool
import com.grademasterafrica.tutor.tools.SessionHistoryTool
import com.grademasterafrica.tutor.agent.ClaudeApiClient
import com.grademasterafrica.tutor.data.db.ChatMessageDao
import com.grademasterafrica.tutor.data.db.ConversationDao
import com.grademasterafrica.tutor.tools.MemoryTool
import com.grademasterafrica.tutor.tools.ClipboardTool
import com.grademasterafrica.tutor.tools.ContactsTool
import com.grademasterafrica.tutor.tools.FileSystemTool
import com.grademasterafrica.tutor.tools.FlashlightTool
import com.grademasterafrica.tutor.tools.HttpTool
import com.grademasterafrica.tutor.tools.NavigationTool
import com.grademasterafrica.tutor.tools.OpenAiTool
import com.grademasterafrica.tutor.tools.PhotoTool
import com.grademasterafrica.tutor.tools.ScheduleTool
import com.grademasterafrica.tutor.tools.MediaControlTool
import com.grademasterafrica.tutor.tools.NotificationCache
import com.grademasterafrica.tutor.tools.NotificationTool
import com.grademasterafrica.tutor.tools.PhoneCallTool
import com.grademasterafrica.tutor.tools.ScreenCaptureTool
import com.grademasterafrica.tutor.tools.SkillAuthorTool
import com.grademasterafrica.tutor.tools.SmsTool
import com.grademasterafrica.tutor.tools.SystemInfoTool
import com.grademasterafrica.tutor.tools.TelegramTool
import com.grademasterafrica.tutor.tools.UIAutomationTool
import com.grademasterafrica.tutor.tools.VolumeTool
import com.grademasterafrica.tutor.tools.WebBrowserTool
import com.grademasterafrica.tutor.tools.ClawNotificationListener
import com.grademasterafrica.tutor.agent.ScheduleEngine
import com.grademasterafrica.tutor.data.prefs.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ToolsModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(io.ktor.client.plugins.HttpTimeout) {
                // Values live in HttpTimeouts so ToolsModule and the user-facing
                // error messages in AgentRuntime.formatNetworkError stay in sync.
                requestTimeoutMillis = com.grademasterafrica.tutor.agent.HttpTimeouts.REQUEST_MS
                connectTimeoutMillis = com.grademasterafrica.tutor.agent.HttpTimeouts.CONNECT_MS
                socketTimeoutMillis = com.grademasterafrica.tutor.agent.HttpTimeouts.SOCKET_MS
            }
            // NOTE: WebSockets plugin intentionally NOT installed here.
            // Ktor's WebSocket pipeline interceptor can interfere with regular
            // HTTP long-polling (Telegram getUpdates). SlackChannel, the only
            // consumer of webSocket(), creates its own client with the plugin.
        }
    }

    @Provides
    @Singleton
    fun provideSmsTool(@ApplicationContext context: Context): SmsTool {
        return SmsTool(context)
    }

    @Provides
    @Singleton
    fun provideCallLogTool(@ApplicationContext context: Context): CallLogTool {
        return CallLogTool(context)
    }

    @Provides
    @Singleton
    fun provideContactsTool(@ApplicationContext context: Context): ContactsTool {
        return ContactsTool(context)
    }

    @Provides
    @Singleton
    fun provideCalendarTool(@ApplicationContext context: Context): CalendarTool {
        return CalendarTool(context)
    }

    @Provides
    @Singleton
    fun provideNotificationCache(): NotificationCache {
        return ClawNotificationListener.Companion
    }

    @Provides
    @Singleton
    fun provideNotificationTool(notificationCache: NotificationCache): NotificationTool {
        return NotificationTool(notificationCache)
    }

    @Provides
    @Singleton
    fun provideWebBrowserTool(
        @ApplicationContext context: Context,
        httpClient: HttpClient,
    ): WebBrowserTool {
        return WebBrowserTool(context, httpClient)
    }

    @Provides
    @Singleton
    fun provideSkillAuthorTool(
        @ApplicationContext context: Context,
        userPreferences: UserPreferences,
        skillInstaller: com.grademasterafrica.tutor.skills.SkillInstaller,
    ): SkillAuthorTool {
        return SkillAuthorTool(context, userPreferences, skillInstaller)
    }

    @Provides
    @Singleton
    fun provideAppLauncherTool(@ApplicationContext context: Context): AppLauncherTool {
        return AppLauncherTool(context)
    }

    @Provides
    @Singleton
    fun provideClipboardTool(@ApplicationContext context: Context): ClipboardTool {
        return ClipboardTool(context)
    }

    @Provides
    @Singleton
    fun provideAlarmTimerTool(@ApplicationContext context: Context): AlarmTimerTool {
        return AlarmTimerTool(context)
    }

    @Provides
    @Singleton
    fun provideFlashlightTool(@ApplicationContext context: Context): FlashlightTool {
        return FlashlightTool(context)
    }

    @Provides
    @Singleton
    fun provideVolumeTool(@ApplicationContext context: Context): VolumeTool {
        return VolumeTool(context)
    }

    @Provides
    @Singleton
    fun provideBrightnessTool(@ApplicationContext context: Context): BrightnessTool {
        return BrightnessTool(context)
    }

    @Provides
    @Singleton
    fun provideMediaControlTool(@ApplicationContext context: Context): MediaControlTool {
        return MediaControlTool(context)
    }

    @Provides
    @Singleton
    fun provideSystemInfoTool(@ApplicationContext context: Context): SystemInfoTool {
        return SystemInfoTool(context)
    }

    @Provides
    @Singleton
    fun provideUIAutomationTool(@ApplicationContext context: Context): UIAutomationTool {
        return UIAutomationTool(context)
    }

    @Provides
    @Singleton
    fun provideScreenCaptureTool(@ApplicationContext context: Context): ScreenCaptureTool {
        return ScreenCaptureTool(context)
    }

    @Provides
    @Singleton
    fun provideFileSystemTool(@ApplicationContext context: Context): FileSystemTool {
        return FileSystemTool(context)
    }

    @Provides
    @Singleton
    fun providePhoneCallTool(@ApplicationContext context: Context): PhoneCallTool {
        return PhoneCallTool(context)
    }

    @Provides
    @Singleton
    fun provideHttpTool(
        @ApplicationContext context: Context,
        httpClient: HttpClient,
        connectorManager: ConnectorManager,
    ): HttpTool {
        return HttpTool(context, httpClient, connectorManager)
    }

    @Provides
    @Singleton
    fun provideNavigationTool(@ApplicationContext context: Context): NavigationTool {
        return NavigationTool(context)
    }

    @Provides
    @Singleton
    fun provideScheduleTool(
        @ApplicationContext context: Context,
        scheduleEngine: ScheduleEngine,
    ): ScheduleTool {
        return ScheduleTool(context, scheduleEngine)
    }

    @Provides
    @Singleton
    fun provideOpenAiTool(
        @ApplicationContext context: Context,
        httpClient: HttpClient,
        userPreferences: UserPreferences,
    ): OpenAiTool {
        return OpenAiTool(context, httpClient, userPreferences)
    }

    @Provides
    @Singleton
    fun providePhotoTool(@ApplicationContext context: Context): PhotoTool {
        return PhotoTool(context)
    }

    @Provides
    @Singleton
    fun provideTelegramTool(
        httpClient: HttpClient,
        connectorManager: ConnectorManager,
    ): TelegramTool {
        return TelegramTool(httpClient, connectorManager)
    }

    @Provides
    @Singleton
    fun provideMemoryTool(memoryStore: com.grademasterafrica.tutor.agent.MemoryStore): MemoryTool {
        return MemoryTool(memoryStore)
    }

    @Provides
    @Singleton
    fun provideChannelTool(
        channelManager: dagger.Lazy<ChannelManager>,
        @ApplicationContext context: Context,
    ): ChannelTool {
        return ChannelTool(channelManager, context)
    }

    @Provides
    @Singleton
    fun provideSubAgentTool(
        claudeApiClient: ClaudeApiClient,
        userPreferences: UserPreferences,
    ): SubAgentTool {
        return SubAgentTool(claudeApiClient, userPreferences)
    }

    @Provides
    @Singleton
    fun provideSessionHistoryTool(
        chatMessageDao: ChatMessageDao,
        conversationDao: ConversationDao,
    ): SessionHistoryTool {
        return SessionHistoryTool(chatMessageDao, conversationDao)
    }

    @Provides
    @Singleton
    fun provideToolRegistry(
        smsTool: SmsTool,
        callLogTool: CallLogTool,
        contactsTool: ContactsTool,
        calendarTool: CalendarTool,
        notificationTool: NotificationTool,
        webBrowserTool: WebBrowserTool,
        skillAuthorTool: SkillAuthorTool,
        appLauncherTool: AppLauncherTool,
        clipboardTool: ClipboardTool,
        alarmTimerTool: AlarmTimerTool,
        flashlightTool: FlashlightTool,
        volumeTool: VolumeTool,
        brightnessTool: BrightnessTool,
        mediaControlTool: MediaControlTool,
        systemInfoTool: SystemInfoTool,
        uiAutomationTool: UIAutomationTool,
        screenCaptureTool: ScreenCaptureTool,
        fileSystemTool: FileSystemTool,
        phoneCallTool: PhoneCallTool,
        httpTool: HttpTool,
        navigationTool: NavigationTool,
        scheduleTool: ScheduleTool,
        openAiTool: OpenAiTool,
        photoTool: PhotoTool,
        telegramTool: TelegramTool,
        memoryTool: MemoryTool,
        channelTool: ChannelTool,
        subAgentTool: SubAgentTool,
        sessionHistoryTool: SessionHistoryTool,
    ): Map<String, AndroidTool> {
        val tools: List<AndroidTool> = listOf(
            smsTool,
            callLogTool,
            contactsTool,
            calendarTool,
            notificationTool,
            webBrowserTool,
            skillAuthorTool,
            appLauncherTool,
            clipboardTool,
            alarmTimerTool,
            flashlightTool,
            volumeTool,
            brightnessTool,
            mediaControlTool,
            systemInfoTool,
            uiAutomationTool,
            screenCaptureTool,
            fileSystemTool,
            phoneCallTool,
            httpTool,
            navigationTool,
            scheduleTool,
            openAiTool,
            photoTool,
            telegramTool,
            memoryTool,
            channelTool,
            subAgentTool,
            sessionHistoryTool,
        )
        return tools.associateBy { it.name }
    }
}
