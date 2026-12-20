package com.duoc.pizzeriaapp.utils

import android.view.View
import android.view.animation.AnimationUtils
import com.duoc.pizzeriaapp.R

object AnimationUtilsHelper {
    fun fadeIn(view: View) {
        view.visibility = View.VISIBLE
        view.startAnimation(AnimationUtils.loadAnimation(view.context, R.anim.fade_in))
    }

    fun fadeOut(view: View) {
        view.startAnimation(AnimationUtils.loadAnimation(view.context, R.anim.fade_out))
        view.visibility = View.GONE
    }
}