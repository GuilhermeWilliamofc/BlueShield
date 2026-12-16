package com.blueshield.filter.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.blueshield.filter.R
import com.blueshield.filter.ui.theme.*

@Composable
fun SleepTipsScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Título
        Text(
            text = "Dicas de Saúde",
            style = MaterialTheme.typography.displayLarge,
            color = OnSurface
        )
        
        Text(
            text = "Proteja seus olhos e melhore seu sono",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        
        // Mascote
        Image(
            painter = painterResource(R.drawable.nuvem_feliz_2),
            contentDescription = "Mascote inteligente",
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Dica 1: Regra 20-20-20
        TipCard(
            iconRes = R.drawable.ic_visibility,
            title = "Regra 20-20-20",
            description = "A cada 20 minutos de tela, olhe para algo a 6 metros de distância por 20 segundos para descansar seus músculos oculares.",
            iconTint = Tertiary
        )
        
        // Dica 2: Luz Azul e Melatonina
        TipCard(
            iconRes = R.drawable.ic_light_mode,
            title = "Luz Azul e Melatonina",
            description = "A luz azul suprime a produção de melatonina, o hormônio do sono. Usar o filtro 2-3 horas antes de dormir ajuda seu corpo a se preparar naturalmente para o descanso.",
            iconTint = Tertiary
        )
        
        // Dica 3: Distância Ideal
        TipCard(
            iconRes = R.drawable.ic_straighten,
            title = "Distância Ideal",
            description = "Mantenha seu smartphone a pelo menos 40cm dos olhos. Para computadores, a distância ideal é de um braço estendido (50-70cm).",
            iconTint = Tertiary
        )
        
        // Dica 4: Iluminação Ambiente
        TipCard(
            iconRes = R.drawable.ic_wb_incandescent,
            title = "Iluminação Ambiente",
            description = "Evite usar telas no escuro total. Mantenha uma luz suave no ambiente para reduzir o contraste e o esforço dos seus olhos.",
            iconTint = Tertiary
        )
        
        // Dica 5: Lembre-se de Piscar
        TipCard(
            iconRes = R.drawable.ic_remove_red_eye,
            title = "Lembre-se de Piscar",
            description = "Ao usar telas, piscamos 66% menos. Isso causa olhos secos e irritação. Faça pausas conscientes para piscar completamente.",
            iconTint = Tertiary
        )
        
        // Dica 6: Rotina de Sono
        TipCard(
            iconRes = R.drawable.ic_hotel,
            title = "Rotina de Sono",
            description = "Desligue todas as telas pelo menos 30 minutos antes de dormir. Use esse tempo para relaxar com um livro ou meditação.",
            iconTint = Tertiary
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun TipCard(
    iconRes: Int,
    title: String,
    description: String,
    iconTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(999.dp),
                color = SurfaceContainerHighest
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
        }
    }
}
