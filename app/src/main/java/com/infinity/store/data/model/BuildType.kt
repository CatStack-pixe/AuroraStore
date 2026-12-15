/*
 * SPDX-FileCopyrightText: 2026 Aurora OSS
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.infinity.store.data.model

enum class BuildType(val packageName: String) {
    RELEASE("com.infinity.store"),
    NIGHTLY("com.infinity.store.nightly"),
    DEBUG("com.infinity.store.debug");

    companion object {

        /**
         * Returns package names for all possible build types
         */
        val PACKAGE_NAMES: List<String>
            get() = BuildType.entries.map { it.packageName }
    }
}
