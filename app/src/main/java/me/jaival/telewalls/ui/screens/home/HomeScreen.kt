package me.jaival.telewalls.ui.screens.home

import androidx.compose.ui.input.nestedscroll.nestedScroll

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import me.jaival.telewalls.data.repository.Wallpaper
import me.jaival.telewalls.ui.components.AnimatedWallpaperCard
import me.jaival.telewalls.ui.components.BatchSelectionHeader
import me.jaival.telewalls.ui.components.CategoryChips
import me.jaival.telewalls.ui.components.ExpandableUploadFab
import me.jaival.telewalls.ui.components.ShimmerCard
import me.jaival.telewalls.ui.dialogs.BatchEditDialog
import me.jaival.telewalls.ui.dialogs.MassUploadDialog
import me.jaival.telewalls.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onWallpaperClick: (String) -> Unit,
    onSingleUploadClick: () -> Unit = {},
    onMultiUploadClick: () -> Unit = {},
    scrollToTopTrigger: Int = 0,
    onSearchQueryChange: (String) -> Unit = {},
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val selectedCategories by viewModel.selectedCategories.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val wallpapers by viewModel.wallpapers.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val primaryColor = MaterialTheme.colorScheme.primary

    var showMassUploadDialog by remember { mutableStateOf(false) }
    var showAddChannelDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var randomPickedWallpaper by remember { mutableStateOf<Wallpaper?>(null) }
    val hasDismissedWelcome by viewModel.hasDismissedWelcome.collectAsState()
    var selectedWallpaperIds by remember { mutableStateOf(setOf<String>()) }
    var showBatchEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    val isSelectionMode = selectedWallpaperIds.isNotEmpty()

    BackHandler(enabled = isSelectionMode || searchQuery.isNotEmpty() || onBackClick != null) {
        if (isSelectionMode) {
            selectedWallpaperIds = emptySet()
            return@BackHandler
        }
        if (searchQuery.isNotEmpty()) {
            onSearchQueryChange("")
            viewModel.updateSearchQuery("")
        }
        if (onBackClick != null) {
            onBackClick()
        }
    }

    val gridState = rememberLazyGridState()
    var isFabVisible by remember { mutableStateOf(true) }
    var previousIndex by remember { mutableIntStateOf(0) }
    var previousScrollOffset by remember { mutableIntStateOf(0) }
    var isInitialTabOpen by remember { mutableStateOf(true) }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            gridState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(gridState) {
        snapshotFlow { Pair(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset) }
            .collect { (currentIndex, currentOffset) ->
                if (currentIndex != 0 || currentOffset != 0) {
                    isInitialTabOpen = false
                }
                if (currentIndex == 0 && currentOffset == 0) {
                    isFabVisible = true
                } else {
                    val indexDelta = currentIndex - previousIndex
                    val offsetDelta = currentOffset - previousScrollOffset

                    if (indexDelta > 0 || (indexDelta == 0 && offsetDelta > 10)) {
                        // Scrolling down: FAB slides down & disappears
                        isFabVisible = false
                    } else if (indexDelta < 0 || (indexDelta == 0 && offsetDelta < -10)) {
                        // Scrolling up: FAB slides back up & appears
                        isFabVisible = true
                    }
                }
                previousIndex = currentIndex
                previousScrollOffset = currentOffset
            }
    }

    var isFabClicked by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isFabClicked = false
    }

    val fabIconRotation by animateFloatAsState(
        targetValue = if (isFabClicked) 135f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fab_rotation"
    )

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    var isHeaderVisible by remember { mutableStateOf(true) }
    val headerNestedScroll = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                if (available.y < -8f) isHeaderVisible = false
                else if (available.y > 8f) isHeaderVisible = true
                return androidx.compose.ui.geometry.Offset.Zero
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(headerNestedScroll)
            ) {
                if (isSelectionMode) {
                    BatchSelectionHeader(
                        selectedCount = selectedWallpaperIds.size,
                        totalCount = wallpapers.size,
                        onClearSelection = { selectedWallpaperIds = emptySet() },
                        onSelectAllToggle = {
                            if (selectedWallpaperIds.size == wallpapers.size) {
                                selectedWallpaperIds = emptySet()
                            } else {
                                selectedWallpaperIds = wallpapers.map { it.id }.toSet()
                            }
                        },
                        onEditClick = { showBatchEditDialog = true },
                        onDeleteClick = { showDeleteConfirmationDialog = true },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                } else {
                    // Header bar (auto-hides on scroll)
                    androidx.compose.animation.AnimatedVisibility(visible = isHeaderVisible) {
                        Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CSWalls",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 28.sp
                                )
                            )
                            Text(
                                text = "Created By EHSAAN ULLAH",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = primaryColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        // Top-right Dice, Search & Sync Icons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (wallpapers.isNotEmpty()) {
                                    randomPickedWallpaper = wallpapers.random()
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.Casino,
                                    contentDescription = "Random Pick",
                                    tint = primaryColor
                                )
                            }
                            IconButton(onClick = { showSearchDialog = true }) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search titles",
                                    tint = primaryColor
                                )
                            }
                            IconButton(onClick = { viewModel.reindexChannel() }) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = primaryColor,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Sync,
                                        contentDescription = "Sync from channel",
                                        tint = primaryColor
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Category Chips Bar
                    val availableCategories = remember(categories) {
                        categories.filter { !it.equals("Uncategorized", ignoreCase = true) && !it.equals("uncategorised", ignoreCase = true) }
                    }
                    CategoryChips(
                        selectedCategories = selectedCategories,
                        onCategorySelected = { viewModel.selectCategory(it) },
                        categories = availableCategories,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!hasDismissedWelcome) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = { viewModel.dismissWelcomeNote() },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.padding(16.dp).padding(end = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Welcome to CSWalls. Add cswalls channel to get free 600+ 4K wallpapers or add your own",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.connectExternalChannel("cswalls") { ok, msg ->
                                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                                if (ok) viewModel.dismissWelcomeNote()
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("cswalls", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.dismissWelcomeNote()
                                            showAddChannelDialog = true
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text("Add Your Own")
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Wallpaper Staggered Grid
                if (isRefreshing && wallpapers.isEmpty()) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(6) {
                            ShimmerCard()
                        }
                    }
                } else if (wallpapers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (searchQuery.isNotBlank()) "No Matching Wallpapers" else "No Wallpapers Found",
                                style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onBackground)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isNotBlank())
                                    "Try broadening your search or use fewer keywords"
                                else
                                    "Upload some wallpapers",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(wallpapers, key = { _, item -> item.id }) { index, wallpaper ->
                            val isSelected = wallpaper.id in selectedWallpaperIds
                            AnimatedWallpaperCard(
                                wallpaper = wallpaper,
                                index = index,
                                onClick = {
                                    if (isSelectionMode) {
                                        selectedWallpaperIds = if (isSelected) selectedWallpaperIds - wallpaper.id else selectedWallpaperIds + wallpaper.id
                                    } else {
                                        onWallpaperClick(wallpaper.id)
                                    }
                                },
                                onFavoriteToggle = { viewModel.toggleFavorite(wallpaper.id) },
                                onLoadThumbnail = { viewModel.loadThumbnailOnDemand(it) },
                                animateBounce = isInitialTabOpen,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                onLongClick = {
                                    selectedWallpaperIds = if (isSelected) selectedWallpaperIds - wallpaper.id else selectedWallpaperIds + wallpaper.id
                                }
                            )
                        }
                    }
                }
            }

            // Expandable Floating Action Button with bounce animations and speed dial options
            if (!isSelectionMode) {
                ExpandableUploadFab(
                    isVisible = isFabVisible,
                    onSingleUploadClick = onSingleUploadClick,
                    onMultiUploadClick = {
                        onMultiUploadClick()
                        showMassUploadDialog = true
                    },
                    onAddChannelClick = { showAddChannelDialog = true },
                    modifier = Modifier.padding(bottom = 86.dp)
                )
            }

            if (showMassUploadDialog) {
                MassUploadDialog(
                    categories = categories,
                    onDismissRequest = { showMassUploadDialog = false }
                )
            }

            if (showSearchDialog) {
                AlertDialog(
                    onDismissRequest = { showSearchDialog = false },
                    title = { Text("Search Wallpapers", fontWeight = FontWeight.Bold) },
                    text = {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                onSearchQueryChange(it)
                                viewModel.updateSearchQuery(it)
                            },
                            placeholder = { Text("Search titles") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    },
                    confirmButton = {
                        Button(onClick = { showSearchDialog = false }) {
                            Text("Done")
                        }
                    },
                    dismissButton = {
                        if (searchQuery.isNotEmpty()) {
                            TextButton(onClick = {
                                onSearchQueryChange("")
                                viewModel.updateSearchQuery("")
                            }) {
                                Text("Clear")
                            }
                        }
                    }
                )
            }

            val picked = randomPickedWallpaper
            if (picked != null) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { randomPickedWallpaper = null },
                    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(androidx.compose.ui.graphics.Color.Black)
                    ) {
                        var resolvedImagePath by remember(picked.id) {
                            mutableStateOf(
                                picked.localPath?.takeIf { it.isNotBlank() }
                                    ?: picked.thumbnailPath?.takeIf { it.isNotBlank() }
                            )
                        }
                        var isLoadingRandom by remember(picked.id) { mutableStateOf(resolvedImagePath == null) }

                        LaunchedEffect(picked.id) {
                            if (resolvedImagePath == null) {
                                isLoadingRandom = true
                                resolvedImagePath = viewModel.loadRandomPickImage(picked)
                                isLoadingRandom = false
                            }
                        }

                        if (resolvedImagePath != null) {
                            coil.compose.AsyncImage(
                                model = coil.request.ImageRequest.Builder(context)
                                    .data(resolvedImagePath)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = picked.title,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (isLoadingRandom) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = primaryColor
                            )
                        }
                        var isRandomFav by remember(picked.id) { mutableStateOf(picked.isFavorite) }
                        IconButton(
                            onClick = {
                                isRandomFav = !isRandomFav
                                viewModel.toggleFavorite(picked.id)
                            },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .clip(CircleShape)
                                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = if (isRandomFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isRandomFav) MaterialTheme.colorScheme.tertiary else androidx.compose.ui.graphics.Color.White
                            )
                        }
                        IconButton(
                            onClick = { randomPickedWallpaper = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .clip(CircleShape)
                                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = androidx.compose.ui.graphics.Color.White)
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (wallpapers.isNotEmpty()) {
                                        randomPickedWallpaper = wallpapers.random()
                                    }
                                },
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(
                                    topStart = 28.dp,
                                    bottomStart = 28.dp,
                                    topEnd = 6.dp,
                                    bottomEnd = 6.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            ) {
                                Text("Pick Again", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    val w = picked
                                    randomPickedWallpaper = null
                                    onWallpaperClick(w.id)
                                },
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(
                                    topStart = 6.dp,
                                    bottomStart = 6.dp,
                                    topEnd = 28.dp,
                                    bottomEnd = 28.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text("Open Preview", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (showAddChannelDialog) {
                var channelInput by remember { mutableStateOf("") }
                var isConnecting by remember { mutableStateOf(false) }
                AlertDialog(
                    onDismissRequest = { if (!isConnecting) showAddChannelDialog = false },
                    title = { Text("Add Telegram Channel", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Paste a t.me link or enter a public channel @username.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = channelInput,
                                onValueChange = { channelInput = it },
                                placeholder = { Text("t.me/channel or @username") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (channelInput.isNotBlank()) {
                                    isConnecting = true
                                    viewModel.connectExternalChannel(channelInput) { ok, msg ->
                                        isConnecting = false
                                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                        if (ok) showAddChannelDialog = false
                                    }
                                }
                            },
                            enabled = channelInput.isNotBlank() && !isConnecting
                        ) {
                            Text(if (isConnecting) "Connecting..." else "Add Channel")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showAddChannelDialog = false },
                            enabled = !isConnecting
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }

            if (showBatchEditDialog) {
                BatchEditDialog(
                    selectedCount = selectedWallpaperIds.size,
                    categories = categories,
                    onDismissRequest = { showBatchEditDialog = false },
                    onSave = { author, wallpaperType, selectedCategory, tags ->
                        showBatchEditDialog = false
                        val selectedWallpapers = wallpapers.filter { it.id in selectedWallpaperIds }
                        val tagsList = tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        viewModel.batchUpdateWallpapers(
                            wallpapers = selectedWallpapers,
                            author = author,
                            category = selectedCategory,
                            tags = if (tagsList.isNotEmpty()) tagsList else null,
                            wallpaperType = wallpaperType,
                            onComplete = { count ->
                                val msg = if (count == 1) "Updated 1 wallpaper" else "Updated $count wallpapers"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                selectedWallpaperIds = emptySet()
                            }
                        )
                    }
                )
            }

            if (showDeleteConfirmationDialog) {
                val count = selectedWallpaperIds.size
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmationDialog = false },
                    title = {
                        Text(
                            text = if (count == 1) "Delete Wallpaper?" else "Delete $count Wallpapers?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    text = {
                        Text(
                            text = if (count == 1)
                                "Are you sure you want to delete the selected wallpaper? This action cannot be undone."
                            else
                                "Are you sure you want to delete the selected $count wallpapers? This action cannot be undone.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDeleteConfirmationDialog = false
                                val selectedWallpapers = wallpapers.filter { it.id in selectedWallpaperIds }
                                viewModel.deleteWallpapers(
                                    wallpapers = selectedWallpapers,
                                    onComplete = { count ->
                                        val msg = if (count == 1) "Deleted 1 wallpaper" else "Deleted $count wallpapers"
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        selectedWallpaperIds = emptySet()
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Delete", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDeleteConfirmationDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }
    }
}
