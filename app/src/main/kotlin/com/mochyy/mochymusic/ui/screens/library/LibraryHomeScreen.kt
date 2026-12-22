// the library tab's landing page, a collapsing title and search then the all, local, cached, history, genres and imported tabs, all has the import banner, pinned, the four category cards, recently added and liked, and a progress card sits at the top of all and local whlie songs download or files come in

package com.mochyy.mochymusic.ui.screens.library

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.ui.component.CreatePlaylistDialog
import com.mochyy.mochymusic.ui.screens.search.SearchColors
import com.mochyy.mochymusic.ui.theme.InterFontFamily
import com.mochyy.mochymusic.ui.theme.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.db.entities.PlaylistEntity
import com.mochyy.mochymusic.db.entities.PlaylistSongMap
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.mochyy.mochymusic.ui.menu.rememberResyncAll
import com.mochyy.mochymusic.LocalPlayerAwareWindowInsets
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.constants.HideLibraryImportBannerKey
import com.mochyy.mochymusic.constants.LocalFolderViewKey
import com.mochyy.mochymusic.viewmodels.LibraryShelfKind
import com.mochyy.mochymusic.viewmodels.LocalFolders
import com.mochyy.mochymusic.viewmodels.StorageViewModel
import com.mochyy.mochymusic.ui.screens.settings.storage.showExportDownloadsSheet
import com.mochyy.mochymusic.constants.ProfilePicUriKey
import com.mochyy.mochymusic.db.entities.Song
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.models.TransferBatch
import com.mochyy.mochymusic.playback.queues.ListQueue
import com.mochyy.mochymusic.ui.component.GlassState
import com.mochyy.mochymusic.ui.component.LikedCover
import com.mochyy.mochymusic.ui.component.LocalMenuState
import com.mochyy.mochymusic.ui.component.RewrapPillBanner
import com.mochyy.mochymusic.ui.component.navigateToTab
import com.mochyy.mochymusic.ui.component.rememberRewrapHero
import com.mochyy.mochymusic.ui.menu.SongMenu
import com.mochyy.mochymusic.ui.screens.profiles.rememberProfilePopupAnchor
import com.mochyy.mochymusic.ui.screens.recap.showRewarpStory
import com.mochyy.mochymusic.ui.screens.search.SearchAvatar
import com.mochyy.mochymusic.ui.screens.search.SearchHorizontalPadding
import com.mochyy.mochymusic.ui.screens.search.rememberCollapseProgress
import com.mochyy.mochymusic.ui.screens.settings.importsync.ImportProgressRoute
import com.mochyy.mochymusic.utils.rememberPreference
import com.mochyy.mochymusic.viewmodels.HistoryViewModel
import com.mochyy.mochymusic.viewmodels.LibraryHomeViewModel
import com.mochyy.mochymusic.viewmodels.LocalGenresViewModel
import com.mochyy.mochymusic.viewmodels.LibraryImportViewModel
import com.mochyy.mochymusic.module.catalog.SongItem
import com.mochyy.mochymusic.module.catalog.CatalogItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlin.math.ceil

// the biggest a pinned cover gets before another one fits in its row
private val PinnedTileMax = 150.dp
private val PinnedGap = 12.dp

@Composable
fun LibraryHomeScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    pureBlack: Boolean = false,
) {
    val viewModel: LibraryHomeViewModel = hiltViewModel()
    val importViewModel: LibraryImportViewModel = hiltViewModel()
    val playerConnection = LocalPlayerConnection.current
    val menuState = LocalMenuState.current
    val context = LocalContext.current

    var tab by rememberSaveable { mutableStateOf(LibraryTab.All) }
    var query by remember { mutableStateOf(TextFieldValue()) }
    val all = tab == LibraryTab.All
    val needsLibrary = all || tab == LibraryTab.Playlist || (tab.shelf == null && query.text.isNotBlank())
    val pinnedItems = if (all) viewModel.pinnedItems.collectAsStateWithLifecycle().value else emptyList()
    val songs = if (needsLibrary) viewModel.songs.collectAsStateWithLifecycle().value else emptyList()
    val artists = if (needsLibrary) viewModel.artists.collectAsStateWithLifecycle().value else emptyList()
    val albums = if (needsLibrary) viewModel.albums.collectAsStateWithLifecycle().value else emptyList()
    val playlists = if (needsLibrary) viewModel.playlists.collectAsStateWithLifecycle().value else emptyList()
    val likedSongs = if (all) viewModel.likedSongs.collectAsStateWithLifecycle().value else emptyList()
    val importProgress = if (all || tab == LibraryTab.Imported) viewModel.importProgress.collectAsStateWithLifecycle() else null
    val downloads = if (all || tab == LibraryTab.Offline) importViewModel.downloads.collectAsStateWithLifecycle() else null
    val localImports = if (all || tab == LibraryTab.Local) importViewModel.localImports.collectAsStateWithLifecycle() else null

    // only the open tab's shelf is collected; null while it is first read
    val shelfData = tab.shelf?.let { collectShelfTabData(viewModel, it) }
    // the offline tab is two shelves, the downloads above the cache
    val downloadedData = if (tab == LibraryTab.Offline) collectShelfTabData(viewModel, LibraryShelfKind.Downloaded) else null
    val localActions = if (tab == LibraryTab.Local) rememberLocalImportActions(importViewModel) else null

    // read inside the Cached and History tabs' rows only, so playback changes don't recompose this screen
    val showsPlayback = tab == LibraryTab.All || tab == LibraryTab.Downloads || tab == LibraryTab.Offline || tab == LibraryTab.History
    val nowPlaying = if (showsPlayback) playerConnection?.mediaMetadata?.collectAsStateWithLifecycle() else null
    val isPlaying = if (showsPlayback) playerConnection?.isEffectivelyPlaying?.collectAsStateWithLifecycle() else null

    val localShelfData = if (tab == LibraryTab.All || tab == LibraryTab.Playlist) {
        collectShelfTabData(viewModel, LibraryShelfKind.Local)
    } else null
    var audioPermissionGranted by remember { mutableStateOf(hasAudioPermission(context)) }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        audioPermissionGranted = granted
    }
    val deviceSongs by produceState(initialValue = emptyList<Song>(), audioPermissionGranted) {
        value = if (audioPermissionGranted) loadDeviceAudioSongs(context) else emptyList()
    }
    val localSongs = remember(deviceSongs, localShelfData) {
        if (deviceSongs.isNotEmpty()) deviceSongs else localShelfData?.songs.orEmpty().sortedByDescending { it.song.inLibrary }
    }
    val downloadedSongs = remember(shelfData) {
        shelfData?.songs.orEmpty().sortedByDescending { it.song.inLibrary }
    }
    val database = LocalDatabase.current
    val scope = rememberCoroutineScope()
    var showCreatePlaylist by remember { mutableStateOf(false) }

    // the History and Genres tabs only load once they're opened: one reads every play, the other every local song's genre
    val historyEvents = if (tab == LibraryTab.History) {
        hiltViewModel<HistoryViewModel>().events.collectAsStateWithLifecycle().value
    } else {
        null
    }
    val genres = if (tab == LibraryTab.Genres) {
        hiltViewModel<LocalGenresViewModel>().genres.collectAsStateWithLifecycle().value
    } else {
        null
    }
    // the folder cards and the downloads are only worked out while their tab is open
    val localFolders = if (tab == LibraryTab.Local) viewModel.localFolders.collectAsStateWithLifecycle().value else LocalFolders.Empty
    val (folderViewKey, onFolderViewKeyChange) = rememberPreference(LocalFolderViewKey, LocalFolderView.Folders.key)
    val folderView = LocalFolderView.fromKey(folderViewKey)
    // the tree's folders opened or closed by hand, a drive starts open and every other folder closed
    var toggledFolders by remember { mutableStateOf(emptySet<String>()) }
    val treeRows = remember(localFolders, toggledFolders, folderView) {
        if (folderView == LocalFolderView.Tree) localFolders.tree?.treeRows(toggledFolders).orEmpty() else emptyList()
    }
    // move to local reuses the storage page's export, only looked up while the offline tab is open
    val storageViewModel = if (tab == LibraryTab.Offline) hiltViewModel<StorageViewModel>() else null

    val profilePicStr by rememberPreference(ProfilePicUriKey, defaultValue = "")
    val (hideImportBanner, onHideImportBannerChange) = rememberPreference(HideLibraryImportBannerKey, defaultValue = false)
    val rewrapCard = if (all) rememberRewrapHero() else null

    // filtered off the main thread so typing in a large library never stalls the keyboard frame
    val results = if (query.text.isBlank()) emptyList() else produceState<List<CatalogItem>>(
        initialValue = emptyList(),
        query.text,
        songs,
        localSongs,
        artists,
        albums,
        playlists,
        tab,
        shelfData,
        downloadedData,
    ) {
        val q = query.text.trim()
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            if (tab.shelf != null) {
                // offline looks through its downloads and its cache together
                val shelves = listOfNotNull(downloadedData, shelfData)
                searchShelf(
                    q,
                    shelves.flatMap { it.songs }.distinctBy { it.id },
                    shelves.flatMap { it.artists }.distinctBy { it.id },
                    shelves.flatMap { it.albums }.distinctBy { it.key },
                    shelves.flatMap { it.playlists }.distinctBy { it.id },
                )
            } else {
                searchLibrary(q, (localSongs + songs).distinctBy { it.id }, artists, albums, playlists)
            }
        }
    }.value
    // only the imported tab needs the three import queries and the playlists grouped by source
    val services = if (tab == LibraryTab.Imported) {
        val grouped = remember(viewModel) {
            combine(
                viewModel.importedSources, viewModel.playlists, viewModel.playlistSources, viewModel.importedAlbums,
                ::importedServices,
            ).flowOn(Dispatchers.Default)
        }
        val initial = remember { importedServices(emptyList(), emptyList(), emptyMap(), emptyMap()) }
        grouped.collectAsStateWithLifecycle(initial).value
    } else emptyList()

    val listState = rememberLazyListState()
    val glassState = remember { GlassState() }
    val collapse = rememberCollapseProgress(listState)
    val bottomInset = LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding()

    val openImportSheet = { menuState.showLibraryImportSheet() }
    val openImportProgress = { navController.navigate(ImportProgressRoute) }
    val resyncAll = if (tab == LibraryTab.Imported) rememberResyncAll(navController) else null
    val openTransfer = { kind: TransferKind -> menuState.showTransferSheet(kind, importViewModel) }

    Box(modifier = modifier.fillMaxSize()) {
        LibraryScaffold(
            title = stringResource(R.string.filter_library),
            subtitle = null,
            searchPlaceholder = when (tab) {
                LibraryTab.Local -> stringResource(R.string.library_local_search)
                LibraryTab.Offline -> stringResource(R.string.library_offline_search)
                else -> stringResource(R.string.library_all_search)
            },
            query = query,
            onQueryChange = { query = it },
            listState = listState,
            glassState = glassState,
            collapseProvider = { collapse.value },
            pureBlack = pureBlack,
            trailing = {
                val (anchorMod, openPopup) = rememberProfilePopupAnchor(
                    anchorId = "library",
                    navController = navController,
                    popupSheets = menuState,
                    showEditHome = false,
                )
                SearchAvatar(
                    imageUrl = profilePicStr.ifBlank { null },
                    onClick = openPopup,
                    modifier = anchorMod,
                )
            },
            bottomInset = bottomInset,
        ) {
            item(key = "tabs") {
                LibraryTabChips(
                    selected = tab,
                    onSelect = { tab = it },
                    tabs = listOf(LibraryTab.All, LibraryTab.Downloads, LibraryTab.Playlist, LibraryTab.History),
                    modifier = Modifier.padding(horizontal = SearchHorizontalPadding),
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (query.text.isNotBlank()) {
                librarySearchResults(
                    results = results,
                    query = query.text,
                    onOpen = { item ->
                        if (shelfData != null) {
                            openShelfResult(item, shelfData, navController, playerConnection, context)
                        } else {
                            openLibraryItem(item, navController, playerConnection, (localSongs + songs).distinctBy { it.id })
                        }
                    },
                )
                return@LibraryScaffold
            }

            when (tab) {
                LibraryTab.All -> {
                    if (!audioPermissionGranted && localSongs.isEmpty()) {
                        item(key = "all_local_permission") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = SearchHorizontalPadding, vertical = 40.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Allow audio access to show device music",
                                        color = SearchColors.Primary.copy(alpha = 0.8f),
                                        fontFamily = InterFontFamily,
                                        fontSize = 14.sp,
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(percent = 50))
                                            .background(ChipSelected)
                                            .clickable { audioPermissionLauncher.launch(requiredAudioPermission()) }
                                            .padding(horizontal = 24.dp, vertical = 12.dp),
                                    ) {
                                        Text(
                                            text = "Allow Access",
                                            color = SearchColors.Primary,
                                            fontFamily = InterFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    } else if (localSongs.isEmpty()) {
                        item(key = "all_local_empty") {
                            LibraryEmptyState(text = "No local songs found")
                        }
                    } else {
                        items(localSongs, key = { "all_local_${it.id}" }, contentType = { "library_song" }) { song ->
                            val active = nowPlaying?.value?.id == song.id
                            LibraryListRow(
                                title = song.song.title,
                                subtitle = song.artists.joinToString { it.name }.ifBlank { null },
                                thumbnailUrl = song.song.thumbnailUrl,
                                isActive = active,
                                isPlaying = active && isPlaying?.value == true,
                                songId = song.id,
                                onClick = {
                                    playerConnection?.playQueue(
                                        ListQueue(
                                            title = context.getString(R.string.library_tab_all),
                                            items = localSongs.map { it.toMediaItem() },
                                            startIndex = localSongs.indexOf(song).coerceAtLeast(0),
                                        ),
                                    )
                                },
                                onLongClick = {
                                    menuState.show {
                                        SongMenu(originalSong = song, navController = navController, onDismiss = menuState::dismiss)
                                    }
                                },
                            )
                        }
                    }
                }

                LibraryTab.Downloads -> {
                    if (downloadedSongs.isEmpty()) {
                        item(key = "downloads_empty") {
                            LibraryEmptyState(text = stringResource(R.string.lib_offline_empty))
                        }
                    } else {
                        items(downloadedSongs, key = { "dl_${it.id}" }, contentType = { "library_song" }) { song ->
                            val active = nowPlaying?.value?.id == song.id
                            LibraryListRow(
                                title = song.song.title,
                                subtitle = song.artists.joinToString { it.name }.ifBlank { null },
                                thumbnailUrl = song.song.thumbnailUrl,
                                isActive = active,
                                isPlaying = active && isPlaying?.value == true,
                                songId = song.id,
                                onClick = {
                                    playerConnection?.playQueue(
                                        ListQueue(
                                            title = context.getString(R.string.downloaded),
                                            items = downloadedSongs.map { it.toMediaItem() },
                                            startIndex = downloadedSongs.indexOf(song).coerceAtLeast(0),
                                        ),
                                    )
                                },
                                onLongClick = {
                                    menuState.show {
                                        SongMenu(originalSong = song, navController = navController, onDismiss = menuState::dismiss)
                                    }
                                },
                            )
                        }
                    }
                }

                LibraryTab.Playlist -> {
                    val userPlaylists = playlists.filter { it.playlist.isEditable }
                    item(key = "create_playlist_btn") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = SearchHorizontalPadding, vertical = if (userPlaylists.isEmpty()) 48.dp else 16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Chip)
                                    .clickable { showCreatePlaylist = true }
                                    .padding(horizontal = 28.dp, vertical = 16.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.add),
                                    contentDescription = null,
                                    tint = SearchColors.Primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.create_playlist),
                                    color = SearchColors.Primary,
                                    fontFamily = InterFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    if (userPlaylists.isEmpty()) {
                        item(key = "playlists_empty") {
                            LibraryEmptyState(text = "No playlists yet")
                        }
                    } else {
                        items(userPlaylists, key = { "pl_${it.id}" }, contentType = { "library_playlist" }) { playlist ->
                            LibraryListRow(
                                title = playlist.playlist.name,
                                subtitle = "${playlist.songCount} songs",
                                thumbnailUrl = playlist.playlist.thumbnailUrl ?: playlist.thumbnails.firstOrNull(),
                                isActive = false,
                                isPlaying = false,
                                songId = null,
                                onClick = { navController.navigate("local_playlist/${playlist.id}") },
                                onLongClick = {},
                            )
                        }
                    }
                }

                LibraryTab.Local -> {
                    val actions = localActions ?: return@LibraryScaffold
                    val local = shelfData ?: return@LibraryScaffold
                    libraryProgressCards(null, localImports?.value, openTransfer)
                    libraryLocalTab(
                        data = local,
                        folders = localFolders,
                        view = folderView,
                        onViewChange = { onFolderViewKeyChange(it.key) },
                        treeRows = treeRows,
                        onToggleFolder = { path -> toggledFolders = if (path in toggledFolders) toggledFolders - path else toggledFolders + path },
                        hasStorageAccess = actions.hasStorageAccess,
                        onImport = actions::importFromPhone,
                        onScan = actions::scanPhone,
                        onAddFolder = actions::pickFolder,
                        onManage = { navController.navigate(MusicFoldersRoute) },
                        navController = navController,
                    )
                }

                LibraryTab.Offline -> {
                    val cached = shelfData ?: return@LibraryScaffold
                    val downloaded = downloadedData ?: return@LibraryScaffold
                    libraryProgressCards(downloads?.value, null, openTransfer)
                    libraryOfflineTab(
                        downloaded = downloaded,
                        cached = cached,
                        nowPlayingId = { nowPlaying?.value?.id },
                        isPlaying = { isPlaying?.value == true },
                        onPlayCached = { song -> playShelf(cached, cached.songs.indexOf(song), playerConnection, context) },
                        onMenu = { song ->
                            menuState.show {
                                SongMenu(originalSong = song, navController = navController, onDismiss = menuState::dismiss)
                            }
                        },
                        onManageCache = {
                            menuState.showManageCachedSheet(
                                cachedSongs = cached.songs,
                                onClearCache = viewModel::clearCache,
                                onRemove = viewModel::removeFromCache,
                            )
                        },
                        onMoveToLocal = { storageViewModel?.let { menuState.showExportDownloadsSheet(it, move = true) } },
                        navController = navController,
                    )
                }

                LibraryTab.History -> libraryHistoryTab(historyEvents, nowPlaying, isPlaying, playerConnection, navController)

                LibraryTab.Genres -> libraryGenresTab(genres, navController)

                LibraryTab.Imported -> libraryImportedTab(
                    importProgress = importProgress?.value ?: return@LibraryScaffold,
                    services = services,
                    onOpenImportSheet = openImportSheet,
                    onOpenImportProgress = openImportProgress,
                    onOpenSongs = { navController.navigate("library/imported/${it.key}") },
                    onOpenPlaylists = { navController.navigate("library/imported/${it.key}/playlists") },
                    onOpenAlbums = { navController.navigate("library/imported/${it.key}/albums") },
                    onManage = {
                        menuState.showManageImportsSheet(
                            sources = services.filterNot { it.isEmpty }.map { it.source },
                            viewModel = importViewModel,
                            onResyncAll = resyncAll ?: return@libraryImportedTab,
                        )
                    },
                )
            }
        }
    }

    if (showCreatePlaylist) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylist = false },
            onPlaylistCreated = { playlistId ->
                showCreatePlaylist = false
                navController.navigate("local_playlist/$playlistId")
            },
        )
    }
}

/** The download and local import cards; each only shows while its job runs, and a tab passes only the ones that belong on it. */
private fun LazyListScope.libraryProgressCards(
    downloads: TransferBatch?,
    localImports: TransferBatch?,
    onOpen: (TransferKind) -> Unit,
) {
    item(key = "progress_cards") {
        Column(modifier = Modifier.padding(horizontal = SearchHorizontalPadding)) {
            if (downloads != null) {
                LibraryProgressCard(stringResource(TransferKind.Downloads.title), downloads, onClick = { onOpen(TransferKind.Downloads) })
            }
            if (localImports != null) {
                LibraryProgressCard(stringResource(TransferKind.LocalImport.title), localImports, onClick = { onOpen(TransferKind.LocalImport) })
            }
        }
    }
}

private fun LazyListScope.libraryAllTab(
    pinnedItems: List<CatalogItem>,
    songs: List<Song>,
    artists: Int,
    artistCovers: List<String?>,
    albums: Int,
    albumCovers: List<String?>,
    playlists: Int,
    playlistCovers: List<String?>,
    likedSongs: List<Song>,
    rewrapBanner: (@Composable () -> Unit)?,
    importBanner: (@Composable () -> Unit)?,
    onOpen: (CatalogItem) -> Unit,
    onUnpin: (String) -> Unit,
    navController: NavController,
) {
    if (rewrapBanner != null) {
        item(key = "rewrap_banner") {
            rewrapBanner()
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
    // even in a library with nothing in it since that's when it matters most, it opens the import sheet and is the import's progress bar while one runs
    if (importBanner != null) {
        item(key = "import_banner") {
            importBanner()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // A completely empty library gets one honest message instead of four zero-count cards.
    if (songs.isEmpty() && albums == 0 && artists == 0 && playlists == 0 && pinnedItems.isEmpty()) {
        item(key = "empty") { LibraryEmptyState(text = stringResource(R.string.library_empty_import)) }
        return
    }

    // pinned disappears entirely when nothing is pinned instead of showing an empty grid of placeholders which on a fresh install would be the frist thing on screen
    if (pinnedItems.isNotEmpty()) {
        item(key = "pinned_header") {
            LibrarySectionTitle(stringResource(R.string.library_pinned))
            Spacer(modifier = Modifier.height(12.dp))
            LibraryRule()
            Spacer(modifier = Modifier.height(16.dp))
        }
        item(key = "pinned_grid") {
            val contentWidth = with(androidx.compose.ui.platform.LocalDensity.current) {
                androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.width.toDp()
            } - SearchHorizontalPadding * 2
            // three across on a phone held upright; on its side three filled the width and each tile was taller than the screen
            val columns = ceil((contentWidth + PinnedGap) / (PinnedTileMax + PinnedGap)).toInt().coerceIn(3, 9)
            Column(
                verticalArrangement = Arrangement.spacedBy(PinnedGap),
                modifier = Modifier.fillMaxWidth().padding(horizontal = SearchHorizontalPadding),
            ) {
                pinnedItems.take(9).chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(PinnedGap)) {
                        row.forEach { item ->
                            LibraryPinnedTile(
                                thumbnailUrl = item.thumbnail,
                                sharedElementKey = com.mochyy.mochymusic.ui.component.coverTransitionKey(item),
                                onClick = { onOpen(item) },
                                onLongClick = { onUnpin(item.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        // Keeps the last row's tiles the same size as a full row's.
                        repeat(columns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            LibraryRule()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    item(key = "categories") {
        LibraryCardGrid(
            listOf(
                LibraryCardEntry(stringResource(R.string.songs), songs.size, songs.take(4).map { it.song.thumbnailUrl }, {
                    navController.navigate("library/songs")
                }),
                LibraryCardEntry(stringResource(R.string.playlists), playlists, playlistCovers, { navController.navigate("library/playlists") }),
                LibraryCardEntry(stringResource(R.string.albums), albums, albumCovers, { navController.navigate("library/albums") }),
                LibraryCardEntry(stringResource(R.string.artists), artists, artistCovers, { navController.navigate("library/artists") }, roundCovers = true),
            ),
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    if (songs.isNotEmpty()) {
        item(key = "recently_added") {
            LibraryWideCard(
                title = stringResource(R.string.library_recently_added),
                count = songs.size,
                covers = songs.take(4).map { it.song.thumbnailUrl },
                onClick = { navController.navigate("library/added") },
                modifier = Modifier.padding(horizontal = SearchHorizontalPadding),
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (likedSongs.isNotEmpty()) {
        item(key = "liked_songs") {
            LibraryWideCard(
                title = stringResource(R.string.liked),
                count = likedSongs.size,
                covers = likedSongs.take(4).map { it.song.thumbnailUrl },
                onClick = { navController.navigate("auto_playlist/liked") },
                sharedElementKey = "playlist-liked",
                art = { LikedCover(it) },
                modifier = Modifier.padding(horizontal = SearchHorizontalPadding),
            )
        }
    }
}

// a song found on the local or cached tab plays among that tab's songs from what's on this phone, not as a radio that needs a connection
private fun openShelfResult(
    item: CatalogItem,
    shelf: ShelfTabData,
    navController: NavController,
    playerConnection: com.mochyy.mochymusic.playback.PlayerConnection?,
    context: Context,
) {
    val index = if (item is SongItem) shelf.songs.indexOfFirst { it.id == item.id } else -1
    if (index < 0) {
        openLibraryItem(item, navController, playerConnection, shelf.songs)
        return
    }
    playShelf(shelf, index, playerConnection, context)
}

/** The shelf's songs as one queue, in the order the tab shows them, starting at [startIndex]. */
private fun playShelf(
    shelf: ShelfTabData,
    startIndex: Int,
    playerConnection: com.mochyy.mochymusic.playback.PlayerConnection?,
    context: Context,
) {
    playerConnection?.playQueue(
        ListQueue(
            title = context.getString(shelf.kind.labelRes),
            items = shelf.songs.map { it.toMediaItem() },
            startIndex = startIndex.coerceAtLeast(0),
        ),
    )
}
