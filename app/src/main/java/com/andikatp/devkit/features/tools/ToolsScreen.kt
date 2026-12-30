package com.andikatp.devkit.features.tools

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andikatp.devkit.core.components.CyberGridBackground
import androidx.compose.ui.tooling.preview.Preview
import com.andikatp.devkit.core.theme.DevkitTheme

@Composable
fun ToolsScreen(
    modifier: Modifier = Modifier,
    viewModel: ToolsViewModel = viewModel()
) {
    val windowAnimationScale by viewModel.windowAnimationScale.collectAsStateWithLifecycle()
    val transitionAnimationScale by viewModel.transitionAnimationScale.collectAsStateWithLifecycle()
    val animatorDurationScale by viewModel.animatorDurationScale.collectAsStateWithLifecycle()
    val pointerLocation by viewModel.pointerLocation.collectAsStateWithLifecycle()
    val stayAwake by viewModel.stayAwake.collectAsStateWithLifecycle()
    val layoutBounds by viewModel.layoutBounds.collectAsStateWithLifecycle()
    val gpuOverdraw by viewModel.gpuOverdraw.collectAsStateWithLifecycle()
    val forceRtl by viewModel.forceRtl.collectAsStateWithLifecycle()

    CyberGridBackground(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Developer Tools",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "System settings & advanced controls panel.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = "100% FREE",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // Category 1: Animations
            item {
                ToolCategoryCard(
                    title = "Animations",
                    icon = Icons.Rounded.Animation,
                    description = "Control window transition and animator speeds"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SettingScaleSelector(
                            title = "Window Animation Scale",
                            value = windowAnimationScale,
                            onValueChange = { viewModel.setWindowAnimationScale(it) }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        SettingScaleSelector(
                            title = "Transition Animation Scale",
                            value = transitionAnimationScale,
                            onValueChange = { viewModel.setTransitionAnimationScale(it) }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        SettingScaleSelector(
                            title = "Animator Duration Scale",
                            value = animatorDurationScale,
                            onValueChange = { viewModel.setAnimatorDurationScale(it) }
                        )
                    }
                }
            }

            // Category 2: Display & Debug Overlays
            item {
                ToolCategoryCard(
                    title = "Display & Debug Overlays",
                    icon = Icons.Rounded.Visibility,
                    description = "Visual debugging and screen layout overlays"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToolSwitchRow(
                            title = "Pointer Location",
                            subtitle = "Show touch coordinates & pointer trail overlay",
                            checked = pointerLocation,
                            onCheckedChange = { viewModel.setPointerLocation(it) }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        ToolSwitchRow(
                            title = "Show Layout Bounds",
                            subtitle = "Display clip bounds, margins, and layout padding",
                            checked = layoutBounds,
                            onCheckedChange = { viewModel.setLayoutBounds(it) }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        ToolSwitchRow(
                            title = "Show GPU Overdraw",
                            subtitle = "Highlight overdrawn screen areas with color profiling",
                            checked = gpuOverdraw,
                            onCheckedChange = { viewModel.setGpuOverdraw(it) }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        ToolSwitchRow(
                            title = "Force RTL Layout Direction",
                            subtitle = "Mirror layout direction for Right-To-Left languages",
                            checked = forceRtl,
                            onCheckedChange = { viewModel.setForceRtl(it) }
                        )
                    }
                }
            }

            // Category 3: System Power & Hardware
            item {
                ToolCategoryCard(
                    title = "System Power & Hardware",
                    icon = Icons.Rounded.Power,
                    description = "Power management and charging preferences"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToolSwitchRow(
                            title = "Stay Awake While Plugged In",
                            subtitle = "Prevent screen timeout while connected to AC or USB",
                            checked = stayAwake,
                            onCheckedChange = { viewModel.setStayAwake(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToolCategoryCard(
    title: String,
    icon: ImageVector,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
fun SettingScaleSelector(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val scales = listOf(0f, 0.5f, 1f, 1.5f, 2f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "%.1fx".format(value),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Quick Selector Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            scales.forEach { scale ->
                val selected = kotlin.math.abs(value - scale) < 0.05f
                FilterChip(
                    selected = selected,
                    onClick = { onValueChange(scale) },
                    label = {
                        Text(
                            text = if (scale == 0f) "Off" else "%.1fx".format(scale),
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..2f,
            steps = 3
        )
    }
}

@Composable
fun ToolSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ToolsScreenPreview() {
    DevkitTheme {
        ToolsScreen()
    }
}
