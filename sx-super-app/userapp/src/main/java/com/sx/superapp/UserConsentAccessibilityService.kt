package com.sx.superapp

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Optional user-enabled service. It deliberately does not inspect screen content.
 */
class UserConsentAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No collection or processing of accessibility content.
    }
    override fun onInterrupt() {}
}
