package me.jaival.telewalls.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.jaival.telewalls.core.telegram.StorageChannel
import me.jaival.telewalls.core.telegram.TelegramClient
import me.jaival.telewalls.core.telegram.WallpaperDocument
import me.jaival.telewalls.data.repository.AuthRepository
import me.jaival.telewalls.data.repository.Wallpaper
import me.jaival.telewalls.data.repository.WallpaperRepository
import javax.inject.Inject

data class WallpaperCollection(
    val categoryName: String,
    val wallpaperCount: Int,
    val coverWallpaper: Wallpaper?
)

data class ChannelPreviewState(
    val isSearching: Boolean = false,
    val resolvedChannel: StorageChannel? = null,
    val previewWallpapers: List<WallpaperDocument> = emptyList(),
    val previewThumbnails: Map<Long, String> = emptyMap(),
    val error: String? = null
)

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val wallpaperRepository: WallpaperRepository,
    private val telegramClient: TelegramClient,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private val _channelPreviewState = MutableStateFlow(ChannelPreviewState())
    val channelPreviewState: StateFlow<ChannelPreviewState> = _channelPreviewState.asStateFlow()

    val categories: StateFlow<List<String>> = wallpaperRepository.categories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val collections: StateFlow<List<WallpaperCollection>> = combine(
        wallpaperRepository.categories,
        wallpaperRepository.allWallpapers
    ) { categories, wallpapers ->
        categories.map { categoryName ->
            val matching = wallpapers.filter { it.category.equals(categoryName, ignoreCase = true) }
            WallpaperCollection(
                categoryName = categoryName,
                wallpaperCount = matching.size,
                coverWallpaper = matching.firstOrNull()
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun moveCategoryUp(index: Int) {
        val currentList = categories.value.toMutableList()
        if (index > 0 && index < currentList.size) {
            val temp = currentList[index]
            currentList[index] = currentList[index - 1]
            currentList[index - 1] = temp
            reorderCategories(currentList)
        }
    }

    fun moveCategoryDown(index: Int) {
        val currentList = categories.value.toMutableList()
        if (index >= 0 && index < currentList.size - 1) {
            val temp = currentList[index]
            currentList[index] = currentList[index + 1]
            currentList[index + 1] = temp
            reorderCategories(currentList)
        }
    }

    fun reorderCategories(newList: List<String>) {
        viewModelScope.launch {
            val success = wallpaperRepository.reorderCategories(newList)
            if (!success) {
                _toastEvent.emit("Failed to reorder categories on Telegram")
            }
        }
    }

    fun deleteCategory(categoryName: String) {
        viewModelScope.launch {
            val success = wallpaperRepository.deleteCategory(categoryName)
            if (!success) {
                _toastEvent.emit("Failed to delete category \"$categoryName\" on Telegram")
            }
        }
    }

    fun searchAndPreviewChannel(linkOrUsername: String) {
        viewModelScope.launch {
            _channelPreviewState.value = ChannelPreviewState(isSearching = true)
            try {
                val channel = telegramClient.resolveChannel(linkOrUsername)
                val docs = telegramClient.fetchWallpapers(channel.chatId, limit = 9)
                _channelPreviewState.value = ChannelPreviewState(
                    isSearching = false,
                    resolvedChannel = channel,
                    previewWallpapers = docs
                )
                val thumbs = mutableMapOf<Long, String>()
                for (doc in docs.take(6)) {
                    val thumb = telegramClient.fetchThumbnail(channel.chatId, doc.messageId)
                    if (!thumb.isNullOrBlank()) {
                        thumbs[doc.messageId] = thumb
                        _channelPreviewState.value = _channelPreviewState.value.copy(
                            previewThumbnails = thumbs.toMap()
                        )
                    }
                }
            } catch (e: Exception) {
                _channelPreviewState.value = ChannelPreviewState(
                    isSearching = false,
                    error = e.message ?: "Could not resolve channel"
                )
            }
        }
    }

    fun connectChannel(channel: StorageChannel) {
        viewModelScope.launch {
            authRepository.addConnectedChannel(channel.chatId)
            authRepository.saveActiveChannelId(channel.chatId)
            wallpaperRepository.syncWallpapersFromChannel(channel.chatId)
            _toastEvent.emit("Connected to ${channel.title}")
        }
    }

    fun clearChannelPreview() {
        _channelPreviewState.value = ChannelPreviewState()
    }

    val connectedChannelIds: StateFlow<Set<Long>> = authRepository.connectedChannelIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun syncExternalChannel(chatId: Long) {
        viewModelScope.launch {
            val result = wallpaperRepository.syncWallpapersFromChannel(chatId)
            _toastEvent.emit(
                if (result.isSuccess) "Synced ${result.getOrDefault(0)} wallpapers"
                else "Sync failed"
            )
        }
    }

    fun removeExternalChannel(chatId: Long) {
        viewModelScope.launch {
            authRepository.removeConnectedChannel(chatId)
            _toastEvent.emit("Channel removed")
        }
    }

    fun renameCategory(oldName: String, newName: String) {
        viewModelScope.launch {
            val success = wallpaperRepository.renameCategory(oldName, newName)
            if (!success) {
                _toastEvent.emit("Failed to rename category on Telegram")
            }
        }
    }

    fun addCategory(categoryName: String) {
        viewModelScope.launch {
            val success = wallpaperRepository.addCategory(categoryName)
            if (!success) {
                _toastEvent.emit("Failed to add category \"$categoryName\" on Telegram")
            }
        }
    }

    fun loadThumbnailOnDemand(wallpaper: Wallpaper) {
        viewModelScope.launch {
            wallpaperRepository.loadThumbnailOnDemand(wallpaper)
        }
    }
}

