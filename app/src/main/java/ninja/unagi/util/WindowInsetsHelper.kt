package ninja.unagi.util

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding

object WindowInsetsHelper {
  private val EDGE_INSET_TYPES =
    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()

  fun applyEdgeToEdge(activity: ComponentActivity) {
    activity.enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
    )
  }

  fun applyToolbarInsets(toolbar: View) {
    val initialLeft = toolbar.paddingLeft
    val initialTop = toolbar.paddingTop
    val initialRight = toolbar.paddingRight
    ViewCompat.setOnApplyWindowInsetsListener(toolbar) { view, insets ->
      val bars = insets.getInsets(EDGE_INSET_TYPES)
      view.updatePadding(
        left = initialLeft + bars.left,
        top = initialTop + bars.top,
        right = initialRight + bars.right
      )
      insets
    }
  }

  fun applyHorizontalInsets(view: View) {
    val initialLeft = view.paddingLeft
    val initialRight = view.paddingRight
    ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
      val bars = insets.getInsets(EDGE_INSET_TYPES)
      target.updatePadding(
        left = initialLeft + bars.left,
        right = initialRight + bars.right
      )
      insets
    }
  }

  fun applyBottomInsets(view: View) {
    val initialLeft = view.paddingLeft
    val initialRight = view.paddingRight
    val initialBottom = view.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
      val bars = insets.getInsets(EDGE_INSET_TYPES)
      target.updatePadding(
        left = initialLeft + bars.left,
        right = initialRight + bars.right,
        bottom = initialBottom + bars.bottom
      )
      insets
    }
  }

  fun applyVerticalInsets(view: View) {
    val initialLeft = view.paddingLeft
    val initialTop = view.paddingTop
    val initialRight = view.paddingRight
    val initialBottom = view.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
      val bars = insets.getInsets(EDGE_INSET_TYPES)
      target.updatePadding(
        left = initialLeft + bars.left,
        top = initialTop + bars.top,
        right = initialRight + bars.right,
        bottom = initialBottom + bars.bottom
      )
      insets
    }
  }

  fun applyFabInsets(fab: View) {
    val lp = fab.layoutParams as? ViewGroup.MarginLayoutParams ?: return
    val initialRight = lp.rightMargin
    val initialBottom = lp.bottomMargin
    ViewCompat.setOnApplyWindowInsetsListener(fab) { target, insets ->
      val bars = insets.getInsets(EDGE_INSET_TYPES)
      target.updateLayoutParams<ViewGroup.MarginLayoutParams> {
        rightMargin = initialRight + bars.right
        bottomMargin = initialBottom + bars.bottom
      }
      insets
    }
  }

  fun requestApplyInsets(view: View) {
    ViewCompat.requestApplyInsets(view)
  }
}
