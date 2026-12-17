package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.DefaultSeedData
import com.example.data.model.Institution
import com.example.data.model.UiState
import com.example.ui.components.InstitutionLogo
import com.example.ui.components.LocalizedUiStrings
import com.example.ui.theme.CardCream
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.DividerCream
import com.example.ui.theme.FavoriteRed
import com.example.ui.theme.GoldenAccent
import com.example.ui.theme.PrimaryCoffee
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftTan
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeStudyTopBar(
    onOpenDrawer: () -> Unit,
    onFavoritesClick: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkCoffee,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        navigationIcon = {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("drawer_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open navigation menu"
                )
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_free_study),
                    contentDescription = "Free Study",
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                            append("Free ")
                        }
                        withStyle(SpanStyle(color = GoldenAccent, fontWeight = FontWeight.Bold)) {
                            append("Study")
                        }
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 20.sp
                )
            }
        },
        actions = {
            IconButton(
                onClick = onFavoritesClick,
                modifier = Modifier.testTag("top_favorites_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Go to Favorites",
                    tint = Color.White
                )
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    institutionsState: UiState<List<Institution>>,
    favoriteIds: Set<String>,
    searchQuery: String,
    searchHistory: List<String>,
    appSettings: AppSettings,
    strings: LocalizedUiStrings,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onRemoveSearchHistory: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onStudyInstitution: (Institution) -> Unit,
    onToggleFavorite: (Institution, Boolean) -> Unit,
    onSeeAllInstitutions: () -> Unit,
    onBannerExplore: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var searchFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        when (institutionsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryCoffee)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = institutionsState.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            is UiState.Success -> {
                val allInstitutions = institutionsState.data
                val queryTrimmed = searchQuery.trim()
                val filteredInstitutions = remember(allInstitutions, queryTrimmed) {
                    if (queryTrimmed.isEmpty()) {
                        allInstitutions
                    } else {
                        allInstitutions.filter {
                            it.name.contains(queryTrimmed, ignoreCase = true) ||
                                it.description.contains(queryTrimmed, ignoreCase = true) ||
                                it.categoryName.contains(queryTrimmed, ignoreCase = true)
                        }
                    }
                }

                val popularList = remember(allInstitutions) {
                    allInstitutions.filter { it.featured }.ifEmpty { allInstitutions }
                }
                val trendingList = remember(allInstitutions) {
                    allInstitutions.filter { it.trending }.ifEmpty { allInstitutions.take(4) }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Search Bar Section
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(top = 14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = CardCream,
                                border = BorderStroke(1.dp, DividerCream),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = SecondaryText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = strings.searchPlaceholder,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SecondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = onSearchQueryChange,
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = PrimaryText),
                                            cursorBrush = SolidColor(PrimaryCoffee),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                            keyboardActions = KeyboardActions(
                                                onSearch = {
                                                    onSearchSubmit(searchQuery)
                                                    focusManager.clearFocus()
                                                }
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .onFocusChanged { searchFocused = it.isFocused }
                                                .testTag("home_search_input")
                                        )
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                onSearchQueryChange("")
                                                focusManager.clearFocus()
                                            },
                                            modifier = Modifier.testTag("home_search_clear")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear search",
                                                tint = SecondaryText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Search History chips when focused & query blank
                            if (searchFocused && queryTrimmed.isEmpty() && searchHistory.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent Searches",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SecondaryText
                                    )
                                    TextButton(onClick = onClearSearchHistory) {
                                        Text("Clear", color = PrimaryCoffee, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    searchHistory.forEach { term ->
                                        InputChip(
                                            selected = false,
                                            onClick = {
                                                onSearchQueryChange(term)
                                                onSearchSubmit(term)
                                            },
                                            label = { Text(term, style = MaterialTheme.typography.bodySmall) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.History,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove",
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable { onRemoveSearchHistory(term) }
                                                )
                                            },
                                            colors = InputChipDefaults.inputChipColors(
                                                containerColor = CardCream,
                                                labelColor = PrimaryText
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // If user is actively searching, show live filtered results / empty state
                    if (queryTrimmed.isNotEmpty()) {
                        if (filteredInstitutions.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_3d_owl),
                                        contentDescription = null,
                                        modifier = Modifier.size(100.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = strings.noSearchResults,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(filteredInstitutions, key = { "search_${it.id}" }) { inst ->
                                InstitutionRowCard(
                                    institution = inst,
                                    isFavorite = favoriteIds.contains(inst.id),
                                    buttonLabel = strings.study,
                                    onStudyClick = {
                                        onSearchSubmit(queryTrimmed)
                                        onStudyInstitution(inst)
                                    },
                                    onFavoriteClick = {
                                        onToggleFavorite(inst, favoriteIds.contains(inst.id))
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    } else {
                        // 2. Featured Multi-Slide Banner
                        item {
                            FeaturedBannerCarousel(
                                appSettings = appSettings,
                                onExploreClick = onBannerExplore
                            )
                        }

                        // 3. Popular Institutions Section
                        item {
                            SectionHeader(
                                title = strings.popularInstitutions,
                                seeAllText = strings.seeAll,
                                onSeeAllClick = onSeeAllInstitutions
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(popularList, key = { "pop_${it.id}" }) { inst ->
                                    PopularInstitutionCard(
                                        institution = inst,
                                        isFavorite = favoriteIds.contains(inst.id),
                                        studyLabel = strings.study,
                                        onStudyClick = { onStudyInstitution(inst) },
                                        onFavoriteClick = {
                                            onToggleFavorite(inst, favoriteIds.contains(inst.id))
                                        }
                                    )
                                }
                            }
                        }

                        // 4. Trending Resources Section
                        item {
                            SectionHeader(
                                title = strings.trendingResources,
                                seeAllText = strings.seeAll,
                                showFireIcon = true,
                                onSeeAllClick = onSeeAllInstitutions
                            )
                        }

                        items(trendingList, key = { "trend_${it.id}" }) { inst ->
                            InstitutionRowCard(
                                institution = inst,
                                isFavorite = favoriteIds.contains(inst.id),
                                buttonLabel = strings.study,
                                onStudyClick = { onStudyInstitution(inst) },
                                onFavoriteClick = {
                                    onToggleFavorite(inst, favoriteIds.contains(inst.id))
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 5. All Institutions Section
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            SectionHeader(
                                title = strings.allInstitutions,
                                seeAllText = strings.seeAll,
                                onSeeAllClick = onSeeAllInstitutions
                            )
                        }

                        items(allInstitutions, key = { "all_${it.id}" }) { inst ->
                            InstitutionRowCard(
                                institution = inst,
                                isFavorite = favoriteIds.contains(inst.id),
                                buttonLabel = strings.study,
                                onStudyClick = { onStudyInstitution(inst) },
                                onFavoriteClick = {
                                    onToggleFavorite(inst, favoriteIds.contains(inst.id))
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBannerCarousel(
    appSettings: AppSettings,
    onExploreClick: (String) -> Unit
) {
    val slides = remember(appSettings.bannerTitle, appSettings.bannerSubtitle) {
        val base = DefaultSeedData.bannerSlides.toMutableList()
        base[0] = base[0].copy(
            title = appSettings.bannerTitle.ifBlank { "Study Smart" },
            subtitle = appSettings.bannerSubtitle.ifBlank { "Achieve More" }
        )
        base
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            val gradient = when (page % 3) {
                0 -> Brush.horizontalGradient(listOf(DarkCoffee, PrimaryCoffee, WarmAmber))
                1 -> Brush.horizontalGradient(listOf(Color(0xFF3E1F14), Color(0xFF7B3F1D), Color(0xFFD97706)))
                else -> Brush.horizontalGradient(listOf(Color(0xFF28170F), PrimaryCoffee, Color(0xFFB45309)))
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.62f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 21.sp,
                            color = WarmCream,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = slide.subtitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 19.sp,
                            color = GoldenAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            onClick = { onExploreClick(slide.targetCategoryId) },
                            shape = RoundedCornerShape(20.dp),
                            color = WarmCream,
                            modifier = Modifier.testTag("banner_explore_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = slide.ctaText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PrimaryCoffee,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = PrimaryCoffee,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Image(
                        painter = painterResource(
                            when (page % 3) {
                                0 -> R.drawable.ic_3d_owl
                                1 -> R.drawable.ic_3d_books_stack
                                else -> R.drawable.ic_3d_trophy
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(110.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) PrimaryCoffee else DividerCream)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    seeAllText: String,
    showFireIcon: Boolean = false,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showFireIcon) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = WarmAmber,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onSeeAllClick)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = seeAllText,
                style = MaterialTheme.typography.labelLarge,
                color = SecondaryText
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SecondaryText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PopularInstitutionCard(
    institution: Institution,
    isFavorite: Boolean,
    studyLabel: String,
    onStudyClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onStudyClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(68.dp)) {
            InstitutionLogo(
                name = institution.name,
                logoUrl = institution.logoUrl,
                logoKey = institution.logoKey,
                size = 64.dp,
                circular = true,
                modifier = Modifier.align(Alignment.Center)
            )
            // Favorite badge button with safe 48dp min touch target via IconButton
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardCream,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite ${institution.name}",
                            tint = if (isFavorite) FavoriteRed else SecondaryText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = institution.name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            onClick = onStudyClick,
            shape = RoundedCornerShape(14.dp),
            color = PrimaryCoffee,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = studyLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun InstitutionRowCard(
    institution: Institution,
    isFavorite: Boolean,
    buttonLabel: String,
    onStudyClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onStudyClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InstitutionLogo(
                name = institution.name,
                logoUrl = institution.logoUrl,
                logoKey = institution.logoKey,
                size = 54.dp,
                circular = false
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = institution.customTitle.ifBlank { institution.name },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = institution.description.ifBlank { institution.categoryName },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.testTag("fav_toggle_${institution.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Toggle favorite ${institution.name}",
                    tint = if (isFavorite) FavoriteRed else SecondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Button(
                onClick = onStudyClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryCoffee,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("study_button_${institution.id}")
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
