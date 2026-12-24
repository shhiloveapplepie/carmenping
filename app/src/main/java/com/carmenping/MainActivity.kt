package com.carmenping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carmenping.nativecore.NativeBridge

private val Ink = Color(0xFF090A0D)
private val Panel = Color(0xFF14171D)
private val PanelRaised = Color(0xFF1C2028)
private val Muted = Color(0xFF9298A5)
private val Paper = Color(0xFFF4F0E9)
private val Coral = Color(0xFFFF765F)
private val Teal = Color(0xFF83C9C1)

private data class PreviewTitle(
    val name: String,
    val meta: String,
    val colors: List<Color>,
    val tag: String
)

private val previewTitles = listOf(
    PreviewTitle("Dune: Part Two", "SCI-FI  •  2024", listOf(Color(0xFFB86B3C), Color(0xFF382B35)), "FEATURED"),
    PreviewTitle("Interstellar", "SCI-FI  •  2014", listOf(Color(0xFF526C83), Color(0xFF171E2D)), "TIMELESS"),
    PreviewTitle("The Batman", "CRIME  •  2022", listOf(Color(0xFF813F43), Color(0xFF19151C)), "DARK & MOODY"),
    PreviewTitle("Arrival", "DRAMA  •  2016", listOf(Color(0xFF7C8D8A), Color(0xFF26333A)), "THOUGHTFUL"),
    PreviewTitle("Blade Runner 2049", "SCI-FI  •  2017", listOf(Color(0xFFB76D4D), Color(0xFF302B40)), "ATMOSPHERIC"),
    PreviewTitle("The Bear", "SERIES  •  2022", listOf(Color(0xFFB58C57), Color(0xFF34302A)), "SERIES")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 10, 13)
        window.navigationBarColor = android.graphics.Color.rgb(9, 10, 13)
        window.decorView.systemUiVisibility = 0

        val coreStatus = runCatching { NativeBridge.nativeCoreVersion() }
            .getOrElse { "Rust core unavailable" }

        setContent { CarmenpingApp(coreStatus) }
    }
}

@Composable
private fun CarmenpingApp(coreStatus: String) {
    var tab by rememberSaveable { mutableStateOf("Home") }
    var selectedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val savedTitles = remember { mutableStateListOf<String>() }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Coral,
            onPrimary = Ink,
            onBackground = Paper,
            onSurface = Paper,
            secondary = Teal
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                AnimatedVisibility(
                    visible = selectedTitle == null,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(100))
                ) {
                    TopBar()
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = selectedTitle ?: tab,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 14 }) togetherWith
                                (fadeOut(tween(150)) + slideOutHorizontally(tween(180)) { -it / 20 })
                        },
                        label = "page-transition"
                    ) { destination ->
                        if (selectedTitle != null) {
                            DetailScreen(
                                title = previewTitles.firstOrNull { it.name == selectedTitle },
                                onBack = { selectedTitle = null },
                                isSaved = selectedTitle?.let { it in savedTitles } == true,
                                onSave = {
                                    val name = selectedTitle ?: return@DetailScreen
                                    if (name in savedTitles) savedTitles.remove(name) else savedTitles.add(name)
                                }
                            )
                        } else {
                            when (destination) {
                                "Search" -> SearchScreen(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    onOpen = { selectedTitle = it }
                                )
                                "Watchlist" -> WatchlistScreen(
                                    saved = savedTitles.toList(),
                                    onOpen = { selectedTitle = it },
                                    onExplore = { tab = "Search" }
                                )
                                "Settings" -> SettingsScreen(coreStatus)
                                else -> HomeScreen(
                                    onOpen = { selectedTitle = it },
                                    onExplore = { tab = "Search" },
                                    saved = savedTitles.toList()
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = selectedTitle == null,
                    enter = slideInVertically(tween(220)) { it } + fadeIn(tween(180)),
                    exit = slideOutVertically(tween(150)) { it } + fadeOut(tween(120))
                ) {
                    BottomBar(current = tab, onSelect = { tab = it })
                }
            }
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 20.dp, top = 16.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("carmen", color = Paper, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                Text("ping", color = Coral, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            }
            Text("YOUR PERSONAL CINEMA", color = Muted, fontSize = 8.sp, letterSpacing = 2.1.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(PanelRaised)
                .border(1.dp, Color.White.copy(alpha = 0.07f), CircleShape)
                .size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("✦", color = Coral, fontSize = 18.sp)
        }
    }
}

@Composable
private fun HomeScreen(
    onOpen: (String) -> Unit,
    onExplore: () -> Unit,
    saved: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 22.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("GOOD EVENING", color = Coral, fontSize = 10.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Bold)
            Text("Stories that stay\nwith you.", color = Paper, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.1).sp)
            Text("A quieter place to find your next favourite.", color = Muted, fontSize = 13.sp)
        }

        FeaturedCard(onExplore = onExplore)

        ContentRail(
            title = "Made for movie nights",
            subtitle = "A few stories to set the mood",
            items = previewTitles.take(4),
            saved = saved,
            onOpen = onOpen
        )
        ContentRail(
            title = "Stay for the series",
            subtitle = "One more episode kind of energy",
            items = previewTitles.drop(4),
            saved = saved,
            onOpen = onOpen
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Panel)
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("EARLY PREVIEW", color = Teal, fontSize = 9.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                Text("Your cinema is taking shape.", color = Paper, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("Catalog and streaming providers are not connected yet. This screen currently uses sample titles to preview the experience.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun FeaturedCard(onExplore: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, spring(dampingRatio = 0.72f), label = "hero-press")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(286.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF533D42), Color(0xFF292D39), Color(0xFF17252A))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 28.dp, end = 25.dp)
                .size(132.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0x66FFB18F), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 40.dp)
                .size(88.dp)
                .clip(CircleShape)
                .background(Color(0x227CC9C1))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("THE CARMENPING EDIT", color = Teal, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Text("Make room\nfor a good story.", color = Paper, fontSize = 29.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
            Text("Discover your next watch.", color = Paper.copy(alpha = 0.72f), fontSize = 12.sp)
            Button(
                onClick = onExplore,
                interactionSource = interaction,
                colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink),
                shape = RoundedCornerShape(13.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 17.dp, vertical = 10.dp)
            ) {
                Text("Explore titles  →", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        Text(
            "01 / DISCOVER",
            modifier = Modifier.align(Alignment.TopStart).padding(20.dp),
            color = Paper.copy(alpha = 0.58f),
            fontSize = 9.sp,
            letterSpacing = 1.6.sp
        )
    }
}

@Composable
private fun ContentRail(
    title: String,
    subtitle: String,
    items: List<PreviewTitle>,
    saved: List<String>,
    onOpen: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.padding(horizontal = 22.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Paper, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEach { item ->
                PosterTile(item = item, isSaved = item.name in saved, onClick = { onOpen(item.name) })
            }
        }
    }
}

@Composable
private fun PosterTile(item: PreviewTitle, isSaved: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(124.dp).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Brush.linearGradient(item.colors))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(if (isSaved) "♥" else "✦", color = if (isSaved) Coral else Paper, fontSize = 15.sp)
            }
            Text(
                item.tag,
                modifier = Modifier.align(Alignment.BottomStart).padding(11.dp),
                color = Paper.copy(alpha = 0.8f),
                fontSize = 8.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.dp, Paper.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", color = Paper.copy(alpha = 0.88f), fontSize = 19.sp)
            }
        }
        Text(item.name, color = Paper, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(item.meta, color = Muted, fontSize = 9.sp, letterSpacing = 0.5.sp)
    }
}

@Composable
private fun SearchScreen(query: String, onQueryChange: (String) -> Unit, onOpen: (String) -> Unit) {
    val results = previewTitles.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) || it.meta.contains(query, ignoreCase = true) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Find your\nnext favourite.", color = Paper, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Search movies or series", color = Muted, fontSize = 13.sp) },
            leadingIcon = { Text("⌕", color = Coral, fontSize = 23.sp) },
            trailingIcon = { if (query.isNotEmpty()) Text("×", modifier = Modifier.clickable { onQueryChange("") }.padding(12.dp), color = Muted, fontSize = 20.sp) },
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Coral,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedTextColor = Paper,
                unfocusedTextColor = Paper,
                cursorColor = Coral
            )
        )
        Text(if (query.isBlank()) "A LITTLE INSPIRATION" else "${results.size} SAMPLE RESULTS", color = Teal, fontSize = 9.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
        if (results.isEmpty()) {
            EmptyState("No sample titles found", "Try another title. Live catalog search is not connected yet.")
        } else {
            results.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).clickable { onOpen(item.name) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        modifier = Modifier.size(width = 66.dp, height = 86.dp).clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(item.colors)),
                        contentAlignment = Alignment.Center
                    ) { Text("✦", color = Paper, fontSize = 22.sp) }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(item.name, color = Paper, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(item.meta, color = Muted, fontSize = 9.sp)
                        Text("Sample title · Tap to preview", color = Teal, fontSize = 10.sp)
                    }
                    Text("›", color = Muted, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun WatchlistScreen(saved: List<String>, onOpen: (String) -> Unit, onExplore: () -> Unit) {
    val items = previewTitles.filter { it.name in saved }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your watchlist.", color = Paper, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
        Text("Keep the good ones close.", color = Muted, fontSize = 13.sp)
        if (items.isEmpty()) {
            EmptyState("A little room for stories", "Save a title from its details page and it will live here.", onExplore)
        } else {
            items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).clickable { onOpen(item.name) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(62.dp, 82.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(item.colors)), contentAlignment = Alignment.Center) {
                        Text("✦", color = Paper, fontSize = 20.sp)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(item.name, color = Paper, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(item.meta, color = Muted, fontSize = 9.sp)
                        Text("IN YOUR LIST", color = Teal, fontSize = 8.sp, letterSpacing = 1.2.sp)
                    }
                    Text("›", color = Muted, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(title: PreviewTitle?, onBack: () -> Unit, isSaved: Boolean, onSave: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Text("←  BACK", modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onBack).padding(vertical = 8.dp, horizontal = 5.dp), color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
        if (title != null) {
            Box(
                modifier = Modifier.fillMaxWidth().height(290.dp).clip(RoundedCornerShape(23.dp))
                    .background(Brush.linearGradient(title.colors)),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(150.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
                Text("✦", color = Paper, fontSize = 52.sp)
                Text(title.tag, modifier = Modifier.align(Alignment.BottomStart).padding(20.dp), color = Paper, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            }
            Text(title.name, color = Paper, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
            Text(title.meta, color = Teal, fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            Text("A preview of the Carmenping details experience. Real descriptions, artwork, cast information and availability will be supplied by the catalog integration.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {}, enabled = false, colors = ButtonDefaults.buttonColors(disabledContainerColor = PanelRaised), shape = RoundedCornerShape(13.dp)) {
                    Text("▶  PLAY", color = Muted, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                OutlinedButton(onClick = onSave, shape = RoundedCornerShape(13.dp)) {
                    Text(if (isSaved) "♥  SAVED" else "＋  WATCHLIST", color = if (isSaved) Coral else Paper, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("PLAYBACK WILL APPEAR HERE", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
            Text("Provider integrations and playback are not connected in this preview build.", color = Muted, fontSize = 11.sp)
        } else {
            EmptyState("Preview unavailable", "This sample title is not in the local preview list.")
        }
    }
}

@Composable
private fun SettingsScreen(coreStatus: String) {
    var reduceMotion by rememberSaveable { mutableStateOf(false) }
    var autoplay by rememberSaveable { mutableStateOf(false) }
    var useWifi by rememberSaveable { mutableStateOf(true) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Make it yours.", color = Paper, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
        Text("A few thoughtful controls for your cinema.", color = Muted, fontSize = 13.sp)
        SettingsGroup("PLAYBACK") {
            SettingToggle("Autoplay next episode", "Continue to the next episode automatically.", autoplay) { autoplay = it }
            SettingToggle("Prefer Wi-Fi streaming", "A future playback preference.", useWifi) { useWifi = it }
        }
        SettingsGroup("APPEARANCE") {
            SettingToggle("Reduce motion", "Use calmer transitions and fewer animations.", reduceMotion) { reduceMotion = it }
        }
        SettingsGroup("ABOUT") {
            Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Carmenping  ·  0.1.0", color = Paper, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Android + Kotlin UI · Rust native core", color = Muted, fontSize = 11.sp)
                Text(coreStatus, color = Teal, fontSize = 10.sp)
            }
        }
        Text("Preferences are currently local preview states and are not persisted between app launches.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).padding(horizontal = 15.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(title, color = Teal, fontSize = 9.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun SettingToggle(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Paper, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun EmptyState(title: String, description: String, action: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text("✦", color = Coral, fontSize = 27.sp)
        Text(title, color = Paper, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(description, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        if (action != null) {
            Button(onClick = action, colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink), shape = RoundedCornerShape(12.dp)) {
                Text("Explore titles", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BottomBar(current: String, onSelect: (String) -> Unit) {
    val destinations = listOf("Home", "Search", "Watchlist", "Settings")
    Surface(color = Ink, shadowElevation = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 9.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { destination ->
                val selected = current == destination
                val indicatorWidth by animateDpAsState(if (selected) 30.dp else 0.dp, spring(dampingRatio = 0.72f), label = "nav-indicator")
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).clickable { onSelect(destination) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        when (destination) {
                            "Home" -> "⌂"
                            "Search" -> "⌕"
                            "Watchlist" -> "♡"
                            else -> "⚙"
                        },
                        color = if (selected) Coral else Muted,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Box(Modifier.width(indicatorWidth).height(2.dp).clip(CircleShape).background(Coral))
                    Text(destination, color = if (selected) Paper else Muted, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}
