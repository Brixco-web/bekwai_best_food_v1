package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AddOnOption
import com.example.data.DEFAULT_ADD_ONS
import com.example.data.MenuItem
import com.example.data.PortionSize
import com.example.data.SpiceLevel
import com.example.data.formatGhc
import com.example.data.resolveDishDrawable
import com.example.ui.components.BrandAssetImage
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDeep
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.ChiliRedSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SurfaceMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailSheet(
    dish: MenuItem,
    onDismiss: () -> Unit,
    onAddToCart: (
        portionSize: PortionSize,
        spiceLevel: SpiceLevel?,
        selectedAddOns: List<AddOnOption>,
        specialInstructions: String,
        quantity: Int,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var portionSize by remember(dish.id) { mutableStateOf(PortionSize.REGULAR) }
    var spiceLevel by remember(dish.id) { mutableStateOf(SpiceLevel.MEDIUM) }
    var selectedAddOnIds by remember(dish.id) { mutableStateOf(emptySet<String>()) }
    var instructions by remember(dish.id) { mutableStateOf("") }
    var quantity by remember(dish.id) { mutableIntStateOf(1) }

    val selectedAddOns = remember(selectedAddOnIds) {
        DEFAULT_ADD_ONS.filter { it.id in selectedAddOnIds }
    }
    val unitPricePesewas = dish.pricePesewas +
        (if (dish.allowsPortions) portionSize.extraPesewas else 0) +
        (if (dish.allowsAddOns) selectedAddOns.sumOf { it.pricePesewas } else 0)
    val totalPesewas = unitPricePesewas * quantity

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                // Large dish hero photo with close button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                ) {
                    BrandAssetImage(
                        resId = resolveDishDrawable(dish.imageKey),
                        contentDescription = dish.name,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("item_sheet_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = Color.White,
                            )
                        }
                    }
                    if (!dish.isInStock) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = ChiliRed,
                        ) {
                            Text(
                                text = stringResource(R.string.badge_sold_out),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDark,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${formatGhc(dish.pricePesewas)}  ·  Prepared fresh to order",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandGreenDeep,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dish.shortDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )

                    if (dish.allowsPortions) {
                        Spacer(modifier = Modifier.height(18.dp))
                        SectionHeading("PORTION SIZE (Required)")
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PortionSize.entries.forEach { portion ->
                                val selected = portion == portionSize
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(role = Role.RadioButton) { portionSize = portion }
                                        .testTag("portion_${portion.name.lowercase()}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) BrandGreenSoft else SurfaceMuted.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) BrandGreen else DividerLight,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { portionSize = portion },
                                            colors = RadioButtonDefaults.colors(selectedColor = BrandGreen),
                                        )
                                        Text(
                                            text = portion.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkDark,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = if (portion.extraPesewas == 0) {
                                                "Base Price"
                                            } else {
                                                "+ ${formatGhc(portion.extraPesewas)}"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) BrandGreenDeep else InkMuted,
                                            modifier = Modifier.padding(end = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (dish.allowsSpice) {
                        Spacer(modifier = Modifier.height(18.dp))
                        SectionHeading("SPICE LEVEL")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SpiceLevel.entries.forEach { level ->
                                val selected = level == spiceLevel
                                val activeColor = if (level == SpiceLevel.EXTRA_HOT) ChiliRed else BrandGreen
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(role = Role.RadioButton) { spiceLevel = level }
                                        .testTag("spice_${level.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) {
                                        if (level == SpiceLevel.EXTRA_HOT) ChiliRedSoft else BrandGreenSoft
                                    } else {
                                        CardWhite
                                    },
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) activeColor else DividerLight,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        if (level == SpiceLevel.EXTRA_HOT) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = ChiliRed,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = level.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = if (selected) activeColor else InkDark,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (dish.allowsAddOns) {
                        Spacer(modifier = Modifier.height(18.dp))
                        SectionHeading("ADD-ONS (Optional)")
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            DEFAULT_ADD_ONS.forEach { addOn ->
                                val checked = addOn.id in selectedAddOnIds
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(role = Role.Checkbox) {
                                            selectedAddOnIds = if (checked) {
                                                selectedAddOnIds - addOn.id
                                            } else {
                                                selectedAddOnIds + addOn.id
                                            }
                                        }
                                        .testTag("addon_${addOn.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (checked) BrandGreenSoft else CardWhite,
                                    border = BorderStroke(
                                        1.dp,
                                        if (checked) BrandGreen else DividerLight,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { next ->
                                                selectedAddOnIds = if (next) {
                                                    selectedAddOnIds + addOn.id
                                                } else {
                                                    selectedAddOnIds - addOn.id
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = BrandGreen),
                                        )
                                        Text(
                                            text = addOn.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                            ),
                                            color = InkDark,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = formatGhc(addOn.pricePesewas),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrandGreenDeep,
                                            modifier = Modifier.padding(end = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    SectionHeading("SPECIAL INSTRUCTIONS")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("special_instructions_input"),
                        placeholder = { Text("e.g. Less oil, extra fork, keep shito separate…") },
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandGreen,
                            unfocusedBorderColor = DividerLight,
                        ),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            HorizontalDivider(color = DividerLight)

            // Bottom Action Bar: Qty Stepper + Add to Cart CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceMuted,
                    border = BorderStroke(1.dp, DividerLight),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            enabled = quantity > 1,
                            modifier = Modifier.testTag("item_qty_minus"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_qty),
                                tint = if (quantity > 1) InkDark else InkMuted,
                            )
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        IconButton(
                            onClick = { quantity++ },
                            modifier = Modifier.testTag("item_qty_plus"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_increase_qty),
                                tint = InkDark,
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onAddToCart(
                            portionSize,
                            if (dish.allowsSpice) spiceLevel else null,
                            if (dish.allowsAddOns) selectedAddOns else emptyList(),
                            instructions,
                            quantity,
                        )
                    },
                    enabled = dish.isInStock,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("item_add_to_cart_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandGreen,
                        contentColor = Color.White,
                        disabledContainerColor = ChiliRedSoft,
                        disabledContentColor = ChiliRed,
                    ),
                ) {
                    Text(
                        text = if (dish.isInStock) {
                            "${stringResource(R.string.action_add_to_cart)} · ${formatGhc(totalPesewas)}"
                        } else {
                            stringResource(R.string.badge_sold_out)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        color = InkDark,
    )
}
