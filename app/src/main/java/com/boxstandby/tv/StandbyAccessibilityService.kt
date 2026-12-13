package com.boxstandby.tv

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent

class StandbyAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (instance === this) instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var instance: StandbyAccessibilityService? = null

        fun isConnected(): Boolean = instance != null

        fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

        /**
         * Asks the accessibility service for Android's lock-screen action.
         *
         * This is the strongest standby-like action a normal app can request. It is not the same
         * as cutting power to the box: some TV firmware will enter standby, others only lock or
         * dim the screen. True sleep needs the privileged PowerManager.goToSleep().
         */
        fun requestStandby(): Boolean {
            val service = instance ?: return false
            if (!isSupported()) return false
            return service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
        }
    }
}
