package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.MedicineForm
import com.example.ui.theme.LocalSonaliColors
import java.io.File

@Composable
fun ProductThumbnail(
    imagePath: String,
    formType: MedicineForm,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    cornerRadius: Dp = 10.dp,
    testTagName: String? = null,
) {
    val extendedColors = LocalSonaliColors.current
    val palette = extendedColors.categoryPaletteFor(formType)
    val imageFile = remember(imagePath) {
        if (imagePath.isNotBlank()) File(imagePath).takeIf { it.exists() && it.isFile } else null
    }
    var loadFailed by remember(imagePath) { mutableStateOf(false) }

    val baseModifier = modifier
        .size(size)
        .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = palette.containerBg,
        border = BorderStroke(1.dp, palette.border),
        modifier = baseModifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            if (imageFile != null && !loadFailed) {
                AsyncImage(
                    model = imageFile,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    onError = { loadFailed = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(cornerRadius)),
                )
            } else {
                MedicineFormIcon(
                    formType = formType,
                    contentDescription = contentDescription,
                    size = (size * 0.56f).coerceAtLeast(16.dp),
                )
            }
        }
    }
}
