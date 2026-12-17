package uk.motobay.app.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * The four springs every movement in the app uses, shared with the owner's other apps (Atrium's
 * animation spec). No screen sets its own timings.
 *
 * Choosing: is a finger on it, or is it leaving? [interactive]. Was it just let go after a pull?
 * [bouncy]. Is it small and tapped often? [snappy]. Otherwise [smooth].
 *
 * Springs follow the system animation setting (they shorten or snap when it is turned down),
 * and carry on from where they are when their target changes part-way.
 */
object MotoMotion {
    /** Pages, sheets, panels, cards arriving, anything coming to rest. No bounce. */
    fun <T> smooth(threshold: T? = null): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 200f, visibilityThreshold = threshold)

    /** Menus, pills, tabs, numbers rolling, small things popping out. A little bounce, quick. */
    fun <T> snappy(threshold: T? = null): SpringSpec<T> = spring(dampingRatio = 0.78f, stiffness = 380f, visibilityThreshold = threshold)

    /** Something let go after being pulled, and one-off nudges ([kick]). */
    fun <T> bouncy(threshold: T? = null): SpringSpec<T> = spring(dampingRatio = 0.58f, stiffness = 170f, visibilityThreshold = threshold)

    /** Following a finger, and things leaving: fast, almost no overshoot. */
    fun <T> interactive(threshold: T? = null): SpringSpec<T> = spring(dampingRatio = 0.86f, stiffness = 900f, visibilityThreshold = threshold)

    /** The speed to start [bouncy] at, from rest, for it to swing out by [by] before it comes back. */
    fun kick(by: Float): Float = by * KICK

    private const val KICK = 25.7f
}
