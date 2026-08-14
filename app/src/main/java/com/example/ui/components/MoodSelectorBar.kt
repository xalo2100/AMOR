package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SleekRose
import com.example.ui.theme.SleekRoseGlow

val MOOD_STATES = listOf(
    "Coqueta",
    "Cariñosa",
    "Atrevida",
    "Tímida",
    "Intensa",
    "Juguetona"
)

@Composable
fun MoodSelectorBar(
    currentMood: String,
    onMoodSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MOOD_STATES) { mood ->
                val isSelected = mood.equals(currentMood, ignoreCase = true)
                val shape = RoundedCornerShape(20.dp)

                Surface(
                    modifier = Modifier
                        .testTag("mood_chip_$mood")
                        .clickable { onMoodSelected(mood) }
                        .border(
                            width = 1.dp,
                            color = if (isSelected) SleekRose.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f),
                            shape = shape
                        ),
                    shape = shape,
                    color = if (isSelected) SleekRoseGlow else Color.White.copy(alpha = 0.05f)
                ) {
                    Text(
                        text = "$mood Mood",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) SleekRose else Color(0xFF94A3B8),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

