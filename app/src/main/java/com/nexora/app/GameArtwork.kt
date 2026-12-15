package com.nexora.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * On-demand GBA box-art catalog.
 *
 * Covers are fetched only when a matching ROM is shown, cached privately on
 * device, and never bundled with ROMs. Missing/unavailable art falls back to
 * the NEXORA placeholder without affecting game loading or save data.
 *
 * Image names follow the Libretro/No-Intro box-art archive convention.
 */
internal object GameArtworkCatalog {
    private data class Cover(
        val aliases: List<String>,
        val fileName: String,
        val label: String
    )

    private fun cover(fileName: String, label: String, vararg aliases: String) =
        Cover((aliases.toList() + label), fileName, label)

    private val covers = listOf(
        cover("Pokemon - Emerald Version (USA, Europe).png", "Pokémon Emerald", "Pokemon Emerald", "Emerald Version"),
        cover("Pokemon - Ruby Version (USA, Europe).png", "Pokémon Ruby", "Pokemon Ruby", "Ruby Version"),
        cover("Pokemon - Sapphire Version (USA, Europe).png", "Pokémon Sapphire", "Pokemon Sapphire", "Sapphire Version"),
        cover("Pokemon - FireRed Version (USA, Europe).png", "Pokémon FireRed", "Pokemon FireRed", "Pokemon - FireRed"),
        cover("Pokemon - LeafGreen Version (USA, Europe).png", "Pokémon LeafGreen", "Pokemon LeafGreen", "Pokemon - LeafGreen"),
        cover("Golden Sun (USA, Europe).png", "Golden Sun"),
        cover("Golden Sun - The Lost Age (USA, Europe).png", "Golden Sun: The Lost Age", "Golden Sun The Lost Age"),
        cover("Mario _ Luigi - Superstar Saga (USA).png", "Mario & Luigi: Superstar Saga", "Mario and Luigi Superstar Saga", "Superstar Saga"),
        cover("Final Fantasy Tactics Advance (USA).png", "Final Fantasy Tactics Advance"),
        cover("Fire Emblem (USA, Australia).png", "Fire Emblem: The Blazing Blade", "Fire Emblem The Blazing Blade", "Fire Emblem (The Blazing Blade)"),
        cover("Fire Emblem - The Sacred Stones (USA, Australia).png", "Fire Emblem: The Sacred Stones", "Fire Emblem The Sacred Stones"),
        cover("Advance Wars (USA).png", "Advance Wars"),
        cover("Advance Wars 2 - Black Hole Rising (USA).png", "Advance Wars 2: Black Hole Rising", "Advance Wars 2 Black Hole Rising"),
        cover("Final Fantasy VI Advance (USA).png", "Final Fantasy VI Advance", "Final Fantasy 6 Advance"),
        cover("Final Fantasy V Advance (USA).png", "Final Fantasy V Advance", "Final Fantasy 5 Advance"),
        cover("Final Fantasy IV Advance (USA).png", "Final Fantasy IV Advance", "Final Fantasy 4 Advance"),
        cover("Final Fantasy I _ II - Dawn of Souls (USA).png", "Final Fantasy I & II: Dawn of Souls", "Final Fantasy 1 2 Dawn of Souls"),
        cover("Tactics Ogre - The Knight of Lodis (USA).png", "Tactics Ogre: The Knight of Lodis"),
        cover("Kingdom Hearts - Chain of Memories (USA).png", "Kingdom Hearts: Chain of Memories"),
        cover("Sword of Mana (USA, Australia).png", "Sword of Mana"),
        cover("Breath of Fire (USA).png", "Breath of Fire"),
        cover("Breath of Fire II (USA).png", "Breath of Fire II"),
        cover("Riviera - The Promised Land (USA).png", "Riviera: The Promised Land"),
        cover("Legend of Zelda, The - The Minish Cap (USA).png", "The Legend of Zelda: The Minish Cap", "Zelda Minish Cap"),
        cover("Legend of Zelda, The - A Link to the Past _ Four Swords (USA).png", "The Legend of Zelda: A Link to the Past & Four Swords", "Zelda A Link to the Past Four Swords"),
        cover("Metroid Fusion (USA).png", "Metroid Fusion"),
        cover("Metroid - Zero Mission (USA).png", "Metroid: Zero Mission", "Metroid Zero Mission"),
        cover("Castlevania - Aria of Sorrow (USA).png", "Castlevania: Aria of Sorrow"),
        cover("Castlevania - Circle of the Moon (USA).png", "Castlevania: Circle of the Moon"),
        cover("Castlevania - Harmony of Dissonance (USA).png", "Castlevania: Harmony of Dissonance"),
        cover("Mega Man Zero (USA, Europe).png", "Mega Man Zero", "Megaman Zero"),
        cover("Mega Man Zero 2 (USA).png", "Mega Man Zero 2", "Megaman Zero 2"),
        cover("Mega Man Zero 3 (USA).png", "Mega Man Zero 3", "Megaman Zero 3"),
        cover("Mega Man Zero 4 (USA).png", "Mega Man Zero 4", "Megaman Zero 4"),
        cover("Mega Man Battle Network 2 (USA).png", "Mega Man Battle Network 2", "Megaman Battle Network 2"),
        cover("Mega Man Battle Network 3 - Blue Version (USA).png", "Mega Man Battle Network 3", "Megaman Battle Network 3"),
        cover("Mega Man Battle Network 6 - Cybeast Gregar (USA).png", "Mega Man Battle Network 6", "Megaman Battle Network 6"),
        cover("Astro Boy - Omega Factor (USA) (En,Ja,Fr,De,Es,It).png", "Astro Boy: Omega Factor"),
        cover("Dragon Ball - Advanced Adventure (USA).png", "Dragon Ball: Advanced Adventure"),
        cover("Gunstar Super Heroes (USA).png", "Gunstar Super Heroes"),
        cover("Boktai - The Sun Is in Your Hand (USA).png", "Boktai: The Sun Is in Your Hand"),
        cover("Metal Slug Advance (USA).png", "Metal Slug Advance"),
        cover("Contra Advance - The Alien Wars EX (USA).png", "Contra Advance: The Alien Wars EX"),
        cover("Ninja Five-O (USA).png", "Ninja Five-0", "Ninja Five O"),
        cover("Grand Theft Auto Advance (USA).png", "Grand Theft Auto Advance", "GTA Advance"),
        cover("Max Payne (USA).png", "Max Payne"),
        cover("Spider-Man - Mysterio's Menace (USA, Europe).png", "Spider-Man: Mysterio's Menace"),
        cover("Star Wars - Episode III - Revenge of the Sith (USA) (En,Fr,Es).png", "Star Wars Episode III: Revenge of the Sith"),
        cover("Super Mario Advance 2 - Super Mario World (USA, Australia).png", "Super Mario World: Super Mario Advance 2", "Super Mario Advance 2"),
        cover("Super Mario Advance 3 - Yoshi's Island (USA).png", "Yoshi's Island: Super Mario Advance 3", "Super Mario Advance 3"),
        cover("Super Mario Advance 4 - Super Mario Bros. 3 (USA).png", "Super Mario Bros. 3: Super Mario Advance 4", "Super Mario Advance 4"),
        cover("Super Mario Advance (USA, Europe).png", "Super Mario Advance"),
        cover("Wario Land 4 (USA, Europe).png", "Wario Land 4"),
        cover("Kirby - Nightmare in Dream Land (USA).png", "Kirby: Nightmare in Dream Land"),
        cover("Kirby _ The Amazing Mirror (USA).png", "Kirby & The Amazing Mirror", "Kirby and the Amazing Mirror"),
        cover("Sonic Advance (USA) (En,Ja).png", "Sonic Advance"),
        cover("Sonic Advance 2 (USA) (En,Ja,Fr,De,Es,It).png", "Sonic Advance 2"),
        cover("Sonic Advance 3 (USA) (En,Ja,Fr,De,Es,It).png", "Sonic Advance 3"),
        cover("Donkey Kong Country (USA).png", "Donkey Kong Country"),
        cover("Donkey Kong Country 2 (USA).png", "Donkey Kong Country 2"),
        cover("Donkey Kong Country 3 (USA).png", "Donkey Kong Country 3"),
        cover("Drill Dozer (USA).png", "Drill Dozer"),
        cover("Klonoa - Empire of Dreams (USA).png", "Klonoa: Empire of Dreams"),
        cover("Klonoa 2 - Dream Champ Tournament (USA).png", "Klonoa 2: Dream Champ Tournament"),
        cover("Rayman Advance (USA) (En,Fr,De,Es,It).png", "Rayman Advance"),
        cover("Rayman 3 (USA) (En,Fr,Es).png", "Rayman 3"),
        cover("Crash Bandicoot - The Huge Adventure (USA).png", "Crash Bandicoot: The Huge Adventure"),
        cover("Crash Bandicoot 2 - N-Tranced (USA).png", "Crash Bandicoot 2: N-Tranced"),
        cover("Spyro - Season of Ice (USA).png", "Spyro: Season of Ice"),
        cover("Mega Man _ Bass (USA).png", "Mega Man & Bass", "Megaman and Bass"),
        cover("Lady Sia (USA) (En,Fr,De,Es,It,Nl).png", "Lady Sia"),
        cover("Aladdin (USA) (En,Fr,De,Es).png", "Disney's Aladdin", "Aladdin"),
        cover("Mario Kart - Super Circuit (USA).png", "Mario Kart: Super Circuit"),
        cover("F-Zero - Maximum Velocity (USA, Europe).png", "F-Zero: Maximum Velocity"),
        cover("F-Zero - GP Legend (USA).png", "F-Zero GP Legend"),
        cover("Mario Golf - Advance Tour (USA).png", "Mario Golf: Advance Tour"),
        cover("Mario Tennis - Power Tour (USA, Australia) (En,Fr,De,Es,It).png", "Mario Tennis: Power Tour"),
        cover("Tony Hawk's Pro Skater 2 (USA, Europe).png", "Tony Hawk's Pro Skater 2"),
        cover("Tony Hawk's Pro Skater 3 (USA, Europe).png", "Tony Hawk's Pro Skater 3"),
        cover("Street Fighter Alpha 3 (USA).png", "Street Fighter Alpha 3"),
        cover("Super Street Fighter II Turbo - Revival (USA).png", "Super Street Fighter II Turbo Revival"),
        cover("King of Fighters EX 2, The - Howling Blood (USA).png", "The King of Fighters EX2: Howling Blood"),
        cover("Tekken Advance (USA).png", "Tekken Advance"),
        cover("Dragon Ball Z - Supersonic Warriors (USA).png", "Dragon Ball Z: Supersonic Warriors"),
        cover("Sonic Battle (USA) (En,Ja,Fr,De,Es,It).png", "Sonic Battle"),
        cover("WarioWare, Inc. - Mega Microgame$! (USA).png", "WarioWare, Inc.: Mega Microgame$!", "WarioWare Mega Microgames"),
        cover("WarioWare - Twisted! (USA).png", "WarioWare: Twisted!"),
        cover("Harvest Moon - Friends of Mineral Town (USA).png", "Harvest Moon: Friends of Mineral Town"),
        cover("Pokemon Pinball - Ruby _ Sapphire (USA).png", "Pokémon Pinball: Ruby & Sapphire", "Pokemon Pinball Ruby Sapphire"),
        cover("Pokemon Mystery Dungeon - Red Rescue Team (USA, Australia).png", "Pokémon Mystery Dungeon: Red Rescue Team", "Pokemon Mystery Dungeon Red Rescue Team"),
        cover("Mario vs. Donkey Kong (USA, Australia).png", "Mario vs. Donkey Kong"),
        cover("Super Puzzle Fighter II (USA).png", "Super Puzzle Fighter II"),
        cover("Game _ Watch Gallery 4 (USA).png", "Game & Watch Gallery Advance", "Game and Watch Gallery Advance", "Game & Watch Gallery 4"),
        cover("Super Monkey Ball Jr. (USA).png", "Super Monkey Ball Jr."),
        cover("Yu-Gi-Oh! - Worldwide Edition - Stairway to the Destined Duel (USA) (En,Ja,Fr,De,Es,It).png", "Yu-Gi-Oh! Worldwide Edition: Stairway to the Destined Duel"),
        // Extra classics selected to broaden the starter catalogue.
        cover("Pokemon Mystery Dungeon - Red Rescue Team (USA, Australia).png", "Pokémon Mystery Dungeon: Red Rescue Team"),
        cover("Mario Party Advance (USA).png", "Mario Party Advance"),
        cover("WarioWare, Inc. - Mega Microgame$! (USA).png", "WarioWare, Inc. Mega Microgame$"),
        cover("Final Fantasy Tactics Advance (USA).png", "Final Fantasy Tactics Advance")
    )

    private val coverBase =
        "https://raw.githubusercontent.com/libretro-thumbnails/Nintendo_-_Game_Boy_Advance/master/Named_Boxarts/"

    private fun urlFor(entry: Cover): String = coverBase + Uri.encode(entry.fileName)

    fun match(gameName: String): Pair<String, String>? {
        val normalized = normalize(gameName)
        if (normalized.isBlank()) return null
        val candidates = covers.flatMap { entry ->
            (entry.aliases + entry.fileName.removeSuffix(".png")).distinct().map { alias ->
                normalize(alias) to entry
            }
        }.filter { (alias, _) ->
            alias.isNotBlank() && (
                normalized == alias ||
                (alias.length >= 9 && normalized.endsWith(" $alias")) ||
                (alias.length >= 9 && normalized.startsWith("$alias "))
            )
        }
        val match = candidates.maxByOrNull { (alias, _) -> alias.length }?.second ?: return null
        if (!isUsaFilename(match.fileName)) return null
        return urlFor(match) to match.label
    }

    private fun isUsaFilename(fileName: String): Boolean =
        fileName.contains("(USA") && !fileName.contains("(Demo)") &&
            !fileName.contains("(Beta)") && !fileName.contains("(Proto)")

    private fun normalize(value: String): String = value
        .substringBeforeLast('.', value)
        .replace(Regex("\\s*\\((?:USA|Europe|Japan|World|Australia)[^)]*\\)"), " ")
        .lowercase()
        .replace(Regex("\\bversion\\b"), " ")
        .replace(Regex("[^a-z0-9]+"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    suspend fun prefetchAll(context: Context) {
        val preferences = context.getSharedPreferences("nexora_artwork", Context.MODE_PRIVATE)
        if (preferences.getBoolean("usa_catalog_prefetched", false)) return
        var complete = true
        covers.distinctBy { it.fileName }.forEach { entry ->
            if (load(context, urlFor(entry)) == null) complete = false
        }
        if (complete) preferences.edit().putBoolean("usa_catalog_prefetched", true).apply()
    }

    fun cacheFile(context: Context, url: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
        return File(File(context.filesDir, "artwork_cache"), "$digest.png")
    }

    suspend fun load(context: android.content.Context, url: String): Bitmap? =
        withContext(Dispatchers.IO) {
            val cache = cacheFile(context, url)
            if (cache.isFile && cache.length() > 0L) {
                BitmapFactory.decodeFile(cache.absolutePath)?.let { return@withContext it }
            }

            var connection: HttpURLConnection? = null
            try {
                connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "NEXORA-Android/0.6")
                    instanceFollowRedirects = true
                }
                connection.connect()
                if (connection.responseCode !in 200..299) return@withContext null
                val bytes = connection.inputStream.use { it.readBytes() }
                if (bytes.isEmpty() || bytes.size > 8 * 1024 * 1024) return@withContext null
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: return@withContext null
                cache.parentFile?.mkdirs()
                cache.outputStream().use { it.write(bytes) }
                bitmap
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }
}

@Composable
internal fun GameCoverArtwork(
    gameName: String,
    modifier: Modifier = Modifier,
    fallbackLabel: String = "GBA",
    framed: Boolean = false,
    platformBadge: Boolean = false
) {
    val context = LocalContext.current
    val artwork = GameArtworkCatalog.match(gameName)
    val bitmapState = produceState<Bitmap?>(initialValue = null, gameName, artwork?.first) {
        value = null
        value = if (artwork == null) null else GameArtworkCatalog.load(context, artwork.first)
    }

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val bitmap = bitmapState.value
        val ratio = bitmap?.let { it.width.toFloat() / it.height.toFloat() } ?: 1f
        val fitted = fitDisplay(maxWidth.value, maxHeight.value, ratio)
        val fittedWidth = fitted.width.dp
        val fittedHeight = fitted.height.dp
        val shape = RoundedCornerShape(8.dp)
        val artModifier = Modifier.size(fittedWidth, fittedHeight)
            .then(if (framed) Modifier.clip(shape).border(1.dp, NexoraLine, shape) else Modifier)
        Box(artModifier.background(Color(0xFF21172E)), contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = artwork?.second ?: gameName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(gameName.firstOrNull()?.uppercase() ?: fallbackLabel,
                    color = NexoraPurple, fontSize = 32.sp, fontWeight = FontWeight.Black)
            }
            if (platformBadge) Box(Modifier.align(Alignment.BottomStart).padding(4.dp)) {
                NexoraPlatform(fallbackLabel)
            }
        }
    }
}
