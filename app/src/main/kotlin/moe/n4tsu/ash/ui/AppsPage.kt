package moe.n4tsu.ash.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import moe.n4tsu.ash.*
import moe.n4tsu.ash.R
import moe.n4tsu.ash.Job
import droidmony.*
import droidmony.State
import kotlinx.coroutines.*

@Composable fun AppsPage(d: Device, back: () -> Unit) { val l = LocalLive.current; val c = LocalContext.current; val scope = rememberCoroutineScope(); val up = l.answers(d.id); var apps by remember { mutableStateOf<List<Installer.App>?>(null) }; var wrong by remember { mutableStateOf("") }; var again by remember { mutableIntStateOf(0) }; var find by remember { mutableStateOf("") }; var all by remember { mutableStateOf(false) }
    val done = Installer.jobs.count { it.device == d.id && it.done }; var say by remember { mutableStateOf<String?>(null) }; var gone by remember { mutableStateOf<String?>(null) }; val bar = remember { SnackbarHostState() }
    LaunchedEffect(up, again, done) { if (up) { val r = withContext(Dispatchers.IO) { Installer.apps(c, d.id) }; apps = r.first; wrong = r.second } else apps = null }; LaunchedEffect(say) { say?.let { bar.showSnackbar(it); say = null } }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { if (it.isNotEmpty()) Installer.hap(c, d.id, it, l.say, resign = !d.conf.on(Settings.KEEP_SIG)) }
    val pickCa = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) scope.launch { say = try { val dn = withContext(Dispatchers.IO) { Installer.importCa(c, uri) }; l.t(R.string.ca_imported_restart, dn.take(80)) } catch (e: Exception) { e.message ?: "$e" } } }
    gone?.let { b -> Sure(t(R.string.uninstall), b, t(R.string.uninstall_apps), true, { gone = null }) { scope.launch { say = withContext(Dispatchers.IO) { Installer.uninstall(c, d.id, b) }.lines().lastOrNull(); again++ } } }
    Page(t(R.string.apps), back, d.name, actions = { if (up) IconButton({ apps = null; again++ }, shapes = IconButtonDefaults.shapes()) { Sign(R.drawable.ic_refresh, t(R.string.refresh)) } }, bottom = { SnackbarHost(bar, Modifier.navigationBarsPadding()) },
        fab = { if (up) ExtendedFloatingActionButton({ Text(t(R.string.install_hap_apps)) }, { Sign(R.drawable.ic_upload_file, t(R.string.install_hap_apps)) }, { pick.launch(arrayOf("*/*")) }) }) { p -> Column(p) {
        for (j in Installer.jobs.filter { it.device == d.id }) key(System.identityHashCode(j)) { JobCard(j) }
        Group {
            switch(R.drawable.ic_key, t(R.string.keep_original_signature), t(R.string.keep_original_signature_note), d.conf.on(Settings.KEEP_SIG)) { l.set(d.id, Settings.KEEP_SIG, if (it) "1" else "0") }
            tap(R.drawable.ic_lock, t(R.string.import_trusted_ca), t(R.string.import_trusted_ca_note)) { pickCa.launch(arrayOf("*/*")) }
        }
        val a = apps
        if (!up) Nothing(R.drawable.ic_apps, t(R.string.harmonyos_is_not_running), t(R.string.its_own_bundle_manager_installs)) { val power = rememberPower(); Button({ power.start(d.id) }, shapes = ButtonDefaults.shapes()) { Text(t(R.string.start)) } }
        else if (a == null) Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) { Busy(36.dp) } else if (a.isEmpty()) Nothing(R.drawable.ic_error, t(R.string.no_list), wrong)
        else { OutlinedTextField(find, { find = it }, Modifier.fillMaxWidth(), placeholder = { Text(t(R.string.search)) }, leadingIcon = { Sign(R.drawable.ic_search) }, singleLine = true, shape = MaterialTheme.shapes.extraLarge)
            val system = { b: String -> b.startsWith("com.ohos.") || b.startsWith("com.huawei.") || b.startsWith("ohos.") }; Choice(listOf(false to t(R.string.added), true to t(R.string.all)), all) { all = it }
            val s = a.filter { (all || !system(it.bundle)) && it.bundle.contains(find.trim(), true) }
            if (s.isEmpty()) Text(t(R.string.none), Modifier.padding(8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Group { for (x in s) row { sh -> SegmentedListItem({ scope.launch { val r = withContext(Dispatchers.IO) { Installer.open(c, d.id, x.bundle) }; if ("successfully" in r) l.show(d.id) else say = r.take(200) } }, sh, colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceBright), leadingContent = { Sign(R.drawable.ic_apps) }, trailingContent = { IconButton({ gone = x.bundle }, shapes = IconButtonDefaults.shapes()) { Sign(R.drawable.ic_delete, t(R.string.uninstall_apps)) } }) { Text(x.bundle) } } } }
        Text(t(R.string.packages_without_a_signature_work), Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.height(72.dp))
    } } }
