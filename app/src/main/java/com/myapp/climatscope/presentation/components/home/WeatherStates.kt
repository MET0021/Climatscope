package com.myapp.climatscope.presentation.components.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import com.myapp.climatscope.R
import com.myapp.climatscope.presentation.theme.ClimatScopeTheme
import com.myapp.climatscope.presentation.theme.DarkPreview
import com.myapp.climatscope.presentation.theme.LargeFontPreview
import com.myapp.climatscope.presentation.theme.LightPreview
import com.myapp.climatscope.presentation.theme.Corners
import com.myapp.climatscope.presentation.theme.Spacing

/** Squelette de la carte météo pendant le chargement (formes statiques, sans animation). */
@Composable
fun WeatherLoading(modifier: Modifier = Modifier) {
    val loadingLabel = stringResource(R.string.weather_loading)
    val block = MaterialTheme.colorScheme.surfaceVariant
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = loadingLabel },
        shape = RoundedCornerShape(Corners.large),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.l),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            Box(Modifier.fillMaxWidth(0.5f).height(24.dp).clip(RoundedCornerShape(Corners.small)).background(block))
            Box(Modifier.fillMaxWidth(0.3f).height(16.dp).clip(RoundedCornerShape(Corners.small)).background(block))
            Spacer(modifier = Modifier.height(Spacing.s))
            Box(Modifier.fillMaxWidth(0.4f).height(64.dp).clip(RoundedCornerShape(Corners.small)).background(block))
            Box(Modifier.fillMaxWidth(0.6f).height(16.dp).clip(RoundedCornerShape(Corners.small)).background(block))
        }
    }
}

/** La permission de localisation a été refusée : proposer les deux solutions sans charger de ville à l'insu de l'utilisateur. */
@Composable
fun LocationDenied(
    onAllowLocation: () -> Unit,
    onChooseCity: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.LocationOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(Spacing.s))
            Text(
                text = stringResource(R.string.location_denied_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.location_denied_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(Spacing.m))
            Button(onClick = onAllowLocation) {
                Text(stringResource(R.string.permission_grant))
            }
            TextButton(onClick = onChooseCity, modifier = Modifier.heightIn(min = Spacing.minTouchTarget)) {
                Text(stringResource(R.string.permission_manual))
            }
        }
    }
}

@Composable
fun WeatherError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.large),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(Spacing.m))
            Text(
                text = stringResource(R.string.error_loading_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(Spacing.m))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(Spacing.xs))
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}

@Composable
fun NoCitySelected(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.medium),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Cloud,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(Spacing.s))
            Text(
                text = stringResource(R.string.cities_empty_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.home_cities_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@LightPreview
@DarkPreview
@LargeFontPreview
@Composable
private fun WeatherErrorPreview() {
    ClimatScopeTheme {
        WeatherError(message = "Impossible de charger les données.", onRetry = {}, modifier = Modifier.padding(16.dp))
    }
}

@LightPreview
@DarkPreview
@Composable
private fun WeatherLoadingPreview() {
    ClimatScopeTheme { WeatherLoading(modifier = Modifier.padding(16.dp)) }
}

@LightPreview
@DarkPreview
@Composable
private fun LocationDeniedPreview() {
    ClimatScopeTheme {
        LocationDenied(onAllowLocation = {}, onChooseCity = {}, modifier = Modifier.padding(16.dp))
    }
}

@LightPreview
@Composable
private fun NoCitySelectedPreview() {
    ClimatScopeTheme { NoCitySelected(modifier = Modifier.padding(16.dp)) }
}
