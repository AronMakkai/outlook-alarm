package com.example.outlookalarm

import android.content.Context
import android.content.pm.PackageManager

object AppUtil {
    /** The app's name as shown on the phone, or the package name if it can't be found. */
    fun label(ctx: Context, pkg: String): String = try {
        val pm = ctx.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        pkg
    }
}
