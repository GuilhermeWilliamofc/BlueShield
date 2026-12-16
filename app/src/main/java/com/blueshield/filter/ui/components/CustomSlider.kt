package com.blueshield.filter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blueshield.filter.R
import com.blueshield.filter.ui.theme.*

/**
 * Slider customizado conforme preview.html:
 * - Trilho: 24dp de altura, fundo #0A0538
 * - Preenchimento: 16dp de altura, gradiente #F59E0B → #FFC174
 * - Chip de valor: fundo #312F5F, texto #FFC174
 * - Botões stepper: 44x44dp, raio 16dp
 */
@Composable
fun CustomSlider(
    title: String,
    description: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    valueLabel: String,
    iconRes: Int,
    iconTint: Color,
    valueTint: Color = Primary,
    gradientColors: List<Color> = listOf(PrimaryContainer, Primary),
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header: ícone + título | chip de valor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                }
                
                // Chip de valor
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceContainerHighest
                ) {
                    Text(
                        text = valueLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = valueTint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Descrição
            Text(
                text = description,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = OnSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Controles: botão - | barra de progresso | botão +
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botão -
                IconButton(
                    onClick = {
                        val step = (valueRange.endInclusive - valueRange.start) / (steps + 1)
                        val newValue = (value - step).coerceIn(valueRange)
                        onValueChange(newValue)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerHigh)
                ) {
                    Text(
                        text = "−",
                        fontSize = 24.sp,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Barra de progresso customizada
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SurfaceContainerLowest),  // #0A0538
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Preenchimento com gradiente
                    val progress = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                brush = Brush.horizontalGradient(gradientColors)
                            )
                    )
                }
                
                // Botão +
                IconButton(
                    onClick = {
                        val step = (valueRange.endInclusive - valueRange.start) / (steps + 1)
                        val newValue = (value + step).coerceIn(valueRange)
                        onValueChange(newValue)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceContainerHigh)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = "Aumentar",
                        tint = OnSurface
                    )
                }
            }
        }
    }
}
