package com.example.fitness30.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fitness30.model.DayStatus
import com.example.fitness30.model.Tip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import com.example.fitness30.data.DayStatusRepository
import com.example.fitness30.model.TipsRepository
import kotlinx.coroutines.launch

@Composable
fun TipCard(
    tip: Tip,
    status: DayStatus,
    onSetStatus: (day: Int, DayStatus) -> Unit,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        when (status) {
                            DayStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                            DayStatus.MISSED -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tip.day.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = tip.titleRes),
                    style = MaterialTheme.typography.displayMedium,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(id = tip.descriptionRes),
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Image(
                painter = painterResource(id = tip.imageRes),
                contentDescription = stringResource(id = tip.titleRes),
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { onSetStatus(tip.day, DayStatus.NONE) }
            ) {
                Text("Clear")
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { onSetStatus(tip.day, DayStatus.MISSED) }
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Missed"
                )
            }

            IconButton(
                onClick = { onSetStatus(tip.day, DayStatus.COMPLETED) }
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed"
                )
            }
        }
    }
}

@Composable
fun TipsListWithPersistence(
    dayStatusRepository: DayStatusRepository,
    modifier: Modifier = Modifier
) {
    val statuses by dayStatusRepository.statusesFlow.collectAsState(initial = List(30) { DayStatus.NONE })

    val tips = TipsRepository.tips

    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(tips.size) { idx ->
            val tip = tips[idx]
            val status = statuses.getOrElse(idx) { DayStatus.NONE }
            TipCard(
                tip = tip,
                status = status,
                onSetStatus = { day, newStatus ->
                    scope.launch {
                        dayStatusRepository.setStatusForDay(day, newStatus)
                    }
                }
            )
        }
    }
}