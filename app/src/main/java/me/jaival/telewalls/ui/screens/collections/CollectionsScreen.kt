package me.jaival.telewalls.ui.screens.collections

import androidx.compose.animation.core.animateFloat

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.jaival.telewalls.core.util.ImageUtils
import me.jaival.telewalls.ui.theme.LocalReduceAnimations
import me.jaival.telewalls.viewmodel.CollectionsViewModel
import me.jaival.telewalls.viewmodel.WallpaperCollection

import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsScreen(
    viewModel: CollectionsViewModel,
    onCollectionClick: (String) -> Unit,
    scrollToTopTrigger: Int = 0
) {
    val context = LocalContext.current
    val collections by viewModel.collections.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val channelPreviewState by viewModel.channelPreviewState.collectAsState()
    var showManageSheet by remember { mutableStateOf(false) }
    var showConnectSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showExternalChannelsSheet by remember { mutableStateOf(false) }
    val connectedChannelIds by viewModel.connectedChannelIds.collectAsState()

    val gridState = rememberLazyGridState()
    var isInitialTabOpen by remember { mutableStateOf(true) }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            gridState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) {
            isInitialTabOpen = false
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Collections",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp
                        )
                    )
                    Text(
                        text = "Explore wallpapers by category",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showExternalChannelsSheet = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "External Channels",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Collection Options",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Connect Channel") },
                            leadingIcon = { Icon(Icons.Filled.AddLink, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                showConnectSheet = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Manage Categories") },
                            leadingIcon = { Icon(Icons.Filled.Tune, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                showManageSheet = true
                            }
                        )
                    }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (collections.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No Collections Found",
                            style = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.onBackground)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You can create categories from manage option above",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    itemsIndexed(collections, key = { _, item -> item.categoryName }) { index, collection ->
                        CollectionCard(
                            collection = collection,
                            index = index,
                            onClick = { onCollectionClick(collection.categoryName) },
                            onLoadThumbnail = { collection.coverWallpaper?.let { viewModel.loadThumbnailOnDemand(it) } },
                            animateBounce = isInitialTabOpen
                        )
                    }
                }
            }
        }

        if (showManageSheet) {
            ManageCategoriesBottomSheet(
                categories = categories,
                onMoveUp = { viewModel.moveCategoryUp(it) },
                onMoveDown = { viewModel.moveCategoryDown(it) },
                onDeleteCategory = { viewModel.deleteCategory(it) },
                onRenameCategory = { oldName, newName -> viewModel.renameCategory(oldName, newName) },
                onAddCategory = { viewModel.addCategory(it) },
                onDismiss = { showManageSheet = false }
            )
        }

        if (showConnectSheet) {
            ConnectChannelBottomSheet(
                previewState = channelPreviewState,
                onSearchChannel = { viewModel.searchAndPreviewChannel(it) },
                onConnectChannel = {
                    viewModel.connectChannel(it)
                    showConnectSheet = false
                    viewModel.clearChannelPreview()
                },
                onDismiss = {
                    showConnectSheet = false
                    viewModel.clearChannelPreview()
                }
            )
        }

        if (showExternalChannelsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showExternalChannelsSheet = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                var customNames by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
                var renamingId by remember { mutableStateOf<Long?>(null) }
                var renameText by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "External Channels",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        TextButton(onClick = {
                            showExternalChannelsSheet = false
                            showConnectSheet = true
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add More")
                        }
                    }

                    if (connectedChannelIds.isEmpty()) {
                        Text(
                            text = "No external channels connected yet. Tap Add More to connect one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        connectedChannelIds.forEach { chatId ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = customNames[chatId] ?: "Channel $chatId",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { viewModel.syncExternalChannel(chatId) }) {
                                        Text("Sync Now")
                                    }
                                    IconButton(onClick = {
                                        renamingId = chatId
                                        renameText = customNames[chatId] ?: ""
                                    }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Rename")
                                    }
                                    IconButton(onClick = { viewModel.removeExternalChannel(chatId) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                if (renamingId != null) {
                    AlertDialog(
                        onDismissRequest = { renamingId = null },
                        title = { Text("Rename Channel") },
                        text = {
                            OutlinedTextField(
                                value = renameText,
                                onValueChange = { renameText = it },
                                singleLine = true,
                                label = { Text("Channel Name") }
                            )
                        },
                        confirmButton = {
                            Button(onClick = {
                                val id = renamingId
                                if (id != null && renameText.isNotBlank()) {
                                    customNames = customNames + (id to renameText.trim())
                                }
                                renamingId = null
                            }) {
                                Text("Save")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { renamingId = null }) { Text("Cancel") }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectChannelBottomSheet(
    previewState: me.jaival.telewalls.viewmodel.ChannelPreviewState,
    onSearchChannel: (String) -> Unit,
    onConnectChannel: (me.jaival.telewalls.core.telegram.StorageChannel) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var channelInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Connect Wallpaper Channel",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Paste a t.me link or enter a public channel @username to preview its wallpapers and add it to your collection.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = channelInput,
                    onValueChange = { channelInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("t.me/channel or @username") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                Button(
                    onClick = { if (channelInput.isNotBlank()) onSearchChannel(channelInput) },
                    enabled = channelInput.isNotBlank() && !previewState.isSearching,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(54.dp)
                ) {
                    if (previewState.isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Filled.Search, contentDescription = "Preview")
                    }
                }
            }

            if (previewState.error != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = previewState.error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            val resolved = previewState.resolvedChannel
            if (resolved != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = resolved.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (resolved.description.isNotBlank()) {
                                    Text(
                                        text = resolved.description,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = "${previewState.previewWallpapers.size} found",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (previewState.previewWallpapers.isNotEmpty()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp)
                            ) {
                                itemsIndexed(previewState.previewWallpapers.take(6)) { _, doc ->
                                    val thumbPath = previewState.previewThumbnails[doc.messageId] ?: doc.thumbnailPath ?: doc.localPath
                                    Box(
                                        modifier = Modifier
                                            .height(96.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!thumbPath.isNullOrBlank()) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current)
                                                    .data(thumbPath)
                                                    .crossfade(true)
                                                    .build(),
                                                contentDescription = doc.metadata.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onConnectChannel(resolved) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add to Collection")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoriesBottomSheet(
    categories: List<String>,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onAddCategory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var categoryToDelete by remember { mutableStateOf<String?>(null) }
    var categoryToRename by remember { mutableStateOf<String?>(null) }
    var renameCategoryText by remember { mutableStateOf("") }
    var newCategoryText by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val cleanNewCategory = newCategoryText.trim()
    val isNewBlank = cleanNewCategory.isBlank()
    val isNewAll = cleanNewCategory.equals("All", ignoreCase = true)
    val isNewDuplicate = categories.any { it.equals(cleanNewCategory, ignoreCase = true) }
    val isNewValid = !isNewBlank && !isNewAll && !isNewDuplicate

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Manage Categories",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Reorder categories or remove them. Category list syncs automatically with Telegram.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Add Category Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newCategoryText,
                    onValueChange = { newCategoryText = it },
                    placeholder = { Text("New category name...", fontSize = 14.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                    isError = !isNewValid && newCategoryText.isNotBlank()
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (isNewValid) {
                            onAddCategory(cleanNewCategory)
                            newCategoryText = ""
                        }
                    },
                    enabled = isNewValid,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
                }
            }

            if (isNewDuplicate) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Category name already exists. Try another name.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else if (isNewAll) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Category name cannot be \"All\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Categories List
            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No categories found.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 360.dp)
                ) {
                    itemsIndexed(categories) { index, category ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DragHandle,
                                        contentDescription = "Reorder handle",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onMoveUp(index) },
                                        enabled = index > 0
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowUp,
                                            contentDescription = "Move Up",
                                            tint = if (index > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMoveDown(index) },
                                        enabled = index < categories.size - 1
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = "Move Down",
                                            tint = if (index < categories.size - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            categoryToRename = category
                                            renameCategoryText = category
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Rename category",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { categoryToDelete = category }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete category",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog for Category Deletion
    if (categoryToDelete != null) {
        val catName = categoryToDelete!!
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = "Delete Category?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Are you sure you want to delete the category \"$catName\"?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Note: Category will not be deleted if Wallpapers exist in ${catName}.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory(catName)
                        categoryToDelete = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    // Dialog for Category Rename
    if (categoryToRename != null) {
        val oldName = categoryToRename!!
        val cleanRename = renameCategoryText.trim()
        val isBlank = cleanRename.isBlank()
        val isAll = cleanRename.equals("All", ignoreCase = true)
        val isDuplicate = categories.any {
            it.equals(cleanRename, ignoreCase = true) && !it.equals(oldName, ignoreCase = true)
        }
        val isValid = !isBlank && !isAll && !isDuplicate

        AlertDialog(
            onDismissRequest = { categoryToRename = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Rename Category",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter a new name for \"$oldName\":",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = renameCategoryText,
                        onValueChange = { renameCategoryText = it },
                        placeholder = { Text("Category name...", fontSize = 14.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        isError = !isValid && renameCategoryText.isNotBlank()
                    )
                    if (isDuplicate) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Category name already exists. Try another name.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (isAll) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Category name cannot be \"All\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isValid) {
                            onRenameCategory(oldName, cleanRename)
                            categoryToRename = null
                        }
                    },
                    enabled = isValid
                ) {
                    Text(
                        text = "Rename",
                        color = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToRename = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}


@Composable
fun CollectionCard(
    collection: WallpaperCollection,
    index: Int,
    onClick: () -> Unit,
    onLoadThumbnail: () -> Unit = {},
    modifier: Modifier = Modifier,
    animateBounce: Boolean = true
) {
    val reduceAnimations = LocalReduceAnimations.current

    var visible by remember { mutableStateOf(reduceAnimations) }
    LaunchedEffect(reduceAnimations) {
        if (!reduceAnimations) {
            visible = true
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = if (reduceAnimations || !animateBounce || visible) 1f else 0.88f,
        animationSpec = if (reduceAnimations || !animateBounce) snap() else spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "collection_card_scale"
    )

    val animatedAlpha by animateFloatAsState(
        targetValue = if (reduceAnimations || visible) 1f else 0f,
        animationSpec = if (reduceAnimations) snap() else tween(
            durationMillis = if (animateBounce) 300 else 250,
            delayMillis = if (animateBounce) (index % 6) * 40 else 0
        ),
        label = "collection_card_alpha"
    )

    var isPressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceAnimations) 0.94f else 1f,
        animationSpec = if (reduceAnimations) snap() else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "collection_press_scale"
    )

    val coroutineScope = rememberCoroutineScope()
    val cover = collection.coverWallpaper
    val imageModel = remember(cover?.localPath, cover?.thumbnailPath) {
        cover?.let { ImageUtils.resolveImageModel(it.localPath, it.thumbnailPath) }
    }

    LaunchedEffect(cover?.id, imageModel) {
        if (cover != null && imageModel == null) {
            onLoadThumbnail()
        }
    }

    // Dynamic gradient color fallback based on golden angle calculation
    val hue = (index * 137.5f) % 360f
    val topGradientColor = Color.hsv(hue, 0.65f, 0.8f)
    val bottomGradientColor = Color.hsv((hue + 40f) % 360f, 0.85f, 0.5f)

    // Subtle rotating Material 3 Expressive cookie background shape
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "cookie_bg")
    val cookieRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = androidx.compose.animation.core.LinearEasing)
        ),
        label = "cookie_rotation"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = animatedScale * pressScale
                scaleY = animatedScale * pressScale
                alpha = animatedAlpha
            }
            .height(210.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!reduceAnimations) {
                    coroutineScope.launch {
                        isPressed = true
                        delay(80)
                        isPressed = false
                    }
                }
                onClick()
            }
    ) {
        if (imageModel != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageModel)
                    .crossfade(true)
                    .build(),
                contentDescription = collection.categoryName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Minimal Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(topGradientColor, bottomGradientColor)
                        )
                    )
            )
        }
        // Rotating scalloped cookie accent in the background
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.TopEnd)
                .graphicsLayer {
                    translationX = 36f
                    translationY = -36f
                    rotationZ = if (reduceAnimations) 0f else cookieRotation
                }
        ) {
            val path = androidx.compose.ui.graphics.Path()
            val cx = size.width / 2f
            val cy = size.height / 2f
            val baseR = size.minDimension * 0.40f
            val amp = size.minDimension * 0.08f
            val lobes = 8
            val steps = 72
            for (i in 0..steps) {
                val theta = (i.toDouble() / steps) * 2.0 * Math.PI
                val r = baseR + amp * kotlin.math.cos(lobes * theta).toFloat()
                val x = cx + r * kotlin.math.cos(theta).toFloat()
                val y = cy + r * kotlin.math.sin(theta).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = Color.White.copy(alpha = 0.14f))
        }
        if (imageModel == null) {
            // Soft overlay for text legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.55f)
                            )
                        )
                    )
            )
        }

        // Inner Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "COLLECTION",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                ),
                color = Color.White.copy(alpha = 0.75f)
            )

            Column {
                Text(
                    text = collection.categoryName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${collection.wallpaperCount} Wallpapers",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "View \u2192",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}
