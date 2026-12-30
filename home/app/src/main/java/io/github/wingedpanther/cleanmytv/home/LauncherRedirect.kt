package io.github.wingedpanther.cleanmytv.home

/** Fire TV can display its Settings grid inside HomeActivity_vNext, with the same window title. */
internal object LauncherRedirect {
    const val AMAZON = "com.amazon.tv.launcher"
    val SETTINGS_IDS = listOf("settings_card_view", "settings_nc_card_view").map { "$AMAZON:id/$it" }

    // Settings can open or close between retries. Check the current window when each callback runs.
    fun scheduleRetries(postDelayed: (Runnable, Long) -> Unit, mayRedirect: () -> Boolean, bringHome: () -> Unit) {
        for (delay in longArrayOf(300, 1200, 5300)) {
            postDelayed(Runnable { if (mayRedirect()) bringHome() }, delay)
        }
    }

    /** What to do about the window in front while the TV starts. */
    enum class Startup { WAIT, SEND_BACK, DONE }

    /**
     * At a restart the stock launcher is often up before the service, so its window event is never seen and
     * its home screen stayed until something else opened. The service looks at the window itself instead:
     * nothing readable yet, or the TV's own start screen, waits; Home in front ends it.
     */
    fun atStartup(stock: String, own: String, active: String?): Startup = when (active) {
        stock -> Startup.SEND_BACK
        own -> Startup.DONE
        else -> Startup.WAIT
    }
    /**
     * How long a plain cover may hide the stock home screen while ours is on its way. Android can take several
     * seconds to change screens just after a restart; the cover goes as soon as Home is really in front, and
     * after this whatever happened, so it can't get stuck.
     */
    fun coverMs(sinceBootMs: Long): Long = if (sinceBootMs < 2 * 60_000L) 20_000L else 6_000L

    /**
     * Android says the Home button was pressed before it opens the stock launcher, so the cover can be up first.
     * Short: the launcher's own window event makes it last, and without one nothing needs hiding.
     */
    const val HOME_PRESS_COVER_MS = 1_500L
    fun homePressed(stock: String, reason: String?): Boolean = stock == GOOGLE_TV && reason == "homekey"

    /** Android still fades the stock launcher out for a moment after Home has the buttons. */
    const val FADE_MS = 450L

    /** How often the service looks at a restart, and for how long. */
    const val STARTUP_EVERY_MS = 400L
    const val STARTUP_FOR_MS = 45_000L

    /** Google TV's launcher, which also shows voice search results in its home screen. */
    const val GOOGLE_TV = "com.google.android.apps.tv.launcherx"
    /**
     * Google TV's launcher opens this for a moment by itself when the TV wakes after a long sleep, then its home
     * screen. Nobody asked for either, so it must not count as [OnPurpose]: Google's home screen then stayed
     * in front until a button was pressed (BRAVIA 5).
     */
    fun wakesUp(cls: String?): Boolean = cls == "$GOOGLE_TV.coreservices.bootmode.DispatchActivity"

    /** Google's Assistant: it hands voice search results to Google TV's launcher, or opens the app asked for. */
    const val ASSISTANT = "com.google.android.katniss"

    /**
     * A stock home screen someone asked for: voice search results, which open in Google TV's home screen after
     * the Assistant or launcherx's own deep link. Sending those back to Home lost the results. A home window
     * within 5 s of either counts, and so do its repeats in the next 1.5 s while the results page settles. A
     * later one, Home pressed on the results page, goes back as usual.
     */
    class OnPurpose(private val windowMs: Long = 5_000, private val burstMs: Long = 1_500, private val assistantMs: Long = 30_000) {
        private var until = 0L
        private var assistantUntil = 0L
        fun opened(now: Long) { until = now + windowMs }

        /**
         * The Assistant's window. Gemini can take longer than 5 s to answer, and its results then came after the
         * window had closed and Home covered them (#225). So the next home window counts however long it took,
         * up to [assistantMs] after the Assistant's last window, unless another app came up first.
         */
        fun assistantUp(now: Long) { opened(now); assistantUntil = now + assistantMs }

        /** Another app's screen: whatever the Assistant was doing is over. */
        fun otherApp() { assistantUntil = 0L }

        fun isOn(now: Long): Boolean {
            if (now < assistantUntil) { assistantUntil = 0L; until = now + burstMs; return true }
            return (now < until).also { if (it) until = minOf(until, now + burstMs) }
        }
    }

    /**
     * Whether a window ends the wait to bring Home back: another app's screen. Panels, toasts and the volume bar
     * don't, and neither does Home's own screen: Google TV's launcher can restart its home screen just after
     * Home came up, with no window event, and the later retries catch that (Sony XR-55X90K).
     */
    fun cancels(activity: Boolean, ownHome: Boolean): Boolean = activity && !ownHome

    // A missing or different active window is not evidence that Amazon Home is still in front.
    fun mayReturn(target: String, activePackage: String?, settingsVisible: Boolean): Boolean =
        activePackage == target && !(target == AMAZON && settingsVisible)
}
