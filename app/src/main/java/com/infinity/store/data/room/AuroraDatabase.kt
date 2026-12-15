/*
 * SPDX-FileCopyrightText: 2026 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.infinity.store.data.room.account.Account
import com.infinity.store.data.room.account.AccountConverter
import com.infinity.store.data.room.account.AccountDao
import com.infinity.store.data.room.account.AppAccountBinding
import com.infinity.store.data.room.account.AppAccountBindingDao
import com.infinity.store.data.room.download.Download
import com.infinity.store.data.room.download.DownloadConverter
import com.infinity.store.data.room.download.DownloadDao
import com.infinity.store.data.room.favourite.Favourite
import com.infinity.store.data.room.favourite.FavouriteDao
import com.infinity.store.data.room.notification.AppNotification
import com.infinity.store.data.room.notification.NotificationDao
import com.infinity.store.data.room.review.LocalReview
import com.infinity.store.data.room.review.ReviewDao
import com.infinity.store.data.room.update.IgnoredUpdate
import com.infinity.store.data.room.update.IgnoredUpdateDao
import com.infinity.store.data.room.update.Update
import com.infinity.store.data.room.update.UpdateDao

@Database(
    entities = [
        Download::class,
        Favourite::class,
        Update::class,
        IgnoredUpdate::class,
        LocalReview::class,
        Account::class,
        AppAccountBinding::class,
        AppNotification::class
    ],
    version = 16,
    exportSchema = true
)
@TypeConverters(DownloadConverter::class, AccountConverter::class)
abstract class AuroraDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun updateDao(): UpdateDao
    abstract fun ignoredUpdateDao(): IgnoredUpdateDao
    abstract fun reviewDao(): ReviewDao
    abstract fun accountDao(): AccountDao
    abstract fun appAccountBindingDao(): AppAccountBindingDao
    abstract fun notificationDao(): NotificationDao
}
