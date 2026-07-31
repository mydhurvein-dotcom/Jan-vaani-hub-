package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JanVaaniGreen
import com.example.ui.theme.JanVaaniNavy
import com.example.ui.theme.JanVaaniSaffron

data class CategoryItem(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val badgeColor: Color
)

@Composable
fun CategoriesScreen(
    onCategorySelect: (String) -> Unit
) {
    val categoriesList = listOf(
        CategoryItem(
            name = "क्षेत्रीय समाचार",
            description = "स्थानीय प्रशासन, दुर्घटना, विकास व महत्वपूर्ण समाचार",
            icon = Icons.Default.LocationCity,
            badgeColor = JanVaaniNavy
        ),
        CategoryItem(
            name = "योजनाएं व विकास",
            description = "सरकारी योजनाएं, जल जीवन, आवास व इंफ्रास्ट्रक्चर",
            icon = Icons.Default.AccountBalance,
            badgeColor = JanVaaniSaffron
        ),
        CategoryItem(
            name = "कृषि व किसान",
            description = "एमएसपी, फसल सलाह, मौसम अलर्ट व कृषि मंडी भाव",
            icon = Icons.Default.Grass,
            badgeColor = JanVaaniGreen
        ),
        CategoryItem(
            name = "शिक्षा व रोजगार",
            description = "रोजगार मेले, भर्ती परीक्षाएं, स्कूल व कॉलेज अपडेट्स",
            icon = Icons.Default.Work,
            badgeColor = JanVaaniNavy
        ),
        CategoryItem(
            name = "जनवाणी",
            description = "नागरिकों की आवाज, शिकायतें, जनहित मुद्दे व सुझाव",
            icon = Icons.Default.Campaign,
            badgeColor = JanVaaniSaffron
        ),
        CategoryItem(
            name = "सभी",
            description = "जनवाणी हब की सभी ख़बरें और बुलेटिन",
            icon = Icons.Default.Newspaper,
            badgeColor = JanVaaniGreen
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "समाचार श्रेणियां (Categories)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "अपनी रुचि के अनुसार क्षेत्रीय समाचार चुनें",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(categoriesList) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clickable { onCategorySelect(item.name) }
                        .testTag("category_card_${item.name}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = item.badgeColor.copy(alpha = 0.15f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.name,
                                    tint = item.badgeColor
                                )
                            }
                        }

                        Column {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
