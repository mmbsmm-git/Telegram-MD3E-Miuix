package com.pixelgram.android.ui

/**
 * Display-layer switches carried over from the earlier no-ads branch.
 * These only hide UI entries; they do not touch TDLib, server state or
 * Premium entitlement checks.
 */
object UiCleaner {
    /** Hide the Premium / Stars / Business promo group in Settings. */
    const val HIDE_PREMIUM_PROMO = true
    /** Upstream pixelGram has no sponsored-message renderer; kept for parity. */
    const val HIDE_ADS = true
}
