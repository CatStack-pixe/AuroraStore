/*
 * SPDX-FileCopyrightText: 2025 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.data

data class PageResult<T>(
    val items: List<T>,
    val hasMore: Boolean = items.isNotEmpty()
)
