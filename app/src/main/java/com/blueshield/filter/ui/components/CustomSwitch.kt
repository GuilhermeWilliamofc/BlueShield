package com.blueshield.filter.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.blueshield.filter.R
import com.blueshield.filter.ui.theme.*

/**
 * Toggle customizado conforme preview.html:
 * - Dimensões: 64x36dp
 * - Thumb: 28dp, cor #E3DFFF
 * - ON: trilho #00A572, ✓ #4EDEA3 (18dp) no thumb
 * - OFF: trilho #312F5F, ✕ #D8C3AD (18dp) no thumb
 */
@Composable
fun CustomSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 28.dp else 4.dp,
        animationSpec = tween(durationMillis = 200),
        label = "thumb_offset"
    )

    Box(
        modifier = modifier
            .size(width = 64.dp, height = 36.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
                color = if (checked) SecondaryContainer else SurfaceContainerHighest
            )
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        // Thumb
        Box(
            modifier = Modifier
                .size(28.dp)
                .offset(x = thumbOffset, y = 0.dp)
                .clip(CircleShape)
                .background(InverseSurface),  // #E3DFFF
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(if (checked) R.drawable.ic_check else R.drawable.ic_close),
                contentDescription = if (checked) "Ligado" else "Desligado",
                tint = if (checked) Secondary else OnSurfaceVariant,  // #4EDEA3 : #D8C3AD
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
