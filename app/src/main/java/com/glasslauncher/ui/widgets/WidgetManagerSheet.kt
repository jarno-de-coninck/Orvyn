package com.glasslauncher.ui.widgets

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.WidgetStackItemEntity
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.system.AvailableWidgetInfo
import kotlinx.collections.immutable.ImmutableList

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WidgetManagerSheet(
    stackedWidgets: ImmutableList<WidgetStackItemEntity>,
    availableWidgets: List<AvailableWidgetInfo>,
    onMoveWidget: (Long, Int) -> Unit,
    onRemoveWidget: (WidgetStackItemEntity) -> Unit,
    onAddBuiltIn: (WidgetType, String) -> Unit,
    onPickAndroidWidget: (AvailableWidgetInfo) -> Unit,
    tintColor: Color,
    onDismiss: () -> Unit
) {
    var pickingAndroidWidget by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Same frosted look as the other sheets: translucent tint over the blurred wallpaper
        containerColor = lerp(Color(0xFF10141C), tintColor, 0.35f).copy(alpha = 0.72f),
        contentColor = Color.White,
        scrimColor = Color.Black.copy(alpha = 0.30f),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (pickingAndroidWidget) stringResource(R.string.wm_add_android) else stringResource(R.string.widgets_stack),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { pickingAndroidWidget = !pickingAndroidWidget }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (pickingAndroidWidget) stringResource(R.string.action_back) else stringResource(R.string.wm_add_android_btn),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            if (pickingAndroidWidget) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableWidgets, key = { it.provider.flattenToString() }) { widget ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable {
                                    pickingAndroidWidget = false
                                    onPickAndroidWidget(widget)
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = widget.label,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = widget.appLabel,
                                    color = Color.White.copy(alpha = 0.55f),
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.action_add),
                                tint = Color(0xFF7DD3FC),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                // Current stack items
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stackedWidgets.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.07f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.label,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (item.type == WidgetType.APP_WIDGET) stringResource(R.string.wm_android_widget) else stringResource(R.string.wm_builtin),
                                    color = Color.White.copy(alpha = 0.50f),
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = stringResource(R.string.wm_move_up),
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onMoveWidget(item.id, -1) }
                                    .padding(5.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = stringResource(R.string.wm_move_down),
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onMoveWidget(item.id, 1) }
                                    .padding(5.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.wm_remove),
                                tint = Color(0xFFFCA5A5),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onRemoveWidget(item) }
                                    .padding(5.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                Text(
                    text = stringResource(R.string.wm_builtin_cards),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.55f)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        WidgetType.BUILT_IN_MEDIA to stringResource(R.string.wm_card_media),
                        WidgetType.BUILT_IN_AGENDA to stringResource(R.string.wm_card_up_next),
                        WidgetType.BUILT_IN_WEATHER to stringResource(R.string.weather_title),
                        WidgetType.BUILT_IN_BATTERY to stringResource(R.string.wm_card_battery),
                        WidgetType.BUILT_IN_NOTE to stringResource(R.string.wm_card_note),
                        WidgetType.BUILT_IN_FOCUS to stringResource(R.string.wm_card_focus)
                    ).forEach { (type, title) ->
                        val added = stackedWidgets.any { it.type == type }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (added) Color.White.copy(alpha = 0.06f)
                                    else Color.White.copy(alpha = 0.14f)
                                )
                                .clickable(enabled = !added) { onAddBuiltIn(type, title) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (added) "✓ $title" else "+ $title",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = if (added) 0.45f else 0.95f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
