package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CognitivePillar
import com.example.data.model.IqEstimate

@Composable
fun IqGaugeCard(
    estimate: IqEstimate,
    playerAge: Int,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val secondary = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Indice de progression cognitive",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                modifier = Modifier.size(width = 210.dp, height = 122.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                val normalized = ((estimate.estimatedIq - 75f) / 80f).coerceIn(0.05f, 1f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val arcSize = Size(size.width - stroke, (size.width - stroke))
                    val topLeft = Offset(stroke / 2f, stroke / 2f)

                    drawArc(
                        color = track,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primary,
                        startAngle = 180f,
                        sweepAngle = 180f * normalized,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = "${estimate.estimatedIq}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Calibré pour $playerAge ans",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Indice de confiance",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = estimate.confidenceLabelFr,
                        style = MaterialTheme.typography.labelLarge,
                        color = secondary
                    )
                }
                LinearProgressIndicator(
                    progress = { estimate.confidenceProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = secondary,
                    trackColor = track,
                    strokeCap = StrokeCap.Round
                )
            }

            Text(
                text = "Indicateur ludique calculé localement à partir de vos résultats, de la difficulté des niveaux et de vos quatre domaines de jeu. Il ne mesure pas le QI réel.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CognitivePillarsCard(
    pillarScores: Map<CognitivePillar, Int>,
    iqHistory: List<Int>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, outline)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Piliers Cognitifs",
                style = MaterialTheme.typography.titleMedium
            )

            CognitivePillar.entries.forEach { pillar ->
                val value = pillarScores[pillar] ?: 0
                val barColor = pillarAccentColor(pillar)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = pillar.labelFr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "$value / 100",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (value / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            if (iqHistory.size >= 2) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Évolution de l'indice",
                    style = MaterialTheme.typography.titleMedium
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(vertical = 4.dp)
                ) {
                    val minIq = (iqHistory.minOrNull() ?: 80) - 5
                    val maxIq = (iqHistory.maxOrNull() ?: 120) + 5
                    val range = (maxIq - minIq).coerceAtLeast(10).toFloat()
                    val stepX = size.width / (iqHistory.size - 1).coerceAtLeast(1)

                    val path = Path()
                    iqHistory.forEachIndexed { idx, iq ->
                        val x = idx * stepX
                        val y = size.height - ((iq - minIq) / range) * size.height
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = primary,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    iqHistory.forEachIndexed { idx, iq ->
                        val x = idx * stepX
                        val y = size.height - ((iq - minIq) / range) * size.height
                        drawCircle(
                            color = primary,
                            radius = 4.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}
