package com.sureshift.expenses.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.io.File

/**
 * Shows a bill photo from the app's own storage, downscaled so a 12MP camera
 * shot does not blow up memory on a cheap phone.
 */
@Composable
fun ReceiptThumb(path: String, modifier: Modifier = Modifier) {
    val bitmap = remember(path) {
        val file = File(path)
        if (!file.exists()) return@remember null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / sample > 1200) sample *= 2
        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Bill photo",
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxWidth().height(200.dp),
        )
    } else {
        EmptyNote("Bill photo is missing from storage.", modifier)
    }
}
