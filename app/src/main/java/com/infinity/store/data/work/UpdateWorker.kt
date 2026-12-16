/*
 * SPDX-FileCopyrightText: 2026 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.data.work

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.core.content.getSystemService
import androidx.hilt.work.HiltWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.infinity.store.data.network.storeItemFields
import com.infinity.store.extensions.TAG
import com.infinity.store.extensions.isGrapheneOS
import com.infinity.store.extensions.isHyperOS
import com.infinity.store.extensions.isIgnoringBatteryOptimizations
import com.aurora.gplayapi.PlayClient
import com.aurora.gplayapi.PlayException
import com.aurora.gplayapi.android.InstalledPatchBase
import com.aurora.gplayapi.model.InstalledApp
import com.infinity.store.data.helper.DownloadHelper
import com.infinity.store.data.helper.UpdateHelper
import com.infinity.store.data.installer.AppInstaller
import com.infinity.store.data.model.UpdateMode
import com.infinity.store.data.providers.AccountProvider
import com.infinity.store.data.providers.AuthProvider
import com.infinity.store.data.providers.BlacklistProvider
import com.infinity.store.data.room.update.IgnoredUpdateDao
import com.infinity.store.data.room.update.Update
import com.infinity.store.data.room.update.UpdateDao
import com.infinity.store.data.room.update.isIgnoredBy
import com.infinity.store.util.CertUtil
import com.infinity.store.util.NotificationUtil
import com.infinity.store.util.PackageUtil
import com.infinity.store.util.Preferences
import com.infinity.store.util.Preferences.PREFERENCE_UPDATES_AUTO
import com.infinity.store.util.Preferences.PREFERENCE_UPDATES_LAST_CHECKED
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * A worker that drives periodic app-update checks. The repeat interval is configurable
 * by the user, defaulting to 3 hours with a flex time of 30 minutes.
 *
 * Avoid using this worker directly and prefer using [UpdateHelper] instead.
 * @see AuthWorker
 */
@HiltWorker
class UpdateWorker @AssistedInject constructor(
    private val blacklistProvider: BlacklistProvider,
    private val updateDao: UpdateDao,
    private val ignoredUpdateDao: IgnoredUpdateDao,
    private val downloadHelper: DownloadHelper,
    private val authProvider: AuthProvider,
    private val playClient: PlayClient,
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters
) : AuthWorker(authProvider, context, workerParams) {

    companion object {
        private const val NOTIFICATION_ID = 100
    }

    private val isAuroraOnlyFilterEnabled: Boolean
        get() = Preferences.getBoolean(context, Preferences.PREFERENCE_FILTER_AURORA_ONLY, false)

    private val isWarnPermissionsEnabled: Boolean
        get() = Preferences.getBoolean(
            context,
            Preferences.PREFERENCE_UPDATES_WARN_PERMISSIONS,
            false
        )

    private val isFDroidFilterEnabled: Boolean
        get() = Preferences.getBoolean(context, Preferences.PREFERENCE_FILTER_FDROID)

    private val isExtendedUpdateEnabled: Boolean
        get() = Preferences.getBoolean(context, Preferences.PREFERENCE_UPDATES_EXTENDED)

    override suspend fun doWork(): Result {
        val authResult = super.doWork()

        Log.i(TAG, "Checking for app updates")
        val updateMode = UpdateMode.entries[
            inputData.getInt(
                UpdateHelper.UPDATE_MODE,
                Preferences.getInteger(
                    context,
                    PREFERENCE_UPDATES_AUTO,
                    UpdateMode.CHECK_AND_INSTALL.ordinal
                )
            )
        ]

        if (updateMode == UpdateMode.DISABLED || !AccountProvider.isLoggedIn(context)) {
            Log.i(TAG, "Updates are disabled, bailing out!")
            return Result.failure()
        }

        // Result.Success is restricted to androidx.work; Result compares by type and output
        // data, and AuthWorker only ever succeeds with an empty Result.success().
        if (authResult != Result.success()) {
            Log.i(TAG, "AuthData is not valid, retrying later!")
            return Result.retry()
        }

        try {
            // Ignored updates are still written to the database so the Updates screen can
            // list them under "Ignored"; they are dropped here so they reach neither the
            // notification nor the auto-install below.
            val ignoreRules = ignoredUpdateDao.ignoredUpdates().first().associateBy {
                it.packageName
            }

            val allUpdates = checkUpdates()
                .also {
                    updateDao.insertUpdates(it)
                    Preferences.putLong(
                        context,
                        PREFERENCE_UPDATES_LAST_CHECKED,
                        System.currentTimeMillis()
                    )
                }
                .filter { if (!isExtendedUpdateEnabled) it.hasValidCert else true }
                .filterNot { it.isIgnoredBy(ignoreRules) }

            // Incompatible updates (e.g. system app updates on HyperOS / GrapheneOS) are
            // surfaced in the UI but excluded from notifications and auto-install.
            val updates = allUpdates.filterNot { it.isIncompatible }

            if (updates.isEmpty() || updateMode == UpdateMode.CHECK_ONLY) {
                Log.i(TAG, "Found ${updates.size} updates")
                return Result.success()
            }

            // Notify and exit if we are only checking for updates or if battery optimizations are enabled
            if (updateMode == UpdateMode.CHECK_AND_NOTIFY ||
                !context.isIgnoringBatteryOptimizations()
            ) {
                Log.i(TAG, "Found  ${updates.size} updates, notifying!")
                notifyUpdates(updates)
                return Result.success()
            }

            val filteredUpdates = updates
                .filter { it.hasValidCert }
                .filterNot { it.isSelfUpdate(context) }
                .partition {
                    AppInstaller.canInstallSilently(context, it.packageName, it.targetSdk) &&
                        !(isWarnPermissionsEnabled && it.newPermissions.isNotEmpty())
                }

            // Notify about apps that cannot be auto-updated
            if (filteredUpdates.second.isNotEmpty()) {
                Log.i(
                    TAG,
                    "Found  ${updates.size} updates out of which ${filteredUpdates.second.size} cannot be auto-updated"
                )
                notifyUpdates(filteredUpdates.second)
            }

            // Trigger download for apps if they can be auto-updated
            filteredUpdates.first.forEach { downloadHelper.enqueueUpdate(it) }

            return Result.success()
        } catch (exception: PlayException.RequiresAccount) {
            // Gated decision 2 (phase-6 migration plan): the anonymous lane has no bulk
            // details endpoint, so a session that degraded to anonymous (e.g. a stored
            // session that failed its device/locale check) can't check for updates at all.
            // Told to the user rather than left to look like updates silently stopped.
            Log.i(TAG, "Update check needs a signed-in account; session is anonymous", exception)
            with(context.getSystemService<NotificationManager>()!!) {
                notify(NOTIFICATION_ID, NotificationUtil.getUpdateCheckAuthNotification(context))
            }
            return Result.failure()
        } catch (exception: Exception) {
            Log.e(TAG, "Failed to fetch updates", exception)
            return Result.failure()
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo = ForegroundInfo(
        NOTIFICATION_ID,
        NotificationUtil.getUpdateNotification(context)
    )

    /**
     * Checks and returns updates for all possible apps
     */
    private suspend fun checkUpdates(): List<Update> {
        return withContext(Dispatchers.IO) {
            val packages = PackageUtil.getAllValidPackages(context)
                .filterNot { it.packageName == context.packageName }
                .filterNot { blacklistProvider.isBlacklisted(it.packageName) }
                .filter { if (!isExtendedUpdateEnabled) it.applicationInfo!!.enabled else true }

            // Filter out packages based on user's preferences
            val installerFilters = Preferences.getStringSet(
                context,
                Preferences.PREFERENCE_FILTER_INSTALLERS
            )
            val filteredPackages = if (isAuroraOnlyFilterEnabled) {
                packages.filter { CertUtil.isAuroraStoreApp(context, it.packageName) }
            } else {
                packages.filterNot { pkg ->
                    if (isFDroidFilterEnabled && CertUtil.isFDroidApp(context, pkg.packageName)) {
                        return@filterNot true
                    }
                    if (installerFilters.isNotEmpty()) {
                        val installer = PackageUtil.getInstallerPackageName(
                            context,
                            pkg.packageName
                        )
                        installer != null && installer in installerFilters
                    } else {
                        false
                    }
                }
            }.map { it.packageName }

            // HyperOS and GrapheneOS block third-party updates of pristine system apps.
            val osBlocksSystemAppUpdates = isHyperOS || isGrapheneOS
            val pristineSystemPackages: Set<String> = if (osBlocksSystemAppUpdates) {
                packages.filter {
                    val flags = it.applicationInfo?.flags ?: 0
                    flags and ApplicationInfo.FLAG_SYSTEM != 0 &&
                        flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP == 0
                }.map { it.packageName }.toSet()
            } else {
                emptySet()
            }

            val updates = playClient.apps.details(
                filteredPackages,
                fields = storeItemFields,
                installed = installedApps(filteredPackages)
            )
                .filter { it.displayName.isNotEmpty() }
                .filter { PackageUtil.isUpdatable(context, it.packageName, it.versionCode) }
                .filterNot { it.packageName == context.packageName }

            return@withContext updates.map {
                Update.fromApp(
                    context,
                    it,
                    isIncompatible = it.packageName in pristineSystemPackages
                )
            }.sortedBy { it.displayName.lowercase(Locale.getDefault()) }
        }
    }

    /**
     * The installed copy of each of [packageNames], sent with the update check so Play prices
     * each update as a patch against it; a package whose copy cannot be read is checked without
     * one. Reads each base APK's manifest and signing block, so call it off the main thread.
     */
    private fun installedApps(packageNames: List<String>): List<InstalledApp> =
        packageNames.distinct().mapNotNull { packageName ->
            try {
                InstalledPatchBase.installedApp(context, packageName)
            } catch (exception: Exception) {
                Log.w(TAG, "Failed to read the installed copy of $packageName", exception)
                null
            }
        }

    private fun notifyUpdates(updates: List<Update>) {
        with(context.getSystemService<NotificationManager>()!!) {
            notify(
                NOTIFICATION_ID,
                NotificationUtil.getUpdateNotification(context, updates)
            )
        }
    }
}
