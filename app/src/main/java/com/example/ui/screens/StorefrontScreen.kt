package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MenuCategory
import com.example.data.MenuItem
import com.example.data.UserProfile
import com.example.data.formatGhc
import com.example.data.resolveDishDrawable
import com.example.ui.components.BrandAssetImage
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.DishBadgePill
import com.example.ui.components.FloatingCartPill
import com.example.ui.components.PulsingLiveDot
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenBorder
import com.example.ui.theme.BrandGreenDarker
import com.example.ui.theme.BrandGreenDeep
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.CanvasCream
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.ChiliRedSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TurmericGold
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@Composable
fun StorefrontScreen(
    popularItems: List<MenuItem>,
    filteredItems: List<MenuItem>,
    selectedCategory: MenuCategory,
    searchQuery: String,
    cartCount: Int,
    cartSubtotalPesewas: Int,
    currentCustomer: UserProfile?,
    onSelectCategory: (MenuCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onDishClick: (MenuItem) -> Unit,
    onQuickAdd: (MenuItem) -> Unit,
    onOpenCart: () -> Unit,
    onOpenTrackOrder: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasCream),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Header
            StorefrontHeader(
                cartCount = cartCount,
                isSignedIn = currentCustomer != null,
                onTrackClick = onOpenTrackOrder,
                onAccountClick = onOpenAccount,
                onCartClick = onOpenCart,
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = if (cartCount > 0) 104.dp else 28.dp),
            ) {
                // Hero Section
                item(key = "hero") {
                    HeroBanner(
                        onOrderNowClick = {
                            coroutineScope.launch {
                                listState.animateScrollToItem(1)
                            }
                        },
                        onTrackClick = onOpenTrackOrder,
                    )
                }

                // Search & Sticky-Feel Filter Bar
                item(key = "search_filters") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CanvasCream)
                            .padding(top = 16.dp, bottom = 6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 720.dp)
                                .align(Alignment.CenterHorizontally)
                                .padding(horizontal = 16.dp),
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_menu_input"),
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.search_placeholder),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = BrandGreenDeep,
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onSearchChange("") },
                                            modifier = Modifier.testTag("clear_search_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_clear_search),
                                                tint = InkMuted,
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CardWhite,
                                    unfocusedContainerColor = CardWhite,
                                    focusedBorderColor = BrandGreen,
                                    unfocusedBorderColor = DividerLight,
                                ),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MenuCategory.entries.forEach { category ->
                                val isSelected = category == selectedCategory
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable(role = Role.Tab) { onSelectCategory(category) }
                                        .testTag("category_chip_${category.name.lowercase()}"),
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) BrandGreen else CardWhite,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) BrandGreen else DividerLight,
                                    ),
                                ) {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color.White else InkDark,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Popular Right Now carousel (show when All & no search query)
                if (selectedCategory == MenuCategory.ALL && searchQuery.isBlank() && popularItems.isNotEmpty()) {
                    item(key = "popular_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = ChiliRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.section_popular),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = InkDark,
                            )
                        }
                    }

                    item(key = "popular_carousel") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(popularItems, key = { "pop_${it.id}" }) { dish ->
                                PopularDishCard(
                                    dish = dish,
                                    onCardClick = { onDishClick(dish) },
                                    onQuickAdd = { onQuickAdd(dish) },
                                )
                            }
                        }
                    }
                }

                // Full Menu Header
                item(key = "menu_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (selectedCategory == MenuCategory.ALL) {
                                stringResource(R.string.section_full_menu)
                            } else {
                                selectedCategory.label.uppercase()
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = InkDark,
                        )
                        Text(
                            text = "${filteredItems.size} ${if (filteredItems.size == 1) "dish" else "dishes"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }

                if (filteredItems.isEmpty()) {
                    item(key = "empty_search") {
                        EmptyMenuState(
                            onClear = {
                                onSearchChange("")
                                onSelectCategory(MenuCategory.ALL)
                            },
                        )
                    }
                } else {
                    items(filteredItems, key = { it.id }) { dish ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            MenuListCard(
                                dish = dish,
                                onCardClick = { onDishClick(dish) },
                                onQuickAdd = { onQuickAdd(dish) },
                                modifier = Modifier.widthIn(max = 720.dp),
                            )
                        }
                    }
                }

                // Footer
                item(key = "footer") {
                    StorefrontFooter(
                        onCallClick = {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:0594564439"))
                            runCatching { context.startActivity(dialIntent) }
                        },
                        onWhatsAppClick = {
                            val waIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://wa.me/233594564439?text=Hello%20Bekwai%20Best%20Food!%20I%20would%20like%20to%20place%20an%20order."),
                            )
                            runCatching { context.startActivity(waIntent) }
                        },
                        onOpenAdmin = onOpenAdmin,
                    )
                }
            }
        }

        // Floating Bottom Cart Pill
        AnimatedVisibility(
            visible = cartCount > 0,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            FloatingCartPill(
                itemCount = cartCount,
                subtotalPesewas = cartSubtotalPesewas,
                onClick = onOpenCart,
            )
        }
    }
}

@Composable
private fun StorefrontHeader(
    cartCount: Int,
    isSignedIn: Boolean,
    onTrackClick: () -> Unit,
    onAccountClick: () -> Unit,
    onCartClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CardWhite.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                BrandLogoMark(size = 34.dp)
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.brand_location),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = BrandGreen,
                        maxLines = 1,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onTrackClick,
                    modifier = Modifier.testTag("header_track_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = stringResource(R.string.cd_track_order),
                        tint = InkDark,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = onAccountClick,
                    modifier = Modifier.testTag("header_account_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = stringResource(R.string.cd_account),
                        tint = if (isSignedIn) BrandGreen else InkDark,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClick = onCartClick)
                        .testTag("header_cart_button"),
                    shape = RoundedCornerShape(50),
                    color = BrandGreen,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = stringResource(R.string.cd_open_cart),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = cartCount.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(
    onOrderNowClick: () -> Unit,
    onTrackClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(BrandGreenDarker, BrandGreenDeep, BrandGreen),
                ),
            ),
    ) {
        // Subtle geometric diagonal pattern echoing Bekwai takeaway packaging
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = 52.dp.toPx()
            val strokeColor = Color.White.copy(alpha = 0.05f)
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(
                    color = strokeColor,
                    start = Offset(x, 0f),
                    end = Offset(x + size.height, size.height),
                    strokeWidth = 2.dp.toPx(),
                )
                x += step
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .padding(horizontal = 18.dp, vertical = 20.dp),
        ) {
            // Live Open Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    PulsingLiveDot()
                    Text(
                        text = stringResource(R.string.hero_badge_open),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.hero_headline),
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Color.White,
                    lineHeight = 40.sp,
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.90f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Food Showcase Image Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp)),
            ) {
                BrandAssetImage(
                    resId = R.drawable.img_hero_checkcheck,
                    contentDescription = stringResource(R.string.cd_hero_dish),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
                            ),
                        ),
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = TurmericGold,
                ) {
                    Text(
                        text = "Signature Check-Check · GH₵ 45",
                        color = InkDark,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CTA Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onOrderNowClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("hero_order_now_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TurmericGold,
                        contentColor = InkDark,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_order_now),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                OutlinedButton(
                    onClick = onTrackClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("hero_track_order_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_track_my_order),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trust Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroTrustChip(icon = Icons.Rounded.Star, text = "4.9 Local Favorite", tint = TurmericGold)
                HeroTrustChip(icon = Icons.Rounded.DeliveryDining, text = "20–35 min Delivery", tint = Color.White)
                HeroTrustChip(icon = Icons.Rounded.Payments, text = "MoMo Accepted", tint = Color(0xFF9DF2B6))
            }
        }
    }
}

@Composable
private fun HeroTrustChip(
    icon: ImageVector,
    text: String,
    tint: Color,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.22f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun PopularDishCard(
    dish: MenuItem,
    onCardClick: () -> Unit,
    onQuickAdd: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(232.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onCardClick)
            .testTag("popular_dish_card_${dish.id}"),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, DividerLight),
        shadowElevation = 2.dp,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .alpha(if (dish.isInStock) 1f else 0.55f),
            ) {
                BrandAssetImage(
                    resId = resolveDishDrawable(dish.imageKey),
                    contentDescription = dish.name,
                    modifier = Modifier.fillMaxSize(),
                )
                dish.badge?.let { badge ->
                    DishBadgePill(
                        badge = badge,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                    )
                }
                if (!dish.isInStock) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center),
                        shape = RoundedCornerShape(10.dp),
                        color = ChiliRed,
                    ) {
                        Text(
                            text = stringResource(R.string.badge_sold_out),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            ) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatGhc(dish.pricePesewas),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandGreenDeep,
                    )
                    if (dish.isInStock) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onQuickAdd)
                                .testTag("quick_add_popular_${dish.id}"),
                            shape = CircleShape,
                            color = BrandGreen,
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_item, dish.name),
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ChiliRedSoft,
                        ) {
                            Text(
                                text = stringResource(R.string.badge_sold_out),
                                color = ChiliRed,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuListCard(
    dish: MenuItem,
    onCardClick: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onCardClick)
            .testTag("menu_item_card_${dish.id}"),
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, DividerLight),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .alpha(if (dish.isInStock) 1f else 0.45f),
            ) {
                BrandAssetImage(
                    resId = resolveDishDrawable(dish.imageKey),
                    contentDescription = dish.name,
                    modifier = Modifier.fillMaxSize(),
                )
                dish.badge?.let { badge ->
                    DishBadgePill(
                        badge = badge,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (dish.isInStock) InkDark else InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = dish.shortDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatGhc(dish.pricePesewas),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (dish.isInStock) BrandGreenDeep else InkMuted,
                    )
                    if (dish.isInStock) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button, onClick = onQuickAdd)
                                .testTag("quick_add_${dish.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = BrandGreenSoft,
                            border = BorderStroke(1.dp, BrandGreenBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_item, dish.name),
                                    tint = BrandGreenDeep,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrandGreenDeep,
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ChiliRedSoft,
                        ) {
                            Text(
                                text = stringResource(R.string.badge_sold_out),
                                color = ChiliRed,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyMenuState(onClear: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = SurfaceMuted,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Fastfood,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.empty_search_title),
            style = MaterialTheme.typography.titleMedium,
            color = InkDark,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.empty_search_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
        )
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onClear) {
            Text(text = "Show full menu", color = BrandGreen)
        }
    }
}

@Composable
private fun StorefrontFooter(
    onCallClick: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onOpenAdmin: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        color = SurfaceMuted,
        border = BorderStroke(1.dp, DividerLight),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BrandLogoMark(size = 28.dp)
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkDark,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = BrandGreenDeep,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.brand_location),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Text(" · ", color = InkMuted)
                Text(
                    text = stringResource(R.string.brand_phone),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkDark,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCallClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DividerLight),
                    modifier = Modifier.testTag("footer_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = BrandGreenDeep,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call", color = InkDark)
                }
                Button(
                    onClick = onWhatsAppClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    modifier = Modifier.testTag("footer_whatsapp_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalShipping,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.footer_copy),
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onOpenAdmin,
                modifier = Modifier.testTag("footer_admin_portal_link"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_kitchen_portal),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                )
            }
        }
    }
}
