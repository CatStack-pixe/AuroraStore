/*
 * SPDX-FileCopyrightText: 2026 CatStack-pixe
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.data.network

import com.aurora.gplayapi.model.AppField
import com.aurora.gplayapi.model.ItemFields

/**
 * Request the fields mapped by gplayapi instead of the unrestricted wire mask.
 * SIZE also includes files, dependencies and target SDK needed for installation.
 */
val storeItemFields = ItemFields.of(
    AppField.NAME,
    AppField.ICON,
    AppField.COVER,
    AppField.DESCRIPTION,
    AppField.SHORT_DESCRIPTION,
    AppField.CATEGORY,
    AppField.DEVELOPER,
    AppField.VERSION,
    AppField.SIZE,
    AppField.PRICE,
    AppField.RATING,
    AppField.CONTENT_RATING,
    AppField.SHARE_URL,
    AppField.DETAILS_STREAMS,
    AppField.PRIVACY_POLICY,
    AppField.BADGES,
    AppField.DATA_SAFETY,
    AppField.FEATURED_REVIEWS,
    AppField.REVIEW_TIPS,
    AppField.FEATURES,
    AppField.DEVICE_SURFACES,
    AppField.CHANGELOG,
    AppField.INSTALLS,
    AppField.PERMISSIONS,
    AppField.SCREENSHOTS,
    AppField.CERTIFICATES,
    AppField.RESTRICTION,
    AppField.CONTAINS_ADS,
    AppField.PLAY_GAMES,
    AppField.TAGLINE,
    AppField.COMMUNITY_VIDEOS
)
