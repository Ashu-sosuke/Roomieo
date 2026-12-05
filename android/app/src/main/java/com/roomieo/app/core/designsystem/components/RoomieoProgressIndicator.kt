package com.roomieo.app.core.designsystem.components

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roomieo.app.R
import com.roomieo.app.core.designsystem.theme.RoomieoTheme

@Composable
fun RoomieoProgressIndicator(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.cd_step_indicator, currentStep, totalSteps)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (step in 1..totalSteps) {
            val isCompletedOrCurrent = step <= currentStep
            val color = if (isCompletedOrCurrent) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Preview(name = "Progress - Step 2 of 5")
@Preview(name = "Progress - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomieoProgressIndicatorPreview() {
    RoomieoTheme {
        RoomieoProgressIndicator(
            currentStep = 2,
            totalSteps = 5,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "Progress - Step 5 of 5")
@Composable
private fun RoomieoProgressIndicatorCompletePreview() {
    RoomieoTheme {
        RoomieoProgressIndicator(
            currentStep = 5,
            totalSteps = 5,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
