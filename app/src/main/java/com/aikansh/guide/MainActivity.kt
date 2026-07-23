package com.aikansh.guide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.RectangleShape
import com.aikansh.guide.ui.theme.GUIDETheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GUIDETheme {
                GuideHomeScreen()
            }
        }
    }
}

@Composable
private fun GuideHomeScreen() {
    var status by rememberSaveable { mutableStateOf("READY") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "GUIDE",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                letterSpacing = 4.sp
            )
            Text(text = "• • • — — — • • •")
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(28.dp))
            Text(text = status, style = MaterialTheme.typography.labelLarge)
            Text(
                text = "Communication made tactile.",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { status = "CONVERSATION COMING NEXT" },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = "START CONVERSATION", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { status = "TYPE A MESSAGE COMING NEXT" },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                shape = RectangleShape
            ) {
                Text(text = "TYPE A MESSAGE")
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedButton(
                onClick = { status = "MORSE LESSONS COMING NEXT" },
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape
            ) {
                Text(text = "LEARN MORSE")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "HOME  •  LEARN  •  SETTINGS")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GuideHomeScreenPreview() {
    GUIDETheme {
        GuideHomeScreen()
    }
}
