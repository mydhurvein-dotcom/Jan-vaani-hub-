package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JanVaaniNavy
import com.example.ui.theme.JanVaaniSaffron

@Composable
fun AboutHubScreen(
    onClearCacheClick: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // App Logo
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.size(100.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.janvaani_logo),
                    contentDescription = "Jan Vaani Hub Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "जनवाणी हब (Jan Vaani Hub)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = JanVaaniNavy
        )

        Text(
            text = "क्षेत्रीय समाचार व लोक सूचना का आधिकारिक पोर्टल",
            style = MaterialTheme.typography.bodyMedium,
            color = JanVaaniSaffron,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = "संस्करण v1.0 • Android App",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "About",
                        tint = JanVaaniNavy
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "हमारे बारे में",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "जनवाणी हब (janvaanihub.blogspot.com) क्षेत्रीय जनता, किसानों, युवाओं और नागरिकों को त्वरित, विश्वसनीय और निष्पक्ष समाचार प्रदान करने के लिए प्रतिबद्ध है।",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://janvaanihub.blogspot.com"))
                        context.startActivity(browserIntent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("visit_blog_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = JanVaaniNavy)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Website"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ब्लॉग वेबसाइट पर जाएं (janvaanihub.blogspot.com)")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Storage & Cache Section
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = "Storage",
                        tint = JanVaaniNavy
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "ऑफ़लाइन डेटा व कैश",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "यह ऐप आपके द्वारा सहेजी गई ख़बरों और पुरानी समाचारों को स्थानीय डेटाबेस में सुरक्षित रखता है ताकि आप बिना इंटरनेट भी पढ़ सकें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onClearCacheClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_cache_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CleaningServices,
                        contentDescription = "Clear Cache"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("अनावश्यक कैश साफ़ करें")
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
