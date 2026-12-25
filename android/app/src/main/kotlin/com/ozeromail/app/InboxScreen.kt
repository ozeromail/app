package com.ozeromail.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.icu.text.DateFormat
import android.icu.util.TimeZone
import android.os.SystemClock
import android.text.format.DateUtils
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.math.min
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.ozero_api.AccountItem
import uniffi.ozero_api.AccountMark
import uniffi.ozero_api.Category
import uniffi.ozero_api.CoreException
import uniffi.ozero_api.DraftItem
import uniffi.ozero_api.FolderItem
import uniffi.ozero_api.FolderRole
import uniffi.ozero_api.InboxTab
import uniffi.ozero_api.InviteAnswer
import uniffi.ozero_api.InviteItem
import uniffi.ozero_api.Mailbox
import uniffi.ozero_api.MessageItem
import uniffi.ozero_api.PersonCard
import uniffi.ozero_api.SearchFilterItem
import uniffi.ozero_api.UnsentItem
import uniffi.ozero_api.undoSeconds
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Date

/** How soon after a sync a return to the app syncs again. */
private const val RESYNC_MS = 30_000L

/** How long a check the user waits on goes before it says it is slow, and before it lets them go. */
private const val SLOW_MS = 10_000L
private const val GIVE_UP_MS = 30_000L

/** How long the line over the dock says a check went through. */
private const val UP_TO_DATE_MS = 2_000L

/** How long syncs on their own may fail on the network before the error shows. */
private const val BLIP_MS = 60_000L

/** How many more rows the list reads at a time, and how far from its end it starts to. */
private const val PAGE = 100
private const val AHEAD = 20

/** Rows read of each other tab: what shows of its page as it glides past. */
private const val PAGE_ROWS = 12

private val MailboxSaver = Saver<Mailbox, Long>(
    save = { it.key() },
    restore = {
        when {
            it >= 0 -> Mailbox.Folder(it)
            it == UNREAD_KEY -> Mailbox.Unread
            it == FILES_KEY -> Mailbox.Files
            else -> Mailbox.Unified(FolderRole.entries[(-1L - it).toInt()])
        }
    },
)

/** Below every role's key. */
private const val UNREAD_KEY = -100L
private const val FILES_KEY = -101L

/** A folder by its id, which is positive; the unified mailboxes as their role below zero, then unread and files. */
fun Mailbox.key(): Long = when (this) {
    is Mailbox.Folder -> id
    is Mailbox.Unified -> -1L - role.ordinal
    Mailbox.Unread -> UNREAD_KEY
    Mailbox.Files -> FILES_KEY
}

/**
 * The unified inbox, or another mailbox picked in the accounts sheet: shows what is saved at
 * once, then syncs; pull down to sync again. [onNoAccounts] runs once the last account is
 * removed.
 */
@OptIn(ExperimentalTransitionApi::class)
@Composable
fun InboxScreen(mail: Mail, onNoAccounts: () -> Unit) {
    var messages by remember { mutableStateOf(emptyList<MessageItem>()) }
    var mailbox by rememberSaveable(stateSaver = MailboxSaver) { mutableStateOf<Mailbox>(Mail.INBOX) }
    var syncing by remember { mutableStateOf(false) }
    // A sync asked for while one runs, say for a new account, runs right after it; quiet if
    // every ask for it was.
    var syncAgain by remember { mutableStateOf(emptyMap<Mailbox, Boolean>()) }
    // When the last sync that went through began.
    var lastSync by remember { mutableLongStateOf(-RESYNC_MS) }
    // Since when syncs on their own have met no network, if they do.
    var offlineSince by remember { mutableStateOf<Long?>(null) }
    // Only a pull shows the spinner; syncs on their own stay quiet over the saved mail.
    var pulled by remember { mutableStateOf(false) }
    // Mailboxes synced since the app opened: until then, their empty list waits for its mail.
    var syncedBoxes by remember { mutableStateOf(emptySet<Mailbox>()) }
    // Until the saved list is read, an empty one says nothing.
    var listLoaded by remember { mutableStateOf(false) }
    // How many rows the list reads; scrolling near its end reads more.
    var listSize by remember { mutableIntStateOf(PAGE) }
    // The saved mail ended before `listSize`: more has to come from the servers.
    var savedEnds by remember { mutableStateOf(false) }
    // Older mail is on its way from the servers.
    var loadingOlder by remember { mutableStateOf(false) }
    // Counts the loads that found more older mail, so the list looks at its end again after each.
    var olderLoads by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<Int?>(null) }
    // The accounts [error] is about, when a check failed for some and not others.
    var failing by remember { mutableStateOf(emptyList<String>()) }

    fun fail(e: CoreException, accounts: List<String> = emptyList()) {
        error = e.text()
        failing = accounts
    }
    // When the inbox last synced, on the clock, to say how fresh it is.
    var checkedAt by remember { mutableStateOf<Long?>(null) }
    // A check the user waits on: how long it has gone (0, slow, given up), and whether it just went through.
    var slow by remember { mutableIntStateOf(0) }
    var upToDate by remember { mutableStateOf(false) }
    // The message read: on its own screen, or beside the list on a screen large enough for both.
    var open by remember { mutableStateOf<MessageItem?>(null) }
    // Read by the loads too, which outlive a turn of the screen.
    val wide by rememberUpdatedState(LocalRoom.current.wide)
    var composing by remember { mutableStateOf<Composing?>(null) }
    // One answer or forward at a time: a second tap would replace the one being written.
    var writing by remember { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(Category.PEOPLE) }
    var tabs by remember { mutableStateOf(emptyList<InboxTab>()) }
    // Unread People mail of each account's inbox, by account id.
    var peopleUnread by remember { mutableStateOf(emptyMap<Long, Int>()) }
    // The first rows of the other tabs, so a tab glides in with its mail already there.
    var others by remember { mutableStateOf(emptyMap<Category, List<MessageItem>>()) }
    // The list shown is the next tab's first rows, until its saved list is read: it has no end to scroll to yet.
    var preview by remember { mutableStateOf(false) }
    var inboxEmpty by remember { mutableStateOf(false) }
    var unsent by remember { mutableStateOf(emptyList<UnsentItem>()) }
    var searching by rememberSaveable { mutableStateOf(false) }
    // Whose mail the search screen lists instead of a search: from a person's card.
    var person by remember { mutableStateOf<PersonCard?>(null) }
    // The person was picked on the search screen, so back returns there.
    var personFromSearch by remember { mutableStateOf(false) }
    var draftsOpen by rememberSaveable { mutableStateOf(false) }
    var addingAccount by rememberSaveable { mutableStateOf(false) }
    // The account being signed in to again, by id.
    var signingIn by rememberSaveable { mutableStateOf<Long?>(null) }
    var accountsOpen by rememberSaveable { mutableStateOf(false) }
    // A finger raising the accounts sheet from the dock.
    val lift = remember { Lift() }
    // The settings' pages open, the top one last; none while they are closed.
    var settingsPages by rememberSaveable { mutableStateOf(emptyList<Long>()) }
    // Accounts removed while the app runs.
    val removed = remember { mutableSetOf<Long>() }
    var accounts by remember { mutableStateOf(emptyList<AccountItem>()) }
    // The default signature, for accounts without their own.
    var signature by remember { mutableStateOf("") }
    var folders by remember { mutableStateOf(emptyList<FolderItem>()) }
    val context = LocalContext.current
    val settings = remember { Settings(context) }
    // Mailboxes ever synced on this phone: one opened again shows its saved mail and syncs quietly.
    var everSynced by remember { mutableStateOf(settings.syncedBoxes) }
    fun keepSynced(boxes: Set<Long>) {
        everSynced = boxes
        settings.syncedBoxes = boxes
    }
    var swipes by remember { mutableStateOf(settings.swipes) }
    var groups by remember { mutableStateOf(settings.groups) }
    var allBoxes by remember { mutableStateOf(settings.allBoxes) }
    var swipeTip by remember { mutableStateOf(!settings.swipeTipSeen) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchFilter by remember { mutableStateOf(SearchFilterItem()) }
    // Messages chosen to act on together, in the order they were chosen.
    var chosen by remember { mutableStateOf(emptySet<Long>()) }
    // Messages waiting on the snooze sheet for a time.
    var snoozing by remember { mutableStateOf<Snoozing?>(null) }
    // A message swiped to another folder, off the list while the folder is picked.
    var moving by remember { mutableStateOf<Moving?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    // One clock for every place the toasts show: the dock, the drafts and the message screen.
    ToastClock(snackbar)
    // The report of the crash that closed the app last time, until the person decides.
    var crash by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        crash = withContext(Dispatchers.IO) { Crashes.last(context) }
    }
    val archived = stringResource(R.string.inbox_archived)
    val movedBack = stringResource(R.string.inbox_moved_back)
    val spammed = stringResource(R.string.inbox_spammed)
    val trashed = stringResource(R.string.inbox_trashed)
    val undoLate = stringResource(R.string.inbox_undo_late)
    val deleted = stringResource(R.string.inbox_deleted)
    val threadTrashed = stringResource(R.string.inbox_thread_trashed)
    val threadDeleted = stringResource(R.string.inbox_thread_deleted)
    val emptied = stringResource(R.string.inbox_emptied)
    val reverted = stringResource(R.string.inbox_reverted)
    val undo = stringResource(R.string.action_undo)
    val sending = stringResource(R.string.inbox_sending)
    val draftSaved = stringResource(R.string.draft_saved)
    val openAgain = stringResource(R.string.action_open)
    val draftDeleted = stringResource(R.string.draft_deleted)
    val folderPinned = stringResource(R.string.folder_pinned)
    val folderUnpinned = stringResource(R.string.folder_unpinned)

    val drafts by mail.drafts.collectAsState()

    // The account whose inbox is open, which keeps its tabs; null in the unified inbox and elsewhere.
    fun inboxAccount(): Long? = (mailbox as? Mailbox.Folder)?.let { box ->
        folders.find { it.id == box.id && it.role == FolderRole.INBOX }?.accountId
    }

    fun tabbed() = mailbox == Mail.INBOX || inboxAccount() != null

    suspend fun loadList() {
        val shown = tab to mailbox
        try {
            val size = listSize
            val found = if (tabbed()) mail.inbox(inboxAccount(), tab, size) else mail.mailbox(mailbox, size)
            // A tab or mailbox picked meanwhile loads its own list.
            if (tab to mailbox == shown) {
                // Beside the list, the message goes when its row does, as when it moved on another device.
                val reading = open?.id
                if (wide && messages.any { it.id == reading } && found.none { it.id == reading }) open = null
                messages = found
                preview = false
                savedEnds = found.size < size
            }
        } catch (e: CoreException) {
            // Never leave the last list's messages under the new one.
            if (tab to mailbox == shown) messages = emptyList()
            fail(e)
        }
        listLoaded = true
    }

    suspend fun counts() {
        try {
            tabs = mail.tabs(inboxAccount())
            unsent = mail.unsent()
            inboxEmpty = mail.inboxEmpty(inboxAccount())
            peopleUnread = mail.peopleUnread()
        } catch (e: CoreException) {
            fail(e)
        }
    }

    suspend fun loadAccounts() {
        try {
            accounts = mail.accounts()
            signature = mail.signature()
        } catch (e: CoreException) {
            fail(e)
        }
    }

    suspend fun loadOthers() {
        if (!tabbed()) return
        val showing = tab
        val account = inboxAccount()
        try {
            val read = coroutineScope {
                Category.entries.filter { it != showing }.map { it to async { mail.inbox(account, it, PAGE_ROWS) } }
            }.map { (category, rows) -> category to rows.await() }
            others = others + read
        } catch (e: CoreException) {
            Log.w("Ozero", "other tabs", e)
        }
    }

    suspend fun load() {
        loadList()
        counts()
        loadOthers()
    }

    suspend fun loadFolders() {
        try {
            val found = mail.folders()
            if (found != folders) folders = found
        } catch (e: CoreException) {
            fail(e)
        }
    }

    /**
     * The list is scrolled near its end: more of the saved mail, or once that ends, older mail
     * from the servers of a mailbox synced since the app opened.
     */
    suspend fun loadMore() {
        if (!savedEnds) {
            listSize += PAGE
            loadList()
            return
        }
        val box = mailbox
        if (loadingOlder || box !in syncedBoxes) return
        loadingOlder = true
        try {
            // Once the servers have nothing older, the core answers without asking them.
            if (mail.older(box)) olderLoads++
        } catch (e: CoreException) {
            fail(e)
        } finally {
            loadingOlder = false
        }
        loadList()
    }

    /** Saves a change to an account; the sheet and the rows show it once it is saved. */
    fun changeAccount(change: suspend () -> Unit) {
        scope.launch {
            try {
                change()
            } catch (e: CoreException) {
                fail(e)
            }
        }
    }

    /** The same for a field of [account] that saves as its page closes: not once it is removed. */
    fun changeAccount(account: AccountItem, change: suspend () -> Unit) {
        if (account.id !in removed) changeAccount(change)
    }

    /**
     * Syncs [box] in every account; false if one failed. One asked for while one runs follows
     * it. A [quiet] one, not asked for by the user, keeps a short network blip off the screen,
     * and the error already there until it goes through: the app tries again soon on its own.
     */
    suspend fun sync(box: Mailbox = Mail.INBOX, quiet: Boolean = false): Boolean {
        if (syncing) {
            syncAgain += box to (quiet && syncAgain[box] != false)
            return true
        }
        syncing = true
        // Whatever ends it, also the app going away mid-sync, the next sync must not wait on it for good.
        val started = SystemClock.elapsedRealtime()
        var synced = false
        try {
            if (!quiet) error = null
            // A refused login shows as its account's card over the list, not as an error.
            var refused = false
            // The accounts a failure is about, when others got through.
            var named = emptyList<String>()
            synced = try {
                // Snoozed mail due by now is on top before the new mail comes.
                if (box == Mail.INBOX) {
                    mail.wake()
                    mail.scheduleWake()
                }
                refused = mail.refresh(box) { named = it }
                if (box == Mail.INBOX) {
                    lastSync = started
                    checkedAt = System.currentTimeMillis()
                }
                offlineSince = null
                error = null
                true
            } catch (e: CoreException) {
                // Another error means the network is there.
                val since = if (e is CoreException.Network) offlineSince ?: started else null
                offlineSince = since
                if (quiet && since != null && started - since < BLIP_MS) {
                    Log.w("Ozero", "sync failed", e)
                } else {
                    fail(e, named)
                }
                false
            }
            if (box == Mail.INBOX) {
                // Whatever synced is on screen now, also when one account failed: no notification later.
                try {
                    mail.forgetNewMail()
                } catch (e: CoreException) {
                    fail(e)
                }
                MailWorker.clearNotifications(context)
                mail.prefetch()
            }
            // The first read may have failed; and an account may need signing in again now, or no more.
            if (accounts.isEmpty() || refused) loadAccounts()
            load()
            // The mailboxes beside the list show what the sync listed.
            loadFolders()
        } finally {
            syncing = false
        }
        if (synced) {
            syncedBoxes += box
            if (box.key() !in everSynced) keepSynced(everSynced + box.key())
        }
        syncAgain.entries.firstOrNull()?.let { (next, quietly) ->
            syncAgain -= next
            return sync(next, quietly)
        }
        // The spinner shows for a moment, however quick the sync.
        if (pulled) delay(started + PULLED_MS - SystemClock.elapsedRealtime())
        upToDate = pulled && synced
        pulled = false
        return synced
    }

    // The first mail of an empty list is on its way: its words say what the list waits for. Only the
    // first time: after that an empty list is empty until a sync brings something.
    val waiting = syncing && listLoaded && messages.isEmpty() && mailbox.key() !in everSynced
    // A check the user waits on says when it is slow; a pull lets go after a while, and the sync
    // goes on behind. Its words then say so, until it ends.
    LaunchedEffect(pulled || waiting) {
        if (!pulled && !waiting) return@LaunchedEffect
        slow = 0
        delay(SLOW_MS)
        slow = 1
        delay(GIVE_UP_MS - SLOW_MS)
        slow = 2
        pulled = false
    }
    LaunchedEffect(upToDate) {
        if (!upToDate) return@LaunchedEffect
        delay(UP_TO_DATE_MS)
        upToDate = false
    }
    LaunchedEffect(syncing) {
        if (!syncing) slow = 0
    }

    // Only change when one is added.
    LaunchedEffect(addingAccount) {
        if (!addingAccount) loadAccounts()
    }
    // Also once the folders show that the mailbox is an account's inbox, with tabs.
    LaunchedEffect(tab, mailbox, tabbed()) {
        chosen = emptySet()
        open = null
        listSize = PAGE
        loadList()
        // On the list's next layout: a scroll now would lay it out at once, maybe in the middle of a layout.
        listState.requestScrollToItem(0)
    }
    // Near the end of the list, the next rows come before the finger gets there.
    // Also for a list the core cuts short to nothing.
    LaunchedEffect(tab, mailbox, messages.size, olderLoads, syncedBoxes, preview) {
        if (preview) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: return@snapshotFlow false
            last >= info.totalItemsCount - AHEAD
        }.first { it }
        loadMore()
    }
    // Another mailbox brings in what changed in it; the inbox keeps itself up to date. An
    // account's inbox has tabs and counts of its own.
    LaunchedEffect(mailbox, inboxAccount()) {
        others = emptyMap()
        counts()
        loadOthers()
        // An account's inbox comes with the inbox sync.
        if (!tabbed()) sync(mailbox)
    }
    // Folders show once a sync has listed them: they are read after each sync, and each time the sheet opens.
    LaunchedEffect(accountsOpen) {
        if (!accountsOpen && folders.isNotEmpty()) return@LaunchedEffect
        loadFolders()
    }
    val askToNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        // Asked once the inbox shows, so it is clear what the notifications are for.
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            askToNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Only once there is an account: without one a check has nothing to do.
    LaunchedEffect(accounts.isEmpty()) {
        if (accounts.isNotEmpty()) MailWorker.schedule(context)
    }
    // On opening and on every return to the app: mail that came meanwhile shows without a pull.
    // Not again right after one, as when back from the file picker or a link.
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        // Contacts may have changed meanwhile, or the access to them.
        mail.readContacts()
        // A failure from before the app was away says nothing about the network now.
        offlineSince = null
        if (SystemClock.elapsedRealtime() - lastSync > RESYNC_MS) {
            scope.launch {
                sync(quiet = true)
                if (!tabbed()) sync(mailbox, quiet = true)
            }
        }
    }
    // While the app is on screen, new mail shows as it arrives.
    // An account signed in to again starts waiting, with its new secret.
    LifecycleStartEffect(accounts.map { it.id to it.needsSignIn }) {
        val watching = scope.launch {
            // In the screen's scope: leaving the app ends the watch, not a sync it started.
            mail.watch(accounts) { scope.async { sync(quiet = true) }.await() }
        }
        onStopOrDispose { watching.cancel() }
    }
    // Once the phone is back online, a failed sync goes again at once rather than at its next
    // turn, and the error goes with it.
    LifecycleStartEffect(Unit) {
        val back = scope.launch {
            backOnline(context).collect {
                if (offlineSince == null && error != R.string.error_network) return@collect
                sync(quiet = true)
                if (!tabbed()) sync(mailbox, quiet = true)
            }
        }
        onStopOrDispose { back.cancel() }
    }

    /** Shows a toast without undo, in place of any other; true if its [action] was tapped. */
    suspend fun note(text: String, action: String? = null): Boolean {
        snackbar.currentSnackbarData?.dismiss()
        return snackbar.showSnackbar(text, action, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed
    }

    /**
     * Shows a toast for [undoSeconds]; true if Undo was tapped. One toast at a time. With [go],
     * it can also show that folder.
     */
    suspend fun offerUndo(text: String, go: Mailbox? = null): Boolean = snackbar.offerUndo(text, undo, go)

    /** Takes [actions] back, or says the server already has them. */
    suspend fun takeBack(actions: List<Long>) {
        if (!mail.undo(actions)) note(undoLate)
    }

    /** A blank message with its signature; unsigned rather than not at all. */
    suspend fun freshDraft() = try {
        mail.newDraft()
    } catch (_: CoreException) {
        NEW_DRAFT
    }

    // A mailto link or something shared from another app. What was being written is kept as a draft.
    LaunchedEffect(Unit) {
        for (shared in mail.shared) {
            composing = Composing(
                freshDraft().copy(to = shared.to, cc = shared.cc, subject = shared.subject, text = shared.text),
                shared = shared.files,
            )
        }
    }

    // What changed the mail, here or in the background, shows at once; so does an action the
    // server refused and the phone undid.
    LaunchedEffect(Unit) {
        mail.changes.collect {
            load()
            loadAccounts()
            try {
                // After the toast on screen, which may still offer Undo.
                if (mail.takeReverted()) scope.launch { snackbar.showSnackbar(reverted) }
            } catch (e: CoreException) {
                fail(e)
            }
        }
    }

    /**
     * Opens compose with the draft [make] gives for [original], once at a time; not if the
     * user has left the message meanwhile, as a forward may wait for its text to download.
     */
    fun write(original: MessageItem, make: suspend () -> DraftItem) {
        if (writing) return
        writing = true
        val reading = open?.id
        scope.launch {
            try {
                val draft = make()
                if (open?.id == reading) composing = Composing(draft, original)
            } catch (e: CoreException) {
                fail(e)
            } finally {
                writing = false
            }
        }
    }

    /** Sent: back to the list, where the toast can bring the message back to edit it. */
    fun sent(id: Long, message: Composing) {
        composing = null
        open = null
        scope.launch {
            if (!offerUndo(sending)) return@launch
            mail.undoSend(id)?.let { composing = message.copy(draft = it, shared = emptyList()) }
        }
    }

    /** A new message, to [to] if given. */
    fun compose(to: String = "") {
        scope.launch {
            val draft = freshDraft()
            // A second tap meanwhile opens nothing more.
            if (composing == null) composing = Composing(draft.copy(to = to))
        }
    }

    /** A draft from the list, with the message it answers if that is still saved. */
    fun openDraft(draft: DraftItem) {
        scope.launch {
            val original = draft.replyTo?.let { id ->
                try {
                    mail.message(id)
                } catch (_: CoreException) {
                    null
                }
            }
            composing = Composing(draft, original)
        }
    }

    /** Closed with something written: the toast says where it went, and can open it again. */
    fun kept() {
        scope.launch {
            try {
                mail.pushDrafts()
            } catch (e: CoreException) {
                // Saved on the phone; the next sync takes it to the server.
                Log.w("Ozero", "drafts not pushed", e)
            }
        }
        scope.launch {
            if (!note(draftSaved, openAgain)) return@launch
            // Saved by now: the save goes as soon as the screen closes. A draft from another device may be newer.
            val saved = mail.drafts.value
            (saved.find { it.draft.id == mail.lastSaved } ?: saved.firstOrNull())?.let { openDraft(it.draft) }
        }
    }

    /** Thrown away: the toast can bring it back, with its files, saved again to go on writing. */
    fun discarded(draft: DraftItem, original: MessageItem?) {
        composing = null
        scope.launch {
            // Nothing written is not worth bringing back.
            if (draft.isBlank()) {
                note(draftDeleted)
                return@launch
            }
            if (!offerUndo(draftDeleted)) return@launch
            try {
                composing = Composing(mail.restoreDraft(draft), original)
            } catch (e: CoreException) {
                fail(e)
            }
        }
    }

    /**
     * The messages leave the list at once, for their account's folder of [role] if they go to
     * one; the toast can take them all back for a moment, or show that folder.
     */
    fun remove(
        gone: List<MessageItem>,
        toast: String,
        role: FolderRole?,
        move: suspend (List<MessageItem>) -> List<Long>,
        reset: () -> Unit = {},
        to: FolderItem? = null,
        undone: suspend () -> Unit = {},
    ) {
        val account = gone.map { it.accountId }.distinct().singleOrNull()
        val go = (to ?: folders.find { it.accountId == account && it.role == role })?.let { Mailbox.Folder(it.id) }
        scope.launch {
            val actions = try {
                move(gone)
            } catch (e: CoreException) {
                fail(e)
                reset()
                return@launch
            }
            val moved = gone.map { it.id }.toSet()
            messages = messages.filterNot { it.id in moved }
            // Beside the list, the message goes with its row.
            if (open?.id in moved) open = null
            // Also after success: a list read before the archive may bring the row back.
            reset()
            if (offerUndo(toast, go.takeIf { it != mailbox })) {
                takeBack(actions)
                undone()
            }
        }
    }

    /** Blocks [message]'s sender; Undo unblocks them and brings their mail back. */
    fun block(message: MessageItem) = remove(
        listOf(message),
        context.getString(R.string.inbox_blocked, message.fromEmail),
        FolderRole.JUNK,
        { mail.blockSender(message) },
        undone = { mail.unblockSender(message.fromEmail) },
    )

    /** Delete: into the trash, or for good from there. */
    fun delete(gone: List<MessageItem>, reset: () -> Unit = {}) {
        val forever = gone.none { it.canTrash }
        // A conversation goes whole, and the toast says so.
        val whole = gone.any { it.threadCount > 1u }
        val toast = when {
            forever -> if (whole) threadDeleted else deleted
            else -> if (whole) threadTrashed else trashed
        }
        remove(gone, toast, FolderRole.TRASH.takeUnless { forever }, mail::delete, reset)
    }

    /** Empties the open trash or spam for good, on the server too; the toast can take it back for a moment. */
    fun empty() {
        val from = mailbox
        scope.launch {
            val actions = try {
                mail.emptyMailbox(from)
            } catch (e: CoreException) {
                fail(e)
                return@launch
            }
            if (mailbox == from) {
                messages = emptyList()
                open = null
            }
            if (offerUndo(emptied)) takeBack(actions)
        }
    }

    /**
     * Answers [invitation] with [comment] for its organizer. Where that takes it to the archive,
     * as Done would, [onArchived] moves on from it. The toast can take the answer back, or
     * write to the organizer when there was nothing to say yet.
     */
    fun answer(invitation: MessageItem, invite: InviteItem, answer: InviteAnswer, comment: String, onArchived: () -> Unit) {
        scope.launch {
            val answered = try {
                mail.answerInvite(invitation, answer, comment, context.getString(answerSubject(answer), invite.summary))
            } catch (e: CoreException) {
                fail(e)
                return@launch
            }
            if (answered.archived) onArchived()
            val write = ToastAction(context.getString(R.string.invite_write)) {
                write(invitation) { mail.reply(invitation, all = false) }
            }.takeIf { comment.isBlank() }
            if (snackbar.offerUndo(context.getString(answerStatus(answer)), undo, extra = write) && !mail.undoAnswer(answered)) note(undoLate)
        }
    }

    /** Done: into the archive. */
    fun archive(gone: List<MessageItem>, reset: () -> Unit = {}) = remove(gone, archived, FolderRole.ARCHIVE, mail::archive, reset)

    /** Snooze: into the snoozed folder, back on top of the inbox at [until], in epoch seconds. */
    fun snooze(gone: List<MessageItem>, until: Long, reset: () -> Unit = {}) =
        remove(gone, context.getString(R.string.inbox_snoozed, snoozeTime(context, until)), FolderRole.SNOOZED, { mail.snooze(it, until) }, reset)

    /** Into the spam folder. */
    fun spam(gone: List<MessageItem>, reset: () -> Unit = {}) = remove(gone, spammed, FolderRole.JUNK, mail::spam, reset)

    /** Into another folder of the account, named [title] in the toast. */
    fun moveToFolder(gone: List<MessageItem>, folder: FolderItem, title: String, reset: () -> Unit = {}) =
        remove(gone, context.getString(R.string.inbox_moved_to, title), null, { mail.moveToFolder(it, folder) }, reset, to = folder)

    /** Back into the inbox, out of the archive, trash or spam. */
    fun moveToInbox(gone: List<MessageItem>, reset: () -> Unit = {}) = remove(gone, movedBack, FolderRole.INBOX, mail::moveToInbox, reset)

    /** Marks the rows [read] or unread; they stay in the list either way. */
    fun setRead(rows: List<MessageItem>, read: Boolean, reset: () -> Unit = {}) {
        scope.launch {
            try {
                mail.markRead(rows, seen = read)
            } catch (e: CoreException) {
                fail(e)
                reset()
                return@launch
            }
            val marked = rows.map { it.id }.toSet()
            messages = messages.map {
                if (it.id in marked) it.copy(seen = read, threadUnread = if (read) 0u else 1u) else it
            }
            reset()
        }
    }

    /** Flags the rows, or takes their flags off; they stay in the list. */
    fun setFlag(rows: List<MessageItem>, flagged: Boolean) {
        scope.launch {
            try {
                mail.flag(rows, flagged)
            } catch (e: CoreException) {
                fail(e)
                return@launch
            }
            val marked = rows.map { it.id }.toSet()
            messages = messages.map { if (it.id in marked) it.copy(flagged = flagged) else it }
        }
    }

    /** Off the list while the sheet asks where to; back if it closes without a folder. */
    fun move(rows: List<MessageItem>, reset: () -> Unit = {}) {
        scope.launch {
            try {
                val targets = mail.moveTargets(rows)
                // One swiped before and still waiting comes back.
                moving?.reset?.invoke()
                moving = Moving(rows, targets, reset)
            } catch (e: CoreException) {
                fail(e)
                reset()
            }
        }
    }

    fun swiped(message: MessageItem, action: SwipeAction, reset: () -> Unit) = when (action) {
        SwipeAction.DONE -> archive(listOf(message), reset)
        SwipeAction.DELETE -> delete(listOf(message), reset)
        // Read if it is unread, unread if it is read.
        SwipeAction.READ -> setRead(listOf(message), message.threadUnread > 0u, reset)
        // Off the list while the sheet asks until when; back if it closes without a time.
        SwipeAction.SNOOZE -> { snoozing = Snoozing(listOf(message), reset) }
        SwipeAction.FLAG -> setFlag(listOf(message), !message.flagged)
        SwipeAction.SPAM -> spam(listOf(message), reset)
        SwipeAction.MOVE -> move(listOf(message), reset)
        SwipeAction.INBOX -> moveToInbox(listOf(message), reset)
    }

    /** The chosen messages, as the list shows them; acting on them ends the choosing. */
    fun choice(act: (List<MessageItem>) -> Unit) {
        val rows = messages.filter { it.id in chosen }
        chosen = emptySet()
        act(rows)
    }

    val again = accounts.find { it.id == signingIn }
    // The list and the message side by side on a wide screen. Turning the screen keeps the
    // message open: beside the list, or on its own screen.
    // A new message rises over the screen it is written from (NewMessage); a reply fills the screen.
    val newMessage = composing?.takeIf { it.inSheet }
    val screen = screenOf(composing?.takeUnless { it.inSheet }, open, wide, addingAccount, again, searching, draftsOpen, settingsPages)
    // Where back leads: the same screens with the top one gone.
    val behind: Screen? = when (screen) {
        Screen.Inbox -> null
        // All mail with a person picked there goes back to the search, without the slide.
        Screen.Search -> Screen.Inbox.takeUnless { personFromSearch }
        Screen.Drafts -> Screen.Inbox
        // Opened from the settings, they go back there.
        is Screen.AddAccount, is Screen.SignInAgain -> screenOf(null, null, wide, false, null, false, false, settingsPages)
        is Screen.SettingsPage -> screenOf(null, null, wide, false, null, false, false, settingsPages.dropLast(1))
        is Screen.Read -> screenOf(null, null, wide, addingAccount, again, searching, draftsOpen, settingsPages)
        is Screen.Write -> screenOf(null, open, wide, addingAccount, again, searching, draftsOpen, settingsPages)
    }

    fun closeSearch() {
        searching = false
        query = ""
        searchFilter = SearchFilterItem()
        person = null
        personFromSearch = false
    }

    fun back() {
        when (screen) {
            Screen.Inbox -> Unit
            Screen.Search -> if (personFromSearch) {
                person = null
                personFromSearch = false
            } else {
                closeSearch()
            }
            is Screen.AddAccount -> addingAccount = false
            is Screen.SignInAgain -> signingIn = null
            Screen.Drafts -> draftsOpen = false
            is Screen.SettingsPage -> settingsPages = settingsPages.dropLast(1)
            // Back reloads the list: the message now has a snippet.
            is Screen.Read -> {
                open = null
                scope.launch { load() }
            }
            is Screen.Write -> composing = null
        }
    }

    // The screens follow the back gesture: the one on top slides away under the finger.
    val screens = remember { SeekableTransitionState<Screen>(screen) }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(screen) {
        // The keyboard goes as the screen starts to leave, not once it is gone. A reply
        // and the search keep it: they type at once.
        if (screen !is Screen.Write && screen != Screen.Search) focusManager.clearFocus(force = true)
        screens.animateTo(screen)
    }
    val top by rememberUpdatedState(screen)
    // Under a new message, back is the message's.
    PredictiveBackHandler(enabled = behind != null && newMessage == null) { progress ->
        // Read as the gesture starts; a screen that opens meanwhile, say a reply, cancels it.
        val from = top
        val target = behind
        fun still() = target != null && top == from
        try {
            progress.collect { if (still() && target != null) screens.seekTo(Motion.follow(it.progress), target) }
            if (still()) back() else screens.animateTo(top)
        } catch (e: CancellationException) {
            // The gesture's own job is cancelled with it; the screen still has to slide back.
            withContext(NonCancellable) { screens.animateTo(top) }
            throw e
        }
    }

    /** Which groups of mailboxes are open, kept for next time. */
    fun keepGroups(next: Groups) {
        groups = next
        settings.groups = next
    }

    val openFolder = (mailbox as? Mailbox.Folder)?.let { box -> folders.find { it.id == box.id } }
    val mailboxesState = MailboxesState(accounts, folders, mailbox, drafts.size, peopleUnread, allBoxes, groups)
    val choices = remember(accounts, folders, peopleUnread) { accountChoices(accounts, folders, peopleUnread) }
    // The sheet's and the wide screen's mailboxes do the same; going somewhere closes the sheet.
    val accountsActions = AccountsActions(
        onDrafts = {
            accountsOpen = false
            draftsOpen = true
        },
        onMailbox = {
            accountsOpen = false
            mailbox = it
        },
        onAllBoxes = {
            allBoxes = it
            settings.allBoxes = it
        },
        onInAll = { account, inAll ->
            changeAccount { mail.setInAll(account, inAll) }
        },
        onOrder = { order ->
            accounts = order
            changeAccount { mail.setAccountOrder(order) }
        },
        onPin = { folder, pinned ->
            scope.launch {
                try {
                    mail.setPinned(folder, pinned)
                    loadFolders()
                    note(if (pinned) folderPinned else folderUnpinned)
                } catch (e: CoreException) {
                    fail(e)
                }
            }
        },
        onGroups = ::keepGroups,
        onSignIn = { account ->
            accountsOpen = false
            signingIn = account.id
        },
        onAccount = { account ->
            accountsOpen = false
            settingsPages = listOf(account.id)
        },
        onSettings = {
            accountsOpen = false
            settingsPages = listOf(SETTINGS)
        },
    )
    val settingsActions = SettingsActions(
        onAdd = { addingAccount = true },
        onInAll = accountsActions.onInAll,
        onNotify = { account, notify ->
            changeAccount { mail.setNotify(account, notify) }
        },
        onColor = { account, color ->
            changeAccount { mail.setAccountColor(account, color) }
        },
        onLabel = { account, label ->
            changeAccount(account) { mail.setAccountLabel(account, label) }
        },
        onSender = { account, name ->
            changeAccount(account) { mail.setSender(account, name) }
        },
        onSignature = {
            signature = it.trimEnd()
            changeAccount { mail.setSignature(it) }
        },
        onAccountSignature = { account, text ->
            changeAccount(account) { mail.setAccountSignature(account, text) }
        },
        onAlias = { account, email, name ->
            // A refused address goes back to its field; any other failure shows here.
            try {
                if (account.id !in removed) mail.saveAlias(account, email, name)
            } catch (e: CoreException) {
                if (e is CoreException.BadRecipients) throw e
                fail(e)
            }
        },
        onRemoveAlias = { account, email ->
            changeAccount(account) { mail.removeAlias(account, email) }
        },
        onSwipes = {
            swipes = it
            settings.swipes = it
        },
        onSignIn = { account -> signingIn = account.id },
        onKeepDays = { account, days ->
            changeAccount { mail.setKeepDays(account, days) }
        },
        onNewMail = { account, check ->
            changeAccount { mail.setNewMail(account, check) }
        },
        onRemove = { account ->
            removed += account.id
            // Back to the page it was opened from.
            settingsPages = settingsPages.dropLast(1)
            scope.launch {
                try {
                    mail.removeAccount(account)
                } catch (e: CoreException) {
                    fail(e)
                    return@launch
                }
                MailWorker.clearNotifications(context)
                // Gone also when the list cannot be read again.
                accounts = accounts.filterNot { it.id == account.id }
                folders = folders.filterNot { it.accountId == account.id }
                // Its folders, and with them the mailboxes together, may be gone.
                mailbox = Mail.INBOX
                loadAccounts()
                if (accounts.isEmpty()) {
                    keepSynced(emptySet())
                    onNoAccounts()
                } else {
                    load()
                }
            }
        },
        onWrite = { composing = Composing(authorDraft(context)) },
    )

    // Back from another mailbox leads to the inbox.
    BackHandler(enabled = screen == Screen.Inbox && mailbox != Mail.INBOX && !accountsOpen && newMessage == null) { mailbox = Mail.INBOX }

    fun closePane() {
        open = null
        // The list now has the message's snippet.
        scope.launch { load() }
    }
    // Before that, back closes the message beside the list.
    BackHandler(enabled = screen == Screen.Inbox && open != null && !accountsOpen && newMessage == null, onBack = ::closePane)
    BackHandler(enabled = screen == Screen.Search && personFromSearch && newMessage == null, onBack = ::back)

    /** A message on its own screen, or beside the list in a [pane]; done with it, it closes. */
    @Composable
    fun Reader(message: MessageItem, pane: Boolean) {
        // The next message in the list opens in its place, and the toast can undo it there;
        // after the last, or from search, back to the list.
        fun moveOn() {
            val at = messages.indexOfFirst { it.id == message.id }
            val next = if (searching || at < 0) null else messages.getOrNull(at + 1)
            open = next
            if (next == null) closeSearch()
        }
        MessageScreen(
            mail,
            message,
            onWrite = { composing = it },
            onKept = ::kept,
            onWriteTo = { compose(it) },
            onAllMail = {
                person = it
                personFromSearch = false
                searching = true
                open = null
            },
            onForward = { original ->
                write(original) { mail.forward(original, forwardLabels(context), longDate(context, original.date)) }
            },
            onDelete = {
                open = null
                closeSearch()
                delete(listOf(message))
            },
            onUnread = {
                open = null
                scope.launch {
                    try {
                        mail.markRead(listOf(message), seen = false)
                    } catch (e: CoreException) {
                        fail(e)
                    }
                }
            },
            onMoveToInbox = {
                open = null
                closeSearch()
                moveToInbox(listOf(message))
            }.takeIf { message.canMoveToInbox },
            onMove = { folder: FolderItem, title: String ->
                open = null
                closeSearch()
                moveToFolder(listOf(message), folder, title)
            }.takeIf { message.canMove },
            onSpam = {
                open = null
                closeSearch()
                spam(listOf(message))
            }.takeIf { message.canSpam },
            onBlock = {
                open = null
                closeSearch()
                block(message)
            }.takeIf { message.canSpam && message.fromEmail.isNotBlank() },
            onFlag = { flagged -> setFlag(listOf(message), flagged) },
            onDone = {
                moveOn()
                archive(listOf(message))
            }.takeIf { message.canArchive },
            onSnooze = {
                // The message stays open until a time is picked.
                snoozing = Snoozing(listOf(message)) {
                    open = null
                    closeSearch()
                }
            }.takeIf { message.canSnooze },
            onAnswer = { invitation, invite, reply, comment ->
                answer(invitation, invite, reply, comment) {
                    moveOn()
                    messages = messages.filterNot { it.id == message.id }
                }
            },
            onBack = if (pane) ::closePane else ::back,
            pane = pane,
            toasts = snackbar.takeUnless { pane },
            onGo = {
                open = null
                mailbox = it
            },
        )
    }

    val composer = @Composable { shown: Composing ->
        ComposeScreen(
            mail,
            shown,
            onCancel = { composing = null },
            onSent = ::sent,
            onKept = ::kept,
            onDiscard = { discarded(it, shown.original) },
        )
    }
    val colors = MaterialTheme.colorScheme
    // A sinking screen fades towards the deeper colour beneath, so it darkens.
    Box(Modifier.fillMaxSize().background(colors.deep)) {
        rememberTransition(screens, label = "screen").AnimatedContent(transitionSpec = { slide() }) { shown ->
            // A screen pushed in casts a shadow on the one beneath.
            val edge = if (shown.depth > 0 && shown !is Screen.Write) Modifier.sheetEdge(colors) else Modifier
            Box(Modifier.fillMaxSize().then(edge).background(colors.background)) {
                when (shown) {
                    is Screen.Write -> composer(shown.composing)
                    Screen.Drafts -> Middle(LIST_MAX, Modifier.fillMaxSize()) { DraftsScreen(mail, swipes, snackbar, onOpen = ::openDraft, onBack = ::back) }
                    is Screen.SettingsPage -> Middle(LIST_MAX, Modifier.fillMaxSize()) {
                        SettingsScreen(
                            mail,
                            shown.pages.last(),
                            accounts,
                            swipes,
                            signature,
                            settingsActions,
                            onOpen = { settingsPages = settingsPages + it },
                            onBack = ::back,
                        )
                    }
                    is Screen.Read -> Reader(shown.message, pane = false)
                    is Screen.AddAccount -> Middle(LIST_MAX, Modifier.fillMaxSize()) {
                        SignInScreen(
                            mail,
                            onSignedIn = {
                                addingAccount = false
                                // Its mail is all still to come in the mailboxes together.
                                keepSynced(everSynced.filterTo(mutableSetOf()) { it >= 0 })
                                scope.launch { sync() }
                                // Its page opens, for its name and when its mail comes.
                                scope.launch {
                                    loadAccounts()
                                    accounts.maxOfOrNull { it.id }?.let { settingsPages = settingsPages + it }
                                }
                            },
                            onCancel = ::back,
                        )
                    }
                    is Screen.SignInAgain -> Middle(LIST_MAX, Modifier.fillMaxSize()) {
                        SignInScreen(
                            mail,
                            onSignedIn = {
                                signingIn = null
                                scope.launch { sync() }
                            },
                            onCancel = ::back,
                            again = shown.account,
                        )
                    }
                    Screen.Search -> Middle(LIST_MAX, Modifier.fillMaxSize()) {
                        SearchScreen(
                            mail,
                            query,
                            person,
                            searchFilter,
                            accounts,
                            onQuery = { query = it },
                            onFilter = { searchFilter = it },
                            onPerson = {
                                person = it
                                personFromSearch = true
                            },
                            onOpen = {
                                // Kept here, as the wide screen closes the search at once.
                                val searched = query
                                if (searched.isNotBlank()) scope.launch { runCatching { mail.rememberSearch(searched) } }
                                open = it
                                // Beside the list, the message opens in the inbox's pane.
                                if (wide) closeSearch()
                            },
                            onBack = ::back,
                        )
                    }
                    Screen.Inbox -> Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
                        val reading = open.takeIf { wide }
                        // The mailboxes make room for the list as a message opens beside it.
                        AnimatedVisibility(
                            wide && reading == null,
                            enter = expandHorizontally(Motion.settle()) + fadeIn(Motion.calm(Motion.SMALL)),
                            exit = shrinkHorizontally(Motion.settle()) + fadeOut(Motion.calm(Motion.SMALL)),
                        ) {
                            Row {
                                Mailboxes(
                                    state = mailboxesState,
                                    actions = accountsActions,
                                    modifier = Modifier.width(MAILBOXES).fillMaxHeight(),
                                )
                                VerticalDivider(color = colors.outlineVariant)
                            }
                        }
                        Middle(
                            LIST_MAX,
                            // On a small phone on its side the message keeps the larger part.
                            if (reading != null) Modifier.fillMaxWidth(0.42f).widthIn(max = LIST_PANE).fillMaxHeight() else Modifier.weight(1f),
                        ) {
                            InboxList(
                                listState = listState,
                                syncing = syncing,
                                refreshing = pulled,
                                listLoaded = listLoaded,
                                checking = if (waiting) R.string.lake_loading_title to R.string.lake_loading_slow.takeIf { slow > 0 } else null,
                                checkedAt = checkedAt.takeIf { mailbox == Mail.INBOX },
                                status = when (val shown = error) {
                                    null -> null
                                    // Like Apple Mail, says which account it is when the others got through.
                                    R.string.error_network -> failing.takeIf { it.isNotEmpty() }
                                        ?.let { Status(R.string.status_offline_account, retry = true, account = it.joinToString()) }
                                        ?: Status(R.string.status_offline, retry = true)
                                    // A sync's own failures; another error is not one a new check mends.
                                    else -> Status(shown, retry = shown == R.string.error_server || shown == R.string.error_tls, account = failing.joinToString().ifEmpty { null })
                                } ?: when {
                                    syncing && slow == 2 && !waiting -> Status(R.string.status_background)
                                    pulled -> Status(if (slow > 0) R.string.status_slow else R.string.status_checking)
                                    upToDate -> Status(R.string.lake_checked_now)
                                    else -> null
                                },
                                onSync = {
                                    pulled = true
                                    // An account's inbox, as the unified one, with the inbox sync.
                                    scope.launch { sync(if (tabbed()) Mail.INBOX else mailbox) }
                                },
                                mailbox = mailbox,
                                tabbed = tabbed(),
                                scope = scopeAccounts(mailbox, openFolder, accounts),
                                title = mailboxTitle(mailbox, openFolder),
                                owner = mailboxOwner(mailbox, openFolder, accounts),
                                accounts = accounts,
                                unsent = if (mailbox == Mail.INBOX) unsent else emptyList(),
                                signedOut = if (mailbox == Mail.INBOX) accounts.filter { it.needsSignIn } else emptyList(),
                                onSignIn = { signingIn = it.id },
                                swipes = swipes,
                                swipeTip = swipeTip,
                                onSwipeTip = {
                                    swipeTip = false
                                    settings.swipeTipSeen = true
                                },
                                messages = messages,
                                tab = tab,
                                tabs = tabs,
                                others = others,
                                inboxEmpty = inboxEmpty,
                                error = error,
                                snackbar = snackbar,
                                onUnsent = { failed ->
                                    scope.launch {
                                        try {
                                            mail.undoSend(failed.id)?.let { composing = Composing(it) }
                                        } catch (e: CoreException) {
                                            fail(e)
                                        }
                                        counts()
                                    }
                                },
                                onOpen = {
                                    // The one left beside the list now has a snippet.
                                    if (open != null) scope.launch { load() }
                                    open = it
                                },
                                onSwipe = ::swiped,
                                onTab = { next ->
                                    // The next tab's rows are there at once, so its page comes in with them;
                                    // the saved list follows. The one left keeps its rows to leave with.
                                    others = others + (tab to messages)
                                    // The message beside the list stays with its tab.
                                    open = null
                                    others[next]?.let {
                                        messages = it
                                        preview = true
                                    }
                                    tab = next
                                    // In this frame, so the next tab's rows never show where the last one was scrolled to.
                                    listState.requestScrollToItem(0)
                                },
                                onAccounts = { accountsOpen = true },
                                choices = choices,
                                lift = lift,
                                onSearch = { searching = true },
                                onCompose = { compose() },
                                onGo = { mailbox = it },
                                onBack = { mailbox = Mail.INBOX }.takeIf { mailbox != Mail.INBOX },
                                empty = mailboxRole(mailbox, openFolder)?.emptyLabel()?.let { it to { empty() } },
                                chosen = chosen,
                                onChoose = { chosen = it },
                                onRead = { read -> choice { setRead(it, read) } },
                                onDelete = { choice { delete(it) } },
                                onDone = { choice { rows -> archive(rows.filter { it.canArchive }) } },
                                onSnooze = { choice { rows -> snoozing = Snoozing(rows.filter { it.canSnooze }) } },
                                onInbox = { choice { rows -> moveToInbox(rows.filter { it.canMoveToInbox }) } },
                                onSpam = { choice { rows -> spam(rows.filter { it.canSpam }) } },
                                onMove = { choice { rows -> move(rows) } },
                                onFlag = { flagged -> choice { setFlag(it, flagged) } },
                                wide = wide,
                                showing = reading?.id,
                            )
                        }
                        if (reading != null) {
                            VerticalDivider(color = colors.outlineVariant)
                            Box(Modifier.weight(1f).fillMaxHeight()) { key(reading.id) { Reader(reading, pane = true) } }
                        }
                    }
                }
                // A screen on its way out takes no more taps.
                if (transition.targetState != EnterExitState.Visible) Box(Modifier.matchParentSize().blockTouches())
            }
        }
        NewMessage(newMessage, onClose = { composing = null }, content = composer)
        AccountsSheet(
            visible = accountsOpen,
            lift = lift,
            state = mailboxesState,
            actions = accountsActions,
            onClose = { accountsOpen = false },
        )
        SnoozeSheet(
            visible = snoozing != null,
            onPick = { until ->
                snoozing?.let {
                    snoozing = null
                    it.then()
                    snooze(it.messages, until, it.reset)
                }
            },
            onClose = {
                snoozing?.reset?.invoke()
                snoozing = null
            },
        )
        Sheet(
            visible = moving != null,
            onClose = {
                moving?.reset?.invoke()
                moving = null
            },
        ) {
            rememberLast(moving)?.let { shown ->
                MoveTargets(shown.targets) { folder, title ->
                    // Once: the folders stay on the sheet while it goes down.
                    if (moving == null) return@MoveTargets
                    moving = null
                    moveToFolder(shown.messages, folder, title, shown.reset)
                }
            }
        }
    }
    crash?.let { report ->
        fun decided() {
            crash = null
            scope.launch(Dispatchers.IO) { Crashes.forget(context) }
        }
        // Dismissed by a stray tap, it asks again next time.
        AlertDialog(
            onDismissRequest = { crash = null },
            confirmButton = {
                TextButton(onClick = {
                    decided()
                    composing = Composing(authorDraft(context, report))
                }) { Text(stringResource(R.string.compose_new)) }
            },
            dismissButton = {
                TextButton(onClick = ::decided) { Text(stringResource(R.string.action_dont_send)) }
            },
            title = { Text(stringResource(R.string.crash_title)) },
            text = { Text(stringResource(R.string.crash_text)) },
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(Radius.dialog),
        )
    }
}

/** The screen on top: a message being written, then one being read, then the rest. */
private fun screenOf(
    composing: Composing?,
    open: MessageItem?,
    split: Boolean,
    addingAccount: Boolean,
    again: AccountItem?,
    searching: Boolean,
    drafts: Boolean,
    settings: List<Long>,
): Screen {
    val under = when {
        addingAccount -> Screen.AddAccount(settings.size)
        again != null -> Screen.SignInAgain(again, settings.size)
        searching -> Screen.Search
        drafts -> Screen.Drafts
        settings.isNotEmpty() -> Screen.SettingsPage(settings)
        else -> Screen.Inbox
    }
    // Beside the list, the message stays in the inbox's pane.
    return composing?.let { Screen.Write(it) } ?: open?.takeIf { !split }?.let { Screen.Read(it) } ?: under
}

/** Above every other screen, a step apart, so signing in fits between two pages. */
private fun settingsDepth(pages: Int) = 4 + 2 * pages

/** What fills the screen; a deeper screen slides over the one it came from. */
private sealed class Screen(val depth: Int) {
    data object Inbox : Screen(0)
    data object Search : Screen(1)
    // Over the settings [over] pages open, and under the one that follows.
    data class AddAccount(val over: Int) : Screen(settingsDepth(over) + 1)
    data class SignInAgain(val account: AccountItem, val over: Int) : Screen(settingsDepth(over) + 1)
    data object Drafts : Screen(1)
    /** The settings' [pages] open, the top one last; each one deeper. */
    data class SettingsPage(val pages: List<Long>) : Screen(settingsDepth(pages.size))
    data class Read(val message: MessageItem) : Screen(2)
    data class Write(val composing: Composing) : Screen(3)
}

/** How small a screen gets as it sinks under the next one. */
private const val SUNK = 0.97f

/**
 * A screen pushed in from the right like a sheet laid on top, as on iOS: the one under it drifts
 * left and sinks back, a little smaller and darker; a reply rises from the bottom. Back
 * plays it in reverse.
 */
@OptIn(ExperimentalAnimationApi::class)
private fun AnimatedContentTransitionScope<Screen>.slide(): ContentTransform {
    val forward = targetState.depth > initialState.depth
    val moving = if (forward) targetState else initialState
    val move = Motion.calm<IntOffset>(Motion.SCREEN)
    val fade = Motion.calm<Float>(Motion.SCREEN)
    val drift = { width: Int -> -width * 28 / 100 }
    return when {
        moving is Screen.Write && forward ->
            ContentTransform(slideInVertically(move) { it }, ExitTransition.KeepUntilTransitionsFinished, 1f, null)
        moving is Screen.Write ->
            ContentTransform(EnterTransition.None, slideOutVertically(move) { it }, -1f, null)
        forward ->
            ContentTransform(slideInHorizontally(move) { it }, slideOutHorizontally(move, drift) + fadeOut(fade, 0.6f) + scaleOut(fade, SUNK), 1f, null)
        else ->
            ContentTransform(slideInHorizontally(move, drift) + fadeIn(fade, 0.6f) + scaleIn(fade, SUNK), slideOutHorizontally(move) { it }, -1f, null)
    }
}

/**
 * The list under its large title, the compact title once it scrolls, and the dock with the
 * toast and errors above it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InboxList(
    listState: LazyListState,
    syncing: Boolean,
    refreshing: Boolean,
    listLoaded: Boolean,
    /** What an empty list waits for, title and text, while it does. */
    checking: Pair<Int, Int?>?,
    /** When the list was last checked, ms on the clock, said under an empty list's words. */
    checkedAt: Long?,
    /** What the line over the dock says. */
    status: Status?,
    /** A pull asks for a sync. */
    onSync: () -> Unit,
    mailbox: Mailbox,
    /** The unified inbox or an account's: the list has tabs. */
    tabbed: Boolean,
    /** Whose mail the list is, for the accounts button. */
    scope: List<AccountItem>,
    title: String,
    owner: String?,
    accounts: List<AccountItem>,
    unsent: List<UnsentItem>,
    /** Accounts whose server refused the login, each with a card to sign in again. */
    signedOut: List<AccountItem>,
    onSignIn: (AccountItem) -> Unit,
    swipes: Swipes,
    swipeTip: Boolean,
    onSwipeTip: () -> Unit,
    messages: List<MessageItem>,
    tab: Category,
    tabs: List<InboxTab>,
    /** The first rows of the other tabs, shown as their pages glide past. */
    others: Map<Category, List<MessageItem>>,
    inboxEmpty: Boolean,
    error: Int?,
    snackbar: SnackbarHostState,
    onUnsent: (UnsentItem) -> Unit,
    onOpen: (MessageItem) -> Unit,
    onSwipe: (MessageItem, SwipeAction, reset: () -> Unit) -> Unit,
    onTab: (Category) -> Unit,
    onAccounts: () -> Unit,
    /** What the held accounts button offers: each account's inbox and all inboxes. */
    choices: List<AccountChoice>,
    /** Raises the accounts sheet as a finger drags the dock up. */
    lift: Lift,
    onSearch: () -> Unit,
    onCompose: () -> Unit,
    onGo: (Mailbox) -> Unit,
    /** Back to the inbox from another mailbox; null in the inbox. */
    onBack: (() -> Unit)?,
    empty: Pair<Int, () -> Unit>?,
    /** Messages chosen to act on together; acting on them ends the choosing. */
    chosen: Set<Long>,
    onChoose: (Set<Long>) -> Unit,
    onRead: (read: Boolean) -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit,
    onSnooze: () -> Unit,
    onInbox: () -> Unit,
    onSpam: () -> Unit,
    onMove: () -> Unit,
    onFlag: (flagged: Boolean) -> Unit,
    /** Beside the mailboxes: the dock is one row. */
    wide: Boolean = false,
    /** The message open beside the list, which leaves the dock only the tabs where there are tabs. */
    showing: Long? = null,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    // Only what the list still shows: a sync may take a chosen message away.
    val picked = messages.filter { it.id in chosen }
    val choosing = picked.isNotEmpty()
    val mode by animateFloatAsState(if (choosing) 1f else 0f, Motion.settle(), label = "choosing")
    var more by remember { mutableStateOf(false) }
    // The bar's filled button: Done where mail is not filed yet, else back to the inbox.
    val done = picked.count { it.canArchive }
    val back = picked.filter { it.canMoveToInbox }
    // Out of spam, back to the inbox says Not spam.
    val notSpam = back.isNotEmpty() && back.all { it.spam }
    val main = when {
        done > 0 -> ChoiceMain(stringResource(R.string.action_done_count, done), R.drawable.ic_done, onDone)
        back.isNotEmpty() -> ChoiceMain(
            stringResource(if (notSpam) R.string.action_not_spam_count else R.string.action_inbox_count, back.size),
            R.drawable.ic_inbox,
            onInbox,
        )
        else -> null
    }
    BackHandler(enabled = choosing) { onChoose(emptySet()) }
    // The gestures outlive a composition; they read the list as it is now.
    val rowsNow by rememberUpdatedState(messages)
    val chosenNow by rememberUpdatedState(chosen)
    val chooseNow by rememberUpdatedState(onChoose)
    val shownTitle = if (choosing) stringResource(R.string.select_count, picked.size) else title
    // While choosing, Cancel takes the place of Back.
    val cancel = remember(choosing) { if (choosing) ({ chooseNow(emptySet()) }) else null }
    var dockHeight by remember { mutableStateOf(0.dp) }
    // What the dock and the compact title float over, seen through their glass.
    val haze = rememberHazeState()
    // With nothing in any tab there is one lake under them all, which stays put as they change.
    val allEmpty = tabbed && inboxEmpty
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // The compact title shows once the large one has scrolled under the status bar.
    // Half way through the title, under the back arrow's 4 + 44 + 2 dp.
    val titleGone = with(density) { 62.dp.roundToPx() }
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > titleGone } }
    // Scrolling down, the tabs step aside for the mail, as on iOS; scrolling up, near the top or on
    // another tab they are back. Near the end they stay as they are.
    val tabsScroll = remember(listState, density) { TabsAway(with(density) { 8.dp.toPx() }, listState) }
    LaunchedEffect(tab, mailbox) { tabsScroll.reset() }
    LaunchedEffect(scrolled) { if (!scrolled) tabsScroll.reset() }
    val away = animateFloatAsState(if (tabsScroll.away && scrolled && !wide) 1f else 0f, Motion.calm(Motion.SMALL), label = "tabs away")
    val glideScope = rememberCoroutineScope()
    val lake = messages.isEmpty() && (!syncing || listLoaded) && error == null
    val pullState = rememberPullToRefreshState()
    // Where a finger is on the list: an empty list's water follows it.
    val finger = remember { Finger() }
    // Only a pull's own check shows the spinner: Try again says so on the status line alone.
    var pulling by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) { if (!refreshing) pulling = false }
    // Where the title ends on screen, or null once it has scrolled away.
    val underTitle = {
        val info = listState.layoutInfo
        info.visibleItemsInfo.firstOrNull { it.key == "title" }?.let { (it.offset + it.size - info.viewportStartOffset).toFloat() }
    }
    // Where the tabs are between two of them, in tabs: the thumb and the list follow it.
    val glide = remember { Animatable(0f) }
    val page = Category.entries.indexOf(tab)
    // The page just left, which keeps going from where it was let go: from the row at the top.
    var leaving by remember { mutableStateOf<Leaving?>(null) }
    // The tab the thumb counts from. It changes in the same moment as the glide, so the thumb
    // never sees one without the other, while the tab itself changes at once.
    var thumbTab by remember { mutableIntStateOf(page) }
    LaunchedEffect(tab) { if (!glide.isRunning) thumbTab = page }
    // Where the thumb is, in tabs from the first: it moves on without a jump as a tab is picked,
    // so every page reads where it is from it.
    val thumb = { thumbTab + glide.value }
    val pick: (Category, Float, Float) -> Unit = { next, from, velocity ->
        val info = listState.layoutInfo
        leaving = info.visibleItemsInfo.firstOrNull { it.key is Long }?.let { row ->
            val skip = messages.indexOfFirst { it.id == row.key }.coerceAtLeast(0)
            Leaving(tab, messages.drop(skip).take(PAGE_ROWS), (row.offset - info.viewportStartOffset).toFloat())
        }
        onTab(next)
        glideScope.launch {
            glide.snapTo(from)
            thumbTab = Category.entries.indexOf(next)
            glide.animateTo(0f, thumbSpring(velocity), velocity)
        }
    }
    // The row a finger holds, which draws its neighbours along, and where the last swiped row was.
    val rowPull = remember { Pull() }
    // Where each message's row is in the glide, shared by the pages and the list.
    val afloats = remember { Afloats() }
    LaunchedEffect(Unit) { snapshotFlow { glide.isRunning }.collect { if (!it) afloats.forget() } }
    var closedAt by remember(tab, mailbox) { mutableIntStateOf(Int.MAX_VALUE) }
    // Once the rows have closed up, later moves are not held back by it.
    LaunchedEffect(closedAt) {
        delay(CLOSING_MS)
        closedAt = Int.MAX_VALUE
    }
    // How many messages are scrolled past, so the rows on screen pour in from the top one down.
    val leading = 1 + signedOut.size + unsent.size + (if (swipeTip && messages.isNotEmpty()) 1 else 0) + (if (lake) 1 else 0)
    val firstRow by remember(leading) { derivedStateOf { (listState.firstVisibleItemIndex - leading).coerceAtLeast(0) } }
    // The list leaves to the side the thumb moves away from, and the next one comes in from the other.
    val slide = Modifier.glided { thumb() - page }
    // Read as it is drawn: the lake left behind as the tab changes is gone in that frame.
    val tabNow = rememberUpdatedState(tab)
    // How much of the list's lake shows as the tabs glide: all of it between empty tabs, where
    // only the words change, and less and less toward a tab with mail on the way to the thumb.
    val lakeWater = {
        val at = thumb() - page
        val passed = Category.entries.filterIndexed { i, _ -> i != page && (i - page) * at > 0f && abs(i - page) < abs(at) + 1f }
        if (passed.any { others[it].orEmpty().isNotEmpty() }) glidedAlpha(at) else 1f
    }
    val mini by animateFloatAsState(if (scrolled) 1f else 0f, Motion.calm(Motion.SMALL), label = "title")
    // On a wide screen search and a new message are always beside the title, so the dock is only the tabs.
    val titleActions: (@Composable RowScope.(size: Dp) -> Unit)? = if (wide && !choosing) {
        { size ->
            SearchTile(onSearch, size)
            ComposeTile(onCompose, size)
        }
    } else {
        null
    }
    val short = LocalRoom.current.short
    val heroActions: (@Composable RowScope.() -> Unit)? = titleActions?.let { actions -> { actions(this, if (short) 40.dp else 48.dp) } }
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
        // The list and the pages beside it, which show blurred through the glass over them.
        Box(Modifier.fillMaxSize().hazeSource(haze).nestedScroll(tabsScroll)) {
            // The other tabs' pages, under the list: the one left goes on from where the finger let it
            // go, and the next shows under the finger before it is picked.
            if (tabbed && !allEmpty) {
                Category.entries.forEachIndexed { at, category ->
                    if (category == tab) return@forEachIndexed
                    val from = leaving?.takeIf { it.tab == category }
                    key(category) {
                        Page(
                            at = at,
                            afloats = afloats,
                            rows = from?.rows ?: others[category].orEmpty(),
                            words = emptyTitle(inbox = true, allEmpty = false, category),
                            checkedAt = checkedAt,
                            water = !lake,
                            thumb = thumb,
                            top = { from?.top ?: underTitle() ?: with(density) { (top + 48.dp).toPx() } },
                            onGone = { if (leaving?.tab == category) leaving = null },
                        )
                    }
                }
            }
            // The system's own pull, as in Gmail: its spinner shows while the check runs.
            PullToRefreshBox(
                isRefreshing = refreshing && pulling,
                onRefresh = {
                    if (!refreshing) {
                        pulling = true
                        onSync()
                    }
                },
                modifier = Modifier.fillMaxSize().then(if (lake) Modifier.tracks(finger) else Modifier),
                state = pullState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullState,
                        isRefreshing = refreshing && pulling,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = top),
                        containerColor = colors.surfaceContainerHigh,
                        color = colors.onSurfaceVariant,
                    )
                },
            ) {
                LazyColumn(
                    Modifier
                        .fillMaxSize()
                        .chooseRows(
                            listState,
                            rows = { rowsNow.map { it.id } },
                            chosen = { chosenNow.filterTo(LinkedHashSet()) { id -> rowsNow.any { it.id == id } } },
                            onChoose = { chooseNow(it) },
                            onHold = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                        ),
                    state = listState,
                    contentPadding = PaddingValues(top = top, bottom = dockHeight + 16.dp),
                    // Android's stretch overscroll records into an offscreen RenderNode that flickers under hazeSource.
                    overscrollEffect = null,
                ) {
                    item(key = "title") { Hero(shownTitle, owner, onBack, heroActions, onCancel = cancel) }
                    items(signedOut, key = { "signed-out-${it.id}" }) { account ->
                        Afloat(thumb, page, depth = { 0 }, modifier = rowMove()) { SignedOutRow(account, onClick = { onSignIn(account) }) }
                    }
                    items(unsent, key = { "unsent-${it.id}" }) { failed ->
                        Afloat(thumb, page, depth = { 0 }, modifier = rowMove()) { UnsentRow(failed, onClick = { onUnsent(failed) }) }
                    }
                    if (swipeTip && messages.isNotEmpty()) {
                        item(key = "tip") { Afloat(thumb, page, depth = { 0 }, modifier = rowMove()) { SwipeTip(swipes, lift = !wide, onDismiss = onSwipeTip) } }
                    }
                    if (lake) {
                        item(key = "empty") {
                            // New mail covers the lake rather than cutting it off; another tab's page
                            // takes it over in the frame the tab changes, so it is not there twice.
                            // One lake for every empty tab: only the words go with the tabs. Toward a
                            // tab with mail the water goes with them too, as that tab's page will.
                            val shownTab = tab
                            val fade = Modifier.graphicsLayer { if (tabNow.value != shownTab) alpha = 0f }
                            Box(Modifier.animateItem(fadeInSpec = null, placementSpec = null, fadeOutSpec = Motion.calm(Motion.SMALL)).then(fade)) {
                                key(mailbox) {
                                    StillNote(
                                        stringResource(emptyTitle(tabbed, allEmpty, tab)),
                                        grey = !tabbed,
                                        checking = checking?.let { (head, line) -> stringResource(head) to line?.let { stringResource(it) } },
                                        checkedAt = checkedAt,
                                        refreshing = refreshing,
                                        finger = finger,
                                        pulled = { pullState.distanceFraction },
                                        glide = thumb,
                                        water = lakeWater,
                                        wordsModifier = if (allEmpty) Modifier else slide,
                                    )
                                }
                            }
                        }
                    }
                    itemsIndexed(messages, key = { _, it -> it.id }) { index, message ->
                        // Rows below one that left close up after it, each a little later than the one above.
                        val behind = if (index >= closedAt) index - closedAt + 1 else 0
                        Afloat(
                            thumb,
                            page,
                            afloats = afloats,
                            id = message.id,
                            depth = { (index - firstRow).coerceIn(0, 8) },
                            modifier = rowMove(Motion.behind(behind.coerceAtMost(6), Motion.CLOSE, IntOffset.VisibilityThreshold)),
                            pull = rowPull,
                            index = index,
                        ) {
                            if (index > 0) HorizontalDivider(Modifier.padding(start = Gap.row), color = colors.outlineVariant)
                            SwipeRow(
                                swipes.on(message),
                                enabled = !choosing,
                                applies = { it.appliesTo(message) },
                                label = { it.label(message) },
                                onSwipe = { action, reset ->
                                    // Read and Flag leave the row where it is: nothing below has a gap to close.
                                    if (!action.stays) closedAt = index
                                    onSwipe(message, action, reset)
                                },
                                onPull = { rowPull.hold(message.id, index, it) },
                            ) {
                                MessageRow(
                                    message,
                                    choosing = mode,
                                    chosen = message.id in chosen,
                                    showing = message.id == showing,
                                    onClick = {
                                        when {
                                            !choosing -> onOpen(message)
                                            message.id in chosen -> onChoose(chosen - message.id)
                                            else -> onChoose(chosen + message.id)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
        // The compact title, over the list once it scrolls.
        if (mini > 0f) {
            Box(
                Modifier
                    .fillMaxWidth()
                    // The blur fades through its own alpha; a layer around it would not fade it.
                    .frosted(haze, colors) { mini }
                    .graphicsLayer { alpha = mini }
                    .padding(top = top)
                    .height(if (short) 44.dp else 48.dp)
                    .hairline(colors.outlineVariant, top = false),
                contentAlignment = Alignment.Center,
            ) {
                Text(shownTitle, style = Type.Row, fontWeight = Weight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Lead(onBack, cancel, Modifier.align(Alignment.CenterStart))
                titleActions?.let { actions ->
                    Row(Modifier.align(Alignment.CenterEnd).padding(end = Gap.bar), horizontalArrangement = Arrangement.spacedBy(Gap.inBar)) { actions(this, 36.dp) }
                }
            }
        }
        // Under the dock the list fades into the page, so no cut-off words show between its pieces.
        if (dockHeight > 0.dp) {
            val fade = remember(colors.background) { Brush.verticalGradient(0f to Color.Transparent, 0.45f to colors.background.copy(alpha = 0.9f)) }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(dockHeight + 24.dp)
                    .background(fade),
            )
        }
        Column(Modifier.align(Alignment.BottomCenter)) { BarText { CompositionLocalProvider(LocalGlass provides haze) {
            // Low on the screen, in reach of the thumb that swiped: in the dock in place of search,
            // as on iOS, or where the dock has no search, floating over it on the same glass.
            val toastInDock = !wide && mode < 0.5f
            if (!toastInDock) Toast(snackbar, onGo = onGo, modifier = Modifier.padding(bottom = 8.dp))
            // Quiet words over the dock, centred, with nothing around them. It opens and closes as
            // it fades, so what is above it moves instead of jumping.
            Reveal(status) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = Gap.bar).heightIn(min = 34.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val text = when {
                        it.text == R.string.status_offline_account -> stringResource(it.text, it.account.orEmpty())
                        it.account != null -> stringResource(R.string.status_account_failed, it.account, stringResource(it.text))
                        else -> stringResource(it.text)
                    }
                    Text(
                        text,
                        color = colors.onSurfaceVariant,
                        style = Type.Caption,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f, fill = false).padding(vertical = 8.dp),
                    )
                    if (it.retry) TextButton(onClick = onSync) { Text(stringResource(R.string.status_try_again)) }
                }
            }
            Dock(
                modifier = Modifier.onSizeChanged { dockHeight = with(density) { it.height.toDp() } },
                tab = tab,
                // With every tab empty there is nothing to switch to: one lake, no tabs.
                tabs = tabs.takeIf { tabbed && !allEmpty },
                glide = glide,
                thumb = thumb,
                accounts = scope,
                onTab = pick,
                onAccounts = onAccounts,
                choices = choices,
                mailbox = mailbox,
                onChoose = onGo,
                lift = lift,
                onSearch = onSearch,
                onCompose = onCompose,
                toast = snackbar.takeIf { toastInDock },
                onGo = onGo,
                empty = empty.takeIf { messages.isNotEmpty() && !choosing },
                choosing = mode,
                tabsAway = { away.value },
                choiceBar = {
                    ChoiceBar(
                        // Over the list it floats on glass, a pill as search is, which it takes the place of.
                        Modifier.glass(haze, colors, CircleShape),
                        main = main,
                        unread = picked.any { it.threadUnread > 0u },
                        forever = picked.isNotEmpty() && picked.none { it.canTrash },
                        onRead = { onRead(picked.any { it.threadUnread > 0u }) },
                        onDelete = onDelete,
                        onMore = { more = true },
                    )
                },
                wide = wide,
            )
        } } }
        // The rarer ways to choose, in a sheet like every menu.
        Sheet(visible = more, onClose = { more = false }) {
            @Composable
            fun act(icon: Int, label: String, onClick: () -> Unit) = SheetAction(icon, label, colors.onSurface) {
                more = false
                onClick()
            }
            act(R.drawable.ic_done, stringResource(R.string.action_select_all)) { onChoose(chosen + messages.map { it.id }) }
            // What the bar has no room for, where it applies to the chosen.
            if (done > 0 && back.isNotEmpty()) {
                act(R.drawable.ic_inbox, stringResource(if (notSpam) R.string.action_not_spam else R.string.action_move_to_inbox), onInbox)
            }
            if (picked.any { it.canSnooze }) act(R.drawable.ic_snooze, stringResource(R.string.action_snooze), onSnooze)
            // Folders of one account only.
            if (picked.all { it.canMove } && picked.distinctBy { it.accountId }.size == 1) {
                act(R.drawable.ic_folder, stringResource(R.string.action_move_to_folder), onMove)
            }
            if (picked.any { it.canSpam }) act(R.drawable.ic_spam, stringResource(R.string.action_spam), onSpam)
            val flag = picked.any { !it.flagged }
            act(R.drawable.ic_flag, stringResource(if (flag) R.string.action_flag else R.string.action_unflag)) { onFlag(flag) }
            // When they are all from one sender, the rest of that sender's mail.
            picked.distinctBy { it.fromEmail }.singleOrNull()?.let { one ->
                act(R.drawable.ic_inbox, stringResource(R.string.action_all_from, one.sender)) {
                    onChoose(chosen + messages.filter { it.fromEmail == one.fromEmail }.map { it.id })
                }
            }
        }
    }
}

/** The mailbox's name: ours for a role, the server's for [folder], an account's own. */
@Composable
private fun mailboxTitle(mailbox: Mailbox, folder: FolderItem?): String = when (mailbox) {
    is Mailbox.Unified -> mailbox.role.title("")
    is Mailbox.Folder -> folder?.title().orEmpty()
    Mailbox.Unread -> stringResource(R.string.folder_unread)
    Mailbox.Files -> stringResource(R.string.folder_files)
}

/** What the mailbox holds: its role, or [folder]'s. */
private fun mailboxRole(mailbox: Mailbox, folder: FolderItem?): FolderRole? = when (mailbox) {
    is Mailbox.Unified -> mailbox.role
    is Mailbox.Folder -> folder?.role
    Mailbox.Unread, Mailbox.Files -> null
}

/** Whose mail it is, when there are several accounts: all of theirs, or [folder]'s account's. */
@Composable
private fun mailboxOwner(mailbox: Mailbox, folder: FolderItem?, accounts: List<AccountItem>): String? {
    if (accounts.size < 2) return null
    return when (mailbox) {
        is Mailbox.Folder -> accounts.find { it.id == folder?.accountId }?.name
        else -> stringResource(R.string.inbox_all_accounts)
    }
}

/** Whose mail the mailbox is: [folder]'s account, the accounts in the unified inbox, or all. */
private fun scopeAccounts(mailbox: Mailbox, folder: FolderItem?, accounts: List<AccountItem>): List<AccountItem> = when {
    mailbox is Mailbox.Folder -> accounts.filter { it.id == folder?.accountId }.ifEmpty { accounts }
    mailbox == Mail.INBOX -> accounts.filter { it.inAll }
    else -> accounts
}

/** The large title at the top of the list, where it does not need the thumb. */
@Composable
internal fun Hero(
    title: String,
    subtitle: String?,
    onBack: (() -> Unit)?,
    actions: (@Composable RowScope.() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
) {
    if (LocalRoom.current.short) {
        // On its side the arrow goes beside the title, and the title is smaller: the height is for the mail.
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp, end = Gap.bar).heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Lead(onBack, onCancel)
            Column(Modifier.weight(1f).padding(start = if (onBack == null && onCancel == null) Gap.screen else 4.dp, end = 8.dp)) {
                Text(title, style = Type.Title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = Type.Caption)
            }
            actions?.let { Row(horizontalArrangement = Arrangement.spacedBy(Gap.inBar), content = it) }
        }
        return
    }
    Column {
        // The arrow's row is there even without it, so every title sits at the same height.
        Row(Modifier.fillMaxWidth().padding(top = 4.dp, end = Gap.bar).height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            Lead(onBack, onCancel)
            Spacer(Modifier.weight(1f))
            actions?.let { Row(horizontalArrangement = Arrangement.spacedBy(Gap.inBar), content = it) }
        }
        Column(Modifier.padding(start = Gap.screen, end = Gap.screen, top = 2.dp, bottom = 14.dp)) {
            LargeTitle(title)
            if (subtitle != null) {
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = Type.Caption,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

/** Whether the list was last scrolled down, by [step] px since it turned: the tabs step aside then. Near the end it stays as it is. */
private class TabsAway(private val step: Float, private val list: LazyListState) : NestedScrollConnection {
    var away by mutableStateOf(false)
        private set

    // How far the list has gone one way since it last turned.
    private var run = 0f

    fun reset() {
        away = false
        run = 0f
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        val dy = consumed.y
        if (dy == 0f || !list.canScrollForward) return Offset.Zero
        run = if (run * dy < 0f) dy else run + dy
        if (run < -step) away = true else if (run > step) away = false
        return Offset.Zero
    }
}

/** Top left: Cancel while choosing, else the way back, if there is one. */
@Composable
private fun Lead(onBack: (() -> Unit)?, onCancel: (() -> Unit)?, modifier: Modifier = Modifier) {
    when {
        // The words line up with the title under them, past the button's own padding.
        onCancel != null -> TextButton(onCancel, modifier.padding(start = Gap.screen - 12.dp)) {
            Text(stringResource(R.string.action_cancel), style = Type.Row, fontWeight = Weight.Medium)
        }
        onBack != null -> BackArrow(onBack, modifier)
    }
}

/**
 * Everything the thumb needs, along the bottom: the inbox's tabs (null elsewhere), then the
 * accounts button, search and a new message. On a [wide] screen the mailboxes are beside the
 * list and search and a new message beside the title, so the dock is only the tabs, or the
 * button that empties the folder, or nothing: the short height is for the mail.
 */
@Composable
private fun Dock(
    modifier: Modifier,
    tab: Category,
    tabs: List<InboxTab>?,
    glide: Animatable<Float, AnimationVector1D>,
    /** Where the tabs' thumb is, in tabs from the first. */
    thumb: () -> Float,
    accounts: List<AccountItem>,
    onTab: (Category, from: Float, velocity: Float) -> Unit,
    onAccounts: () -> Unit,
    /** What the held accounts button offers, and where it goes. */
    choices: List<AccountChoice>,
    mailbox: Mailbox,
    onChoose: (Mailbox) -> Unit,
    lift: Lift,
    onSearch: () -> Unit,
    onCompose: () -> Unit,
    /** The toasts, shown in place of search; null where they float over the dock instead. */
    toast: SnackbarHostState?,
    onGo: (Mailbox) -> Unit,
    empty: Pair<Int, () -> Unit>?,
    /** From 0 to 1 as choosing begins: [choiceBar] takes the place of search. */
    choosing: Float,
    /** From 0 to 1 as the tabs step aside while the list scrolls down; read as they are drawn. */
    tabsAway: () -> Float,
    choiceBar: @Composable () -> Unit,
    wide: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val rise = with(LocalDensity.current) { 16.dp.toPx() }
    // On its side the dock is as low as its controls allow.
    val short = LocalRoom.current.short
    // Search and a new message are beside the title: without tabs nothing is left for a row.
    if (wide && tabs == null && empty == null && choosing == 0f) {
        Spacer(modifier.fillMaxWidth().navigationBarsPadding())
        return
    }
    val open by rememberUpdatedState(onAccounts)
    // Dragged up, the dock raises the accounts sheet; tabs slide sideways and buttons take taps,
    // so the first few pixels tell them apart. Not over the bar of the system's own gestures.
    val raise = Modifier.draggable(
        rememberDraggableState { delta ->
            if (lift.risen == null && delta < 0f) {
                lift.start()
                open()
            }
            lift.drag(delta)
        },
        Orientation.Vertical,
        enabled = !wide && choosing == 0f,
        onDragStopped = { velocity -> lift.stop(velocity) },
    )
    Column(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .then(raise)
            .padding(top = if (short) 6.dp else Gap.barTop, bottom = if (short) 6.dp else Gap.barBottom),
        verticalArrangement = Arrangement.spacedBy(Gap.inBar),
    ) {
        if (!wide) {
            tabs?.let {
                // They fade and settle a little; their room stays, so the list never jumps. Once gone
                // they are not placed: nothing can touch or read them, and a drag there raises the accounts.
                val gone by remember { derivedStateOf { tabsAway() >= 1f } }
                Box(
                    Modifier
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) { if (!gone) placeable.place(0, 0) }
                        }
                        .graphicsLayer {
                            val away = tabsAway()
                            alpha = 1f - away
                            translationY = rise * 0.5f * away
                            scaleX = 1f - 0.04f * away
                            scaleY = scaleX
                        }
                        // Skipping placement leaves unplaced children in Compose's semantics tree.
                        .then(if (gone) Modifier.clearAndSetSemantics {} else Modifier),
                ) { Tabs(tab, it, glide, thumb, onTab) }
            }
            empty?.let { (label, onClick) -> EmptyButton(stringResource(label), onClick) }
        }
        // Search and the choice bar are the same height, so the dock keeps it as they change.
        Box(Modifier.heightIn(min = Bar.controlHeight()), contentAlignment = Alignment.Center) {
            if (choosing < 1f) {
                // The same edge as the tabs above, so the accounts button lines up with them.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = 1f - choosing
                            translationY = rise * choosing
                        }
                        .then(if (choosing > 0.5f) Modifier.blockTouches() else Modifier)
                        .padding(horizontal = Gap.bar),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (wide) {
                        val fill = Modifier.weight(1f)
                        when {
                            tabs != null -> Tabs(tab, tabs, glide, thumb, onTab, fill)
                            empty != null -> EmptyButton(stringResource(empty.first), empty.second, fill)
                            else -> Spacer(fill)
                        }
                    } else {
                        val shown = toast?.let { shownToast(it) }
                        AccountsButton(accounts, onAccounts, choices, mailbox, onChoose)
                        Spacer(Modifier.width(Gap.inBar))
                        // For a moment after a move the toast takes the place of search, as Undo Send
                        // in Apple's Mail; the buttons either side stay. Kept while it fades out,
                        // so it leaves with its words.
                        val last = rememberLast(shown)
                        Crossfade(shown != null, Modifier.weight(1f), Motion.calm(Motion.SMALL), label = "search or toast") { toasting ->
                            if (toasting && last != null) {
                                ToastPill(last, onGo, Modifier.fillMaxWidth())
                            } else {
                                Pill(stringResource(R.string.search_prompt), onSearch, Modifier.fillMaxWidth(), icon = R.drawable.ic_search)
                            }
                        }
                        Spacer(Modifier.width(Gap.inBar))
                        ComposeTile(onCompose)
                    }
                }
            }
            if (choosing > 0f) {
                Box(
                    Modifier
                        .graphicsLayer {
                            alpha = choosing
                            translationY = rise * (1f - choosing)
                        }
                        .then(if (choosing < 0.5f) Modifier.blockTouches() else Modifier),
                ) { choiceBar() }
            }
        }
    }
}

/** Empties the open trash or spam for good, where the inbox has its tabs. */
@Composable
private fun EmptyButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth().padding(horizontal = Gap.bar)) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .height(40.dp)
            .glass(LocalGlass.current, colors, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = colors.error, style = Type.Text, fontWeight = Weight.Medium)
    }
}

/** What the button that empties a folder says; only the trash and spam can be emptied. */
private fun FolderRole.emptyLabel(): Int? = when (this) {
    FolderRole.TRASH -> R.string.action_empty_trash
    FolderRole.JUNK -> R.string.action_empty_junk
    else -> null
}

/** Search as a button of its own, beside the tabs or the title. */
@Composable
private fun SearchTile(onClick: () -> Unit, size: Dp = Bar.controlHeight()) {
    IconTile(R.drawable.ic_search, stringResource(R.string.search_prompt), onClick, background = MaterialTheme.colorScheme.surfaceVariant, size = size)
}

/** A new message, in the accent. */
@Composable
private fun ComposeTile(onClick: () -> Unit, size: Dp = Bar.controlHeight()) {
    val colors = MaterialTheme.colorScheme
    IconTile(R.drawable.ic_compose, stringResource(R.string.compose_new), onClick, background = colors.accent, tint = colors.onAccent, shape = CircleShape, size = size)
}

/**
 * The accounts' colours, overlapping; opens the accounts. Held, it offers [choices] in a menu
 * over it: the finger still down picks the line it lifts on, or, lifted on the button, leaves the
 * menu open for a tap.
 */
@Composable
private fun AccountsButton(accounts: List<AccountItem>, onClick: () -> Unit, choices: List<AccountChoice>, mailbox: Mailbox, onChoose: (Mailbox) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.accounts_title)
    val haptics = LocalHapticFeedback.current
    var open by remember { mutableStateOf(false) }
    var hot by remember { mutableStateOf<Int?>(null) }
    // Screen bounds of each line, to find the one under the finger, and the button, which the finger is read in.
    val lines = remember { mutableMapOf<Int, Rect>() }
    val button = remember { object { var at: LayoutCoordinates? = null } }
    val choose by rememberUpdatedState(onChoose)
    val offered by rememberUpdatedState(choices)
    fun close() {
        open = false
        hot = null
        lines.clear()
    }
    fun pick(box: Mailbox) {
        close()
        choose(box)
    }
    Box(
        Modifier
            .size(Bar.controlHeight())
            .onGloballyPositioned { button.at = it }
            .glass(LocalGlass.current, colors, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    do {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!open) continue
                        val at = button.at?.takeIf { it.isAttached }?.localToScreen(change.position)
                        val under = at?.let { p -> lines.entries.firstOrNull { it.value.contains(p) }?.key }
                        if (under != hot) {
                            if (under != null) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            hot = under
                        }
                        if (!change.pressed) hot?.let { offered.getOrNull(it) }?.let { pick(it.mailbox) }
                    } while (change.pressed)
                }
            }
            .holdable(
                haptics,
                onClick = onClick,
                onLongClick = { open = true }.takeIf { choices.isNotEmpty() },
                onClickLabel = label,
                onLongClickLabel = stringResource(R.string.accounts_choose),
            )
            .semantics {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        val one = accounts.singleOrNull()
        if (one != null) {
            AccountInitial(one.name, one.tint, 24.dp)
        } else {
            // Up to four colours; the sheet lists the rest.
            val shown = accounts.take(4)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    shown.take(2).forEach { AccountDot(it.tint) }
                }
                if (shown.size > 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        shown.drop(2).forEach { AccountDot(it.tint) }
                    }
                }
            }
        }
        if (open) {
            // The menu's own edge [Gap.inBar] over the button; its window is wider by the shadow's room.
            val gap = with(LocalDensity.current) { (Gap.inBar - MENU_SHADOW).roundToPx() }
            val shadow = with(LocalDensity.current) { MENU_SHADOW.roundToPx() }
            Popup(popupPositionProvider = OverButton(gap, shadow), onDismissRequest = ::close, properties = PopupProperties(focusable = true)) {
                AccountsMenu(choices, mailbox, hot, onPlaced = { i, rect -> lines[i] = rect }, onPick = ::pick)
            }
        }
    }
}

/** Over the button, from its leading edge, less [shadow] so the menu's own edge lines up with it. */
private class OverButton(private val gap: Int, private val shadow: Int) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = if (layoutDirection == LayoutDirection.Ltr) anchorBounds.left - shadow else anchorBounds.right - popupContentSize.width + shadow
        return IntOffset(x.coerceIn(0, maxOf(0, windowSize.width - popupContentSize.width)), maxOf(0, anchorBounds.top - gap - popupContentSize.height))
    }
}

/**
 * The inbox tabs as one segmented control, each with its unread count. The thumb follows a
 * finger dragged across them and settles on the nearest tab, or the next one on a flick; a tap
 * glides it there. [onPick] gets the tab, where the thumb is from it and how fast it goes, in tabs.
 */
@Composable
private fun Tabs(
    tab: Category,
    tabs: List<InboxTab>,
    glide: Animatable<Float, AnimationVector1D>,
    thumbAt: () -> Float,
    onPick: (Category, from: Float, velocity: Float) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth().padding(horizontal = Gap.bar),
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val index = Category.entries.indexOf(tab)
    val last = Category.entries.size - 1
    val thumbNow by rememberUpdatedState(thumbAt)
    // The thumb's two edges ride springs of their own: the front one leads and the back one is
    // held back as if by water, so the thumb draws out while it moves and gathers as it stops.
    val leftEdge = remember { Animatable(index.toFloat()) }
    val rightEdge = remember { Animatable(index.toFloat()) }
    LaunchedEffect(Unit) {
        // An edge leads when the thumb moves its way.
        launch { leftEdge.follow({ to -> edgeSpring(lead = to < leftEdge.value) }) { thumbNow() } }
        rightEdge.follow({ to -> edgeSpring(lead = to > rightEdge.value) }) { thumbNow() }
    }
    var pressed by remember { mutableStateOf(false) }
    val press by animateFloatAsState(if (pressed) 1f else 0f, Motion.settle(), label = "press")
    BoxWithConstraints(
        modifier
            .glass(LocalGlass.current, colors, CircleShape)
            .whilePressed { pressed = it }
            .padding(Gap.inPill),
    ) {
        val count = Category.entries.size
        val gap = 2.dp
        val width = (maxWidth - gap * (count - 1)) / count
        val step = width + gap
        // How long the thumb is drawn out between its edges.
        val long: Density.() -> Float = { width.toPx() + abs(rightEdge.value - leftEdge.value) * step.toPx() }
        Box(
            Modifier
                .layout { measurable, _ ->
                    val from = min(leftEdge.value, rightEdge.value)
                    val placeable = measurable.measure(Constraints.fixed(long().roundToInt(), 34.dp.roundToPx()))
                    layout(placeable.width, placeable.height) { placeable.placeRelative((from * step.toPx()).roundToInt(), 0) }
                }
                .graphicsLayer {
                    // It keeps its area, so it thins as it draws out; under a finger it dips a little.
                    scaleX = 1f - 0.03f * press
                    scaleY = sqrt(width.toPx() / long()) * (1f - 0.06f * press)
                }
                .lifted(colors, CircleShape)
                .background(colors.raised, CircleShape),
        )
        Row(
            Modifier
                .selectableGroup()
                .pointerInput(index, step) {
                    val stepPx = step.toPx()
                    val velocity = VelocityTracker()
                    var at = 0f
                    detectHorizontalDragGestures(
                        onDragStart = {
                            velocity.resetTracking()
                            at = glide.value
                        },
                        onDragEnd = {
                            val flick = velocity.calculateVelocity().x / stepPx
                            val pos = index + at
                            // Where the thumb would coast to decides the tab, so a flick carries on.
                            val coast = exponentialDecay<Float>().calculateTargetValue(pos, flick).roundToInt()
                            val target = coast.coerceIn(0, last)
                            // Flung past the first or last tab, the edge takes the speed.
                            val speed = if (coast == target) flick else 0f
                            if (target == index) {
                                scope.launch { glide.animateTo(0f, thumbSpring(speed), speed) }
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPick(Category.entries[target], pos - target, speed)
                            }
                        },
                        onDragCancel = { scope.launch { glide.animateTo(0f, Motion.settle()) } },
                    ) { change, dx ->
                        change.consume()
                        velocity.addPointerInputChange(change)
                        // A little past the first and last tab, then no further.
                        at = (at + dx / stepPx).coerceIn(-index - 0.15f, last - index + 0.15f)
                        scope.launch { glide.snapTo(at) }
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            // Every tab shows at once; the counts come when the core has them.
            Category.entries.forEachIndexed { at, category ->
                val on = category == tab
                val unread = tabs.find { it.category == category }?.unread ?: 0u
                // The label darkens as the thumb comes over it, not all at once; read while drawing,
                // so the glide does not recompose the tabs on every frame.
                val label = ColorProducer { lerp(colors.onSurfaceVariant, colors.onSurface, (1f - abs(at - thumbAt())).coerceIn(0f, 1f)) }
                // A count that changes gives a small nudge, as a float does when something touches it.
                // Not when the counts first come in from the core.
                val nudge = remember { Animatable(0f) }
                val known = tabs.any { it.category == category }
                var counted by remember { mutableStateOf<UInt?>(null) }
                LaunchedEffect(unread, known) {
                    if (!known) return@LaunchedEffect
                    val before = counted
                    counted = unread
                    if (before != null && before != unread) nudge.animateTo(0f, Motion.nudge(), initialVelocity = 9f)
                }
                // The name comes first: the count shows only when both fit, as on iOS.
                NameAndCount(
                    Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(CircleShape)
                        .selectable(selected = on, role = Role.Tab, onClick = { if (!on) onPick(category, (index - at).toFloat(), 0f) }),
                ) {
                    BasicText(
                        stringResource(category.label()),
                        color = label,
                        style = Type.Text.copy(fontWeight = if (on) Weight.SemiBold else Weight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (unread > 0u) {
                        Text(
                            unread.toString(),
                            color = colors.primary,
                            style = Type.Badge,
                            fontWeight = Weight.Bold,
                            modifier = Modifier.padding(start = 6.dp).graphicsLayer {
                                scaleX = 1f + 0.18f * nudge.value
                                scaleY = scaleX
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * A tab's name, then its count after a small gap, centred together. When the whole name and the
 * count do not fit, the count steps aside and the name takes the width.
 */
@Composable
private fun NameAndCount(modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val name = measurables[0]
        val count = measurables.getOrNull(1)?.measure(loose)
        val fits = count != null && name.maxIntrinsicWidth(loose.maxHeight) + count.width <= loose.maxWidth
        val shownCount = count.takeIf { fits }
        val namePlaced = name.measure(loose.copy(maxWidth = loose.maxWidth - (shownCount?.width ?: 0)))
        val width = namePlaced.width + (shownCount?.width ?: 0)
        layout(constraints.maxWidth, constraints.maxHeight) {
            val x = (constraints.maxWidth - width) / 2
            namePlaced.place(x, (constraints.maxHeight - namePlaced.height) / 2)
            shownCount?.place(x + namePlaced.width, (constraints.maxHeight - shownCount.height) / 2)
        }
    }
}

private fun Category.label(): Int = when (this) {
    Category.PEOPLE -> R.string.tab_people
    Category.NOTIFICATIONS -> R.string.tab_notifications
    Category.NEWSLETTERS -> R.string.tab_newsletters
}

/** An account whose server refused the login, calm as nothing is lost; a tap signs in again. */
@Composable
private fun SignedOutRow(account: AccountItem, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    NoticeRow(
        stringResource(R.string.inbox_signed_out, account.name),
        stringResource(R.string.inbox_signed_out_text),
        colors.primary,
        colors.surfaceContainer,
        onClick,
    )
}

/** A message the server refused; a tap opens it to fix. */
@Composable
private fun UnsentRow(unsent: UnsentItem, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    NoticeRow(
        stringResource(R.string.inbox_not_sent),
        unsent.subject.ifBlank { stringResource(R.string.inbox_no_subject) },
        colors.error,
        colors.error.copy(alpha = 0.1f),
        onClick,
    )
}

/** A card over the list that asks for a tap: a [title] in [tint] over one line of [text]. */
@Composable
private fun NoticeRow(title: String, text: String, tint: Color, background: Color, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Gap.card, vertical = 4.dp)
            .clip(RoundedCornerShape(Radius.tile))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = Gap.inCard, vertical = 12.dp),
    ) {
        Text(title, color = tint, style = Type.Subject, fontWeight = Weight.SemiBold)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = Type.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** The account's colour, from the core. */
val AccountMark.tint: Color
    get() = rgb(color)

val AccountItem.tint: Color
    get() = rgb(color)

fun rgb(color: UInt) = Color(0xFF000000 or color.toLong())

/**
 * A row of a list. Unread shows as a blue dot and bold text; with several accounts, the
 * account's name by the time, after a small dot of its colour, marks it. While [choosing]
 * (0 to 1 as it begins), the row moves over for its mark, filled when [chosen].
 */
@Composable
internal fun MessageRow(message: MessageItem, onClick: () -> Unit, choosing: Float = 0f, chosen: Boolean = false, showing: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val account = message.account
    val unread = message.threadUnread > 0u
    // The dot goes out quickly and in place: read is the most frequent change there is.
    val dot by animateFloatAsState(if (unread) 1f else 0f, Motion.calm(Motion.QUICK), label = "dot")
    val tint by animateColorAsState(
        when {
            chosen -> colors.accent.copy(alpha = 0.08f)
            // Open beside the list.
            showing -> colors.surfaceVariant
            else -> Color.Transparent
        },
        Motion.calm(Motion.QUICK),
        label = "chosen",
    )
    Box(Modifier.fillMaxWidth().background(tint)) {
        if (choosing > 0f) {
            // On the sender's line, where the text began.
            val line = with(LocalDensity.current) { Type.Row.lineHeight.toDp() }
            ChoiceMark(chosen, choosing, Modifier.padding(start = Gap.row, top = Gap.rowY + (line - MARK) / 2))
        }
        // The dot and the bold text are not heard: TalkBack says it in words, as VoiceOver does.
        val unreadWord = stringResource(R.string.inbox_row_unread)
        MessageLine(
            message,
            unread,
            // The mark stands where the dot hung, and the bold text still says unread.
            dot * (1f - choosing),
            account,
            MARK_ROOM * choosing,
            Modifier.semantics { if (unread) stateDescription = unreadWord }.clickable(onClick = onClick),
        )
    }
}

@Composable
private fun MessageLine(message: MessageItem, unread: Boolean, dot: Float, account: AccountMark?, shift: Dp, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val unreadDot = remember(colors) { colors.window(colors.accent) }
    // The left edge holds only the unread dot; the account's colour sits by its name.
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = Gap.row + shift, end = Gap.screen, top = Gap.rowY, bottom = Gap.rowY),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // The sender and count take what is left, so the time always ends at the edge.
                Row(Modifier.weight(1f).padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        message.participants(),
                        style = Type.Row,
                        fontWeight = if (unread) Weight.Bold else Weight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            // The unread dot hangs in the middle of the margin before the text, on
                            // whole pixels so its edge stays crisp.
                            .drawBehind {
                                if (dot > 0f) {
                                    val by = (Gap.row / 2).toPx()
                                    val x = (if (layoutDirection == LayoutDirection.Ltr) -by else size.width + by).roundToInt().toFloat()
                                    windowDot(unreadDot, 3.5.dp.toPx() * (0.4f + 0.6f * dot), Offset(x, (size.height / 2).roundToInt().toFloat()), dot)
                                }
                            },
                    )
                    if (message.threadCount > 1u) {
                        Text(
                            message.threadCount.toString(),
                            color = colors.onSurfaceVariant,
                            style = Type.Badge,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
                account?.let { AccountTag(it) }
                Text(
                    // Not out yet: once the server has it, its date shows.
                    if (message.sending) stringResource(R.string.inbox_sending) else shortDate(LocalContext.current, message.date),
                    color = if (unread) colors.onSurface else colors.onSurfaceVariant,
                    style = Type.Caption,
                )
            }
            Text(
                message.subjectText(),
                style = Type.Subject,
                fontWeight = if (unread) Weight.Medium else Weight.Regular,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val snippet = message.invite?.let { inviteLine(it) } ?: message.snippet
            if (snippet.isNotBlank()) {
                Text(
                    snippet,
                    color = colors.onSurfaceVariant,
                    style = Type.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (message.attachments.isNotEmpty()) AttachmentChips(message.attachments)
        }
    }
}

/** A row's account, when there are several: a dot of its colour and its short name, before the time. */
@Composable
internal fun AccountTag(account: AccountMark) {
    AccountDot(account.tint, size = 6.dp)
    Text(
        account.name,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = Type.Label,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = 70.dp).padding(start = 5.dp, end = 8.dp),
    )
}

/** The name from the contacts, else the mail's, else the address. */
val MessageItem.sender: String
    get() = contactName ?: fromName?.takeIf { it.isNotBlank() } ?: fromEmail

/** The sender as the mail names them, for quotes: a contact's name is the user's own. */
val MessageItem.mailSender: String
    get() = fromName?.takeIf { it.isNotBlank() } ?: fromEmail

/**
 * Who wrote in a conversation, "Anna, me, Boris"; for one person, their whole name. Mail only
 * the user wrote says who it is to instead: "To Anna Petrova", "To Anna and Boris".
 */
@Composable
fun MessageItem.participants(): String {
    if (to.isNotEmpty()) return stringResource(R.string.message_to_line, joinNames(to))
    if (senders.size < 2) return sender
    val me = stringResource(R.string.message_me)
    return senders.joinToString(", ") { if (it.me) me else it.first }
}

/** "Anna", "Anna and Oleg", "Anna, Oleg and Maria". */
@Composable
fun joinNames(names: List<String>): String =
    if (names.size < 2) names.joinToString() else stringResource(R.string.message_and, names.dropLast(1).joinToString(", "), names.last())


@Composable
fun MessageItem.subjectText(): String = subject.ifBlank { stringResource(R.string.inbox_no_subject) }

/** Time for today, otherwise the date; the year only when it is not this year. */
fun shortDate(context: Context, seconds: Long): String =
    formatDate(context, seconds, if (DateUtils.isToday(seconds * 1000)) time(context) else day(seconds))

/** The date and time, as a message header shows them. */
fun longDate(context: Context, seconds: Long): String = formatDate(context, seconds, day(seconds) + time(context))

/** When snoozed mail comes back: the time today, the weekday and time within a week, else the date and time. */
fun snoozeTime(context: Context, seconds: Long): String {
    val zone = ZoneId.systemDefault()
    val days = ChronoUnit.DAYS.between(LocalDate.now(zone), Instant.ofEpochSecond(seconds).atZone(zone).toLocalDate())
    val skeleton = when {
        days == 0L -> time(context)
        days < 7 -> "EEE" + time(context)
        else -> day(seconds) + time(context)
    }
    return formatDate(context, seconds, skeleton)
}

/**
 * [seconds] by an ICU skeleton, in the language the app shows: with a per-app language that is
 * not the system's, DateUtils would still name months in the system's. On the phone's clock,
 * or in [zone].
 */
internal fun formatDate(context: Context, seconds: Long, skeleton: String, zone: TimeZone? = null): String =
    DateFormat.getInstanceForSkeleton(skeleton, context.resources.configuration.locales[0])
        .apply { zone?.let { timeZone = it } }
        .format(Date(seconds * 1000))

/** Day and short month, and the year when it is not this one. */
private fun day(seconds: Long): String {
    val zone = ZoneId.systemDefault()
    val thisYear = Instant.ofEpochSecond(seconds).atZone(zone).year == LocalDate.now(zone).year
    return if (thisYear) "MMMd" else "yMMMd"
}

/** Hours and minutes, on the clock the user chose. */
internal fun time(context: Context): String = if (android.text.format.DateFormat.is24HourFormat(context)) "Hm" else "hm"

/** A released thumb: a little give after a fling, since the finger threw it; flat otherwise. */
private fun thumbSpring(velocity: Float): SpringSpec<Float> = if (abs(velocity) > FLING) Motion.fling() else Motion.settle()

/** Tabs a second past which a released thumb was flung. */
private const val FLING = 2f

/** A tab thumb's edge: the front one leads, quicker than the finger's spring; the back one follows through the water. */
private fun edgeSpring(lead: Boolean): SpringSpec<Float> = if (lead) EDGE_LEADS else EDGE_FOLLOWS

private val EDGE_LEADS = spring<Float>(dampingRatio = 1f, stiffness = 1540f)
private val EDGE_FOLLOWS = spring<Float>(dampingRatio = 1f, stiffness = 315f)

/** The least a pulled refresh lasts, so its spinner is seen. */
private const val PULLED_MS = 1100L

/** How long rows below one that left are held back as they close up; then moves are even again. */
private const val CLOSING_MS = 2000L

/**
 * A row afloat on the tab [page]. It follows the tabs' [thumb] on a spring of its own, softer the
 * further [depth] it is down the screen, so a tab's list pours in from the top; and, given a
 * [pull], it is drawn a little way after the row a finger holds. A message's row, by its [id],
 * comes in where [afloats] last drew a row of it.
 */
@Composable
private fun Afloat(
    thumb: () -> Float,
    page: Int,
    depth: () -> Int,
    modifier: Modifier,
    afloats: Afloats? = null,
    id: Long = 0,
    pull: Pull? = null,
    index: Int = 0,
    content: @Composable () -> Unit,
) {
    val along = remember { Animatable(thumb().let { afloats?.from(id, it) ?: it }) }
    val drawn = remember { Animatable(0f) }
    val depthNow by rememberUpdatedState(depth)
    val thumbNow by rememberUpdatedState(thumb)
    LaunchedEffect(Unit) { along.follow({ Motion.behind(depthNow(), Motion.POUR) }) { thumbNow() } }
    if (pull != null) LaunchedEffect(pull, index) { drawn.follow({ DRIFT }, rest = 0.5f) { pull.near(index) } }
    Column(modifier.glided { along.value.also { afloats?.drawn(id, it) } - page }.graphicsLayer { translationX = drawn.value }) { content() }
}

/**
 * The page of the tab [at], under the list while the thumb is near: its first [rows], or its
 * [words] once it is empty with when the inbox was [checkedAt] under them, over still [water]
 * where the list has none of its own to share.
 */
@Composable
private fun Page(
    at: Int,
    afloats: Afloats,
    rows: List<MessageItem>,
    words: Int,
    checkedAt: Long?,
    water: Boolean,
    thumb: () -> Float,
    top: () -> Float,
    onGone: () -> Unit,
) {
    val thumbNow by rememberUpdatedState(thumb)
    // Read as it is drawn, so the page just left takes over from the list's rows in the same frame.
    val near by remember(at) { derivedStateOf { nearPage(at, thumbNow()) } }
    // Rows further down follow later, so the page stays a little after the thumb has gone.
    var lingering by remember { mutableStateOf(false) }
    LaunchedEffect(at) {
        snapshotFlow { near }.collectLatest { now ->
            if (now) {
                lingering = true
            } else {
                delay(PAGE_LINGER_MS)
                lingering = false
                onGone()
            }
        }
    }
    if (!near && !lingering) return
    Column(Modifier.fillMaxWidth().offset { IntOffset(0, top().roundToInt()) }) {
        if (rows.isEmpty()) {
            // The water stays where it is and only shows; the words go with the page.
            StillNote(
                stringResource(words),
                checkedAt = checkedAt,
                water = { if (water) glidedAlpha(thumb() - at) else 0f },
                wordsModifier = Modifier.glided { thumb() - at },
            )
        } else {
            val colors = MaterialTheme.colorScheme
            rows.forEachIndexed { index, message ->
                key(message.id) {
                    Afloat(thumb, at, depth = { index.coerceAtMost(8) }, modifier = Modifier, afloats = afloats, id = message.id) {
                        if (index > 0) HorizontalDivider(Modifier.padding(start = Gap.row), color = colors.outlineVariant)
                        MessageRow(message, onClick = {})
                    }
                }
            }
        }
    }
}

/**
 * Where each message's row was last drawn in the tabs' glide. A row that passes from a tab's
 * page into the list as its tab is picked, or from the list to the page left, is a new row on
 * screen: it goes on from where the old one was rather than starting at the thumb. Forgotten
 * once the tabs are still, when every row is in its place.
 */
@Stable
private class Afloats {
    private val drawn = mutableMapOf<Long, Float>()

    fun from(id: Long, thumb: Float): Float = drawn[id] ?: thumb

    fun drawn(id: Long, at: Float) {
        drawn[id] = at
    }

    fun forget() = drawn.clear()
}

/**
 * A line over the dock: what the app is doing, or what went wrong, and whether a new check may
 * help; with [account], what went wrong for those accounts alone.
 */
private data class Status(val text: Int, val retry: Boolean = false, val account: String? = null)

/** A page as it was left: its [tab], the rows from the top one on screen, and where that one was. */
private class Leaving(val tab: Category, val rows: List<MessageItem>, val top: Float)

/** What an empty list says: an empty folder, the whole inbox or its first tab done, or another tab done. */
private fun emptyTitle(inbox: Boolean, allEmpty: Boolean, tab: Category): Int =
    if (inbox && (allEmpty || tab == Category.PEOPLE)) R.string.inbox_zero_title else R.string.tab_empty_title

/** Whether the page of the tab [at] shows with the tabs' [thumb] where it is. */
private fun nearPage(at: Int, thumb: Float) = abs(at - thumb) < 0.99f

/** How long a page stays after the thumb has left it, while its lower rows catch up. */
private const val PAGE_LINGER_MS = 1200L

/** How a row's neighbours drift after it, as through water. */
private val DRIFT = Motion.drift<Float>()

/** Something on a tab's page, [at] tabs from its place: it leaves to the side the thumb moves away from and fades. */
private fun Modifier.glided(at: () -> Float): Modifier = graphicsLayer {
    translationX = -at() * size.width * 0.35f
    alpha = glidedAlpha(at())
}

/** How much of a list shows [at] a glide: it is gone before the tabs are halfway. */
private fun glidedAlpha(at: Float) = 1f - (abs(at) * 1.2f).coerceAtMost(1f)

/** Each time the phone's network reaches the internet again; not for how it is now. */
private fun backOnline(context: Context): Flow<Unit> = callbackFlow {
    val connectivity = context.getSystemService(ConnectivityManager::class.java)
    // How it is now, so the first report of the same is not taken for a return.
    send(connectivity.getNetworkCapabilities(connectivity.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true)
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            trySend(capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
        }

        override fun onLost(network: Network) {
            trySend(false)
        }
    }
    connectivity.registerDefaultNetworkCallback(callback)
    awaitClose { connectivity.unregisterNetworkCallback(callback) }
}.distinctUntilChanged().drop(1).filter { it }.map {}
