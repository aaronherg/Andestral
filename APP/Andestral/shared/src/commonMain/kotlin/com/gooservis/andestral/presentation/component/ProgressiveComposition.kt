package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos

/**
 * Gives navigation and controls their first frame before composing card-heavy
 * collections. Subsequent items are introduced in small frame-sized batches.
 */
@Composable
fun rememberProgressiveItemCount(
    total: Int,
    resetKey: Any? = total,
    batchSize: Int = 2
): Int {
    var visible by remember(resetKey) { mutableIntStateOf(0) }

    LaunchedEffect(resetKey, total, batchSize) {
        visible = 0
        withFrameNanos { }
        while (visible < total) {
            visible = (visible + batchSize.coerceAtLeast(1)).coerceAtMost(total)
            if (visible < total) withFrameNanos { }
        }
    }

    return visible
}
