package com.glasslauncher.di

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import androidx.room.Room
import com.glasslauncher.data.local.FavoriteAppDao
import com.glasslauncher.data.local.HiddenAppDao
import com.glasslauncher.data.local.LauncherDatabase
import com.glasslauncher.data.local.RecentAppDao
import com.glasslauncher.data.local.WidgetStackDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLauncherApps(@ApplicationContext context: Context): LauncherApps =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

    @Provides
    @Singleton
    fun provideUserManager(@ApplicationContext context: Context): UserManager =
        context.getSystemService(Context.USER_SERVICE) as UserManager

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LauncherDatabase =
        Room.databaseBuilder(context, LauncherDatabase::class.java, "glass_launcher.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideFavoriteAppDao(db: LauncherDatabase): FavoriteAppDao = db.favoriteAppDao()

    @Provides
    fun provideHiddenAppDao(db: LauncherDatabase): HiddenAppDao = db.hiddenAppDao()

    @Provides
    fun provideRecentAppDao(db: LauncherDatabase): RecentAppDao = db.recentAppDao()

    @Provides
    fun provideWidgetStackDao(db: LauncherDatabase): WidgetStackDao = db.widgetStackDao()
}
