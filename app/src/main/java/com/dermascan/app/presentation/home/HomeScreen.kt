package com.dermascan.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dermascan.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onNewAnalysis: () -> Unit = {}) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(id = R.string.app_name)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.home_placeholder),
                style = MaterialTheme.typography.bodyLarge
            )
            androidx.compose.material3.Button(
                onClick = onNewAnalysis,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(text = stringResource(id = R.string.home_new_analysis))
            }
        }
    }
}
