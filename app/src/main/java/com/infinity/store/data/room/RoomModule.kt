/*
 * SPDX-FileCopyrightText: 2026 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.data.room

import android.content.Context
import androidx.room.Room
import com.infinity.store.data.room.MigrationHelper.MIGRATION_10_11
import com.infinity.store.data.room.MigrationHelper.MIGRATION_11_12
import com.infinity.store.data.room.MigrationHelper.MIGRATION_12_13
import com.infinity.store.data.room.MigrationHelper.MIGRATION_13_14
import com.infinity.store.data.room.MigrationHelper.MIGRATION_14_15
import com.infinity.store.data.room.MigrationHelper.MIGRATION_15_16
import com.infinity.store.data.room.MigrationHelper.MIGRATION_1_2
import com.infinity.store.data.room.MigrationHelper.MIGRATION_2_3
import com.infinity.store.data.room.MigrationHelper.MIGRATION_3_4
import com.infinity.store.data.room.MigrationHelper.MIGRATION_4_5
import com.infinity.store.data.room.MigrationHelper.MIGRATION_5_6
import com.infinity.store.data.room.MigrationHelper.MIGRATION_6_7
import com.infinity.store.data.room.MigrationHelper.MIGRATION_7_8
import com.infinity.store.data.room.MigrationHelper.MIGRATION_8_9
import com.infinity.store.data.room.MigrationHelper.MIGRATION_9_10
import com.infinity.store.data.room.account.AccountConverter
import com.infinity.store.data.room.account.AccountDao
import com.infinity.store.data.room.account.AppAccountBindingDao
import com.infinity.store.data.room.download.DownloadConverter
import com.infinity.store.data.room.download.DownloadDao
import com.infinity.store.data.room.favourite.FavouriteDao
import com.infinity.store.data.room.notification.NotificationDao
import com.infinity.store.data.room.review.ReviewDao
import com.infinity.store.data.room.update.IgnoredUpdateDao
import com.infinity.store.data.room.update.UpdateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RoomModule {

    private const val DATABASE = "aurora_database"

    @Singleton
    @Provides
    fun providesRoomInstance(
        @ApplicationContext context: Context,
        downloadConverter: DownloadConverter,
        accountConverter: AccountConverter
    ): AuroraDatabase = Room.databaseBuilder(context, AuroraDatabase::class.java, DATABASE)
        .addMigrations(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13,
            MIGRATION_13_14,
            MIGRATION_14_15,
            MIGRATION_15_16
        )
        .addTypeConverter(downloadConverter)
        .addTypeConverter(accountConverter)
        .build()

    @Provides
    fun providesDownloadDao(auroraDatabase: AuroraDatabase): DownloadDao =
        auroraDatabase.downloadDao()

    @Provides
    fun providesFavouriteDao(auroraDatabase: AuroraDatabase): FavouriteDao =
        auroraDatabase.favouriteDao()

    @Provides
    fun providesUpdateDao(auroraDatabase: AuroraDatabase): UpdateDao = auroraDatabase.updateDao()

    @Provides
    fun providesIgnoredUpdateDao(auroraDatabase: AuroraDatabase): IgnoredUpdateDao =
        auroraDatabase.ignoredUpdateDao()

    @Provides
    fun providesReviewDao(auroraDatabase: AuroraDatabase): ReviewDao = auroraDatabase.reviewDao()

    @Provides
    fun providesAccountDao(auroraDatabase: AuroraDatabase): AccountDao = auroraDatabase.accountDao()

    @Provides
    fun providesAppAccountBindingDao(auroraDatabase: AuroraDatabase): AppAccountBindingDao =
        auroraDatabase.appAccountBindingDao()

    @Provides
    fun providesNotificationDao(auroraDatabase: AuroraDatabase): NotificationDao =
        auroraDatabase.notificationDao()
}
