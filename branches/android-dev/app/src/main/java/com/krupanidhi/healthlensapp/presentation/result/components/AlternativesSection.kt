package com.krupanidhi.healthlensapp.presentation.result.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.krupanidhi.healthlensapp.presentation.result.ProductAlternative

@Composable
fun AlternativesSection(alternatives: List<ProductAlternative>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Healthier Alternatives", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            // Correct items call for List<ProductAlternative>
            items(alternatives) { alternative ->
                AlternativeCard(alternative)
            }
        }
    }
}

@Composable
private fun AlternativeCard(alternative: ProductAlternative) {
    Card(
        modifier = Modifier.width(140.dp)
    ) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(alternative.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = alternative.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Text(
                text = alternative.name,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}
