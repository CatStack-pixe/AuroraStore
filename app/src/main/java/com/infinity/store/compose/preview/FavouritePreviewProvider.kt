/*
 * SPDX-FileCopyrightText: 2025 The Calyx Institute
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.compose.preview

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.infinity.store.BuildConfig
import com.infinity.store.data.room.favourite.Favourite
import com.infinity.store.data.room.favourite.Favourite.Mode

/**
 * Preview provider for composable working with [Favourite]
 */
class FavouritePreviewProvider() : PreviewParameterProvider<Favourite> {

    override val values: Sequence<Favourite>
        get() = sequenceOf(
            Favourite(
                packageName = BuildConfig.APPLICATION_ID,
                displayName = "Aurora Store",
                iconURL = "",
                added = 0L,
                mode = Mode.MANUAL
            )
        )
}
