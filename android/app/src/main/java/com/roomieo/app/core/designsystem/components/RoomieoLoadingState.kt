package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun RoomieoLoadingState(
    modifier: Modifier = Modifier,
    message: String? = stringResource(R.string.loading)
) {
    val cdMessage = stringResource(R.string.cd_loading_indicator)

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = cdMessage },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 4.dp
            )
            if (message != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Loading State - Light")
@Preview(name = "Loading State - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoLoadingStatePreview() {
    RoomieoTheme {
        RoomieoLoadingState(message = "Finding flatmates in Dehradun...")
    }
}
