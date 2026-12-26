package com.newtube.mobile.compose.misc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.newtube.mobile.compose.components.ExpressiveImage
import com.newtube.mobile.compose.components.ExpressiveStateMessage
import com.newtube.mobile.compose.theme.MeeTubeTokens

@Immutable
data class NotificationItemUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val avatarUrl: String? = null,
    val timestamp: String? = null,
)

@Composable
fun NotificationsScreen(
    items: List<NotificationItemUi>,
    onBack: () -> Unit,
    onItemClick: (NotificationItemUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    SimpleScaffold(title = "Notifications", onBack = onBack, modifier = modifier) {
        if (items.isEmpty()) {
            ExpressiveStateMessage(
                title = "You're all caught up",
                subtitle = "New uploads and replies will appear here.",
                icon = Icons.Rounded.Notifications,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                itemsIndexed(items, key = { _, it -> it.id }) { index, item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MeeTubeTokens.SpaceMd, vertical = 1.dp)
                            .clip(MeeTubeTokens.segmentedShape(index, items.size))
                            .clickable { onItemClick(item) },
                        shape = MeeTubeTokens.segmentedShape(index, items.size),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ExpressiveImage(
                                url = item.avatarUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (!item.thumbnailUrl.isNullOrBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                ExpressiveImage(
                                    url = item.thumbnailUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(width = 76.dp, height = 44.dp)
                                        .clip(RoundedCornerShape(MeeTubeTokens.RadiusXs)),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CodePairingScreen(
    title: String,
    instructions: String,
    url: String,
    code: String,
    icon: ImageVector = Icons.Rounded.QrCode2,
    onBack: () -> Unit,
    onOpenBrowser: () -> Unit,
    onCopyCode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SimpleScaffold(title = title, onBack = onBack, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MeeTubeTokens.SpaceLg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(36.dp))
                }
            }
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceLg))
            Text(
                text = instructions,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceMd))
            Surface(
                shape = RoundedCornerShape(MeeTubeTokens.RadiusLg),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = code.ifBlank { "—" },
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = url,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceLg))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = onCopyCode, shape = RoundedCornerShape(MeeTubeTokens.RadiusPill)) {
                    Text("Copy code")
                }
                Button(onClick = onOpenBrowser, shape = RoundedCornerShape(MeeTubeTokens.RadiusPill)) {
                    Text("Open browser")
                }
            }
        }
    }
}

@Composable
fun UpdateScreen(
    versionName: String,
    changelog: String,
    isDownloading: Boolean,
    progress: Float,
    onBack: () -> Unit,
    onInstallOrDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SimpleScaffold(title = "Update available", onBack = onBack, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MeeTubeTokens.SpaceLg),
        ) {
            Surface(
                shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(MeeTubeTokens.SpaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "MeeTube $versionName",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Material 3 Expressive build",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceMd))
            Text(
                text = changelog,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (isDownloading) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            }
            Button(
                onClick = onInstallOrDownload,
                enabled = !isDownloading,
                shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (isDownloading) "Downloading…" else "Update now")
            }
        }
    }
}

@Composable
fun AddDeviceScreen(
    code: String,
    onBack: () -> Unit,
    onCopyCode: () -> Unit,
    modifier: Modifier = Modifier,
) = CodePairingScreen(
    title = "Link TV device",
    instructions = "Enter this code on your TV's MeeTube app to pair your phone.",
    url = "youtube.com/activate",
    code = code,
    icon = Icons.Rounded.Tv,
    onBack = onBack,
    onOpenBrowser = onCopyCode,
    onCopyCode = onCopyCode,
    modifier = modifier,
)

@Composable
fun AboutScreen(
    versionName: String,
    description: String,
    onBack: () -> Unit,
    onOpenSource: () -> Unit,
    onCheckUpdates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SimpleScaffold(title = "About MeeTube", onBack = onBack, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(MeeTubeTokens.SpaceLg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(MeeTubeTokens.RadiusXl),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(84.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "M",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "MeeTube",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Version $versionName",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceMd))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(MeeTubeTokens.SpaceLg))
            Button(
                onClick = onCheckUpdates,
                shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Check for updates")
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = onOpenSource,
                shape = RoundedCornerShape(MeeTubeTokens.RadiusPill),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("GitHub repository")
            }
        }
    }
}

@Composable
private fun SimpleScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}
