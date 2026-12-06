package com.nexora.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
        cover("Mario & Luigi - Superstar Saga (USA, Europe).png", "Mario & Luigi: Superstar Saga", "Mario and Luigi Superstar Saga", "Superstar Saga"),
        cover("Final Fantasy Tactics Advance (USA).png", "Final Fantasy Tactics Advance"),
        cover("Fire Emblem (USA).png", "Fire Emblem: The Blazing Blade", "Fire Emblem The Blazing Blade", "Fire Emblem (The Blazing Blade)"),
        cover("Fire Emblem - The Sacred Stones (USA).png", "Fire Emblem: The Sacred Stones", "Fire Emblem The Sacred Stones"),
        cover("Fire Emblem - Fuuin no Tsurugi (Japan).png", "Fire Emblem: The Binding Blade", "Fire Emblem The Binding Blade"),
        cover("Advance Wars (USA).png", "Advance Wars"),
        cover("Advance Wars 2 - Black Hole Rising (USA).png", "Advance Wars 2: Black Hole Rising", "Advance Wars 2 Black Hole Rising"),
        cover("Mother 3 (Japan).png", "Mother 3"),
        cover("Final Fantasy VI Advance (USA).png", "Final Fantasy VI Advance", "Final Fantasy 6 Advance"),
        cover("Final Fantasy V Advance (USA).png", "Final Fantasy V Advance", "Final Fantasy 5 Advance"),
        cover("Final Fantasy IV Advance (USA).png", "Final Fantasy IV Advance", "Final Fantasy 4 Advance"),
        cover("Final Fantasy I & II - Dawn of Souls (USA).png", "Final Fantasy I & II: Dawn of Souls", "Final Fantasy 1 2 Dawn of Souls"),
        cover("Tactics Ogre - The Knight of Lodis (USA).png", "Tactics Ogre: The Knight of Lodis"),
        cover("Kingdom Hearts - Chain of Memories (USA).png", "Kingdom Hearts: Chain of Memories"),
        cover("Sword of Mana (USA).png", "Sword of Mana"),
        cover("Breath of Fire (USA).png", "Breath of Fire"),
        cover("Breath of Fire II (USA).png", "Breath of Fire II"),
        cover("Riviera - The Promised Land (USA).png", "Riviera: The Promised Land"),
        cover("The Legend of Zelda - The Minish Cap (USA).png", "The Legend of Zelda: The Minish Cap", "Zelda Minish Cap"),
        cover("The Legend of Zelda - A Link to the Past and Four Swords (USA).png", "The Legend of Zelda: A Link to the Past & Four Swords", "Zelda A Link to the Past Four Swords"),
        cover("Metroid Fusion (USA).png", "Metroid Fusion"),
        cover("Metroid - Zero Mission (USA).png", "Metroid: Zero Mission", "Metroid Zero Mission"),
        cover("Castlevania - Aria of Sorrow (USA).png", "Castlevania: Aria of Sorrow"),
        cover("Castlevania - Circle of the Moon (USA).png", "Castlevania: Circle of the Moon"),
        cover("Castlevania - Harmony of Dissonance (USA).png", "Castlevania: Harmony of Dissonance"),
        cover("Mega Man Zero (USA).png", "Mega Man Zero", "Megaman Zero"),
        cover("Mega Man Zero 2 (USA).png", "Mega Man Zero 2", "Megaman Zero 2"),
        cover("Mega Man Zero 3 (USA).png", "Mega Man Zero 3", "Megaman Zero 3"),
        cover("Mega Man Zero 4 (USA).png", "Mega Man Zero 4", "Megaman Zero 4"),
        cover("Mega Man Battle Network 2 (USA).png", "Mega Man Battle Network 2", "Megaman Battle Network 2"),
        cover("Mega Man Battle Network 3 - Blue (USA).png", "Mega Man Battle Network 3", "Megaman Battle Network 3"),
        cover("Mega Man Battle Network 6 - Cybeast Gregar (USA).png", "Mega Man Battle Network 6", "Megaman Battle Network 6"),
        cover("Astro Boy - Omega Factor (USA).png", "Astro Boy: Omega Factor"),
        cover("Dragon Ball - Advanced Adventure (USA).png", "Dragon Ball: Advanced Adventure"),
        cover("Gunstar Super Heroes (USA).png", "Gunstar Super Heroes"),
        cover("Boktai - The Sun Is in Your Hand (USA).png", "Boktai: The Sun Is in Your Hand"),
        cover("Metal Slug Advance (USA).png", "Metal Slug Advance"),
        cover("Contra Advance - The Alien Wars EX (USA).png", "Contra Advance: The Alien Wars EX"),
        cover("Ninja Five-O (USA).png", "Ninja Five-0", "Ninja Five O"),
        cover("Grand Theft Auto Advance (USA).png", "Grand Theft Auto Advance", "GTA Advance"),
        cover("Max Payne (USA).png", "Max Payne"),
        cover("Spider-Man - Mysterio's Menace (USA).png", "Spider-Man: Mysterio's Menace"),
        cover("Star Wars - Episode III - Revenge of the Sith (USA).png", "Star Wars Episode III: Revenge of the Sith"),
        cover("Super Mario Advance 2 - Super Mario World (USA).png", "Super Mario World: Super Mario Advance 2", "Super Mario Advance 2"),
        cover("Yoshi's Island - Super Mario Advance 3 (USA).png", "Yoshi's Island: Super Mario Advance 3", "Super Mario Advance 3"),
        cover("Super Mario Advance 4 - Super Mario Bros. 3 (USA).png", "Super Mario Bros. 3: Super Mario Advance 4", "Super Mario Advance 4"),
        cover("Super Mario Advance (USA).png", "Super Mario Advance"),
        cover("Wario Land 4 (USA).png", "Wario Land 4"),
        cover("Kirby - Nightmare in Dream Land (USA).png", "Kirby: Nightmare in Dream Land"),
        cover("Kirby & The Amazing Mirror (USA).png", "Kirby & The Amazing Mirror", "Kirby and the Amazing Mirror"),
        cover("Sonic Advance (USA).png", "Sonic Advance"),
        cover("Sonic Advance 2 (USA).png", "Sonic Advance 2"),
        cover("Sonic Advance 3 (USA).png", "Sonic Advance 3"),
        cover("Donkey Kong Country (USA).png", "Donkey Kong Country"),
        cover("Donkey Kong Country 2 (USA).png", "Donkey Kong Country 2"),
        cover("Donkey Kong Country 3 (USA).png", "Donkey Kong Country 3"),
        cover("Drill Dozer (USA).png", "Drill Dozer"),
        cover("Klonoa - Empire of Dreams (USA).png", "Klonoa: Empire of Dreams"),
        cover("Klonoa 2 - Dream Champ Tournament (USA).png", "Klonoa 2: Dream Champ Tournament"),
        cover("Rayman Advance (USA).png", "Rayman Advance"),
        cover("Rayman 3 (USA).png", "Rayman 3"),
        cover("Crash Bandicoot - The Huge Adventure (USA).png", "Crash Bandicoot: The Huge Adventure"),
        cover("Crash Bandicoot 2 - N-Tranced (USA).png", "Crash Bandicoot 2: N-Tranced"),
        cover("Spyro - Season of Ice (USA).png", "Spyro: Season of Ice"),
        cover("Mega Man & Bass (USA).png", "Mega Man & Bass", "Megaman and Bass"),
        cover("Lady Sia (USA).png", "Lady Sia"),
        cover("Shantae - Risky Revolution (USA).png", "Shantae Advance: Risky Revolution", "Shantae Risky Revolution"),
        cover("Disney's Aladdin (USA).png", "Disney's Aladdin", "Aladdin"),
        cover("Mario Kart - Super Circuit (USA).png", "Mario Kart: Super Circuit"),
        cover("F-Zero - Maximum Velocity (USA).png", "F-Zero: Maximum Velocity"),
        cover("F-Zero - GP Legend (USA).png", "F-Zero GP Legend"),
        cover("Mario Golf - Advance Tour (USA).png", "Mario Golf: Advance Tour"),
        cover("Mario Tennis - Power Tour (USA).png", "Mario Tennis: Power Tour"),
        cover("Tony Hawk's Pro Skater 2 (USA).png", "Tony Hawk's Pro Skater 2"),
        cover("Tony Hawk's Pro Skater 3 (USA).png", "Tony Hawk's Pro Skater 3"),
        cover("Street Fighter Alpha 3 (USA).png", "Street Fighter Alpha 3"),
        cover("Super Street Fighter II Turbo Revival (USA).png", "Super Street Fighter II Turbo Revival"),
        cover("The King of Fighters EX2 - Howling Blood (USA).png", "The King of Fighters EX2: Howling Blood"),
        cover("Tekken Advance (USA).png", "Tekken Advance"),
        cover("Dragon Ball Z - Supersonic Warriors (USA).png", "Dragon Ball Z: Supersonic Warriors"),
        cover("Sonic Battle (USA).png", "Sonic Battle"),
        cover("WarioWare Inc. - Mega Microgame$ (USA).png", "WarioWare, Inc.: Mega Microgame$!", "WarioWare Mega Microgames"),
        cover("WarioWare - Twisted! (USA).png", "WarioWare: Twisted!"),
        cover("Rhythm Tengoku (Japan).png", "Rhythm Tengoku"),
        cover("Harvest Moon - Friends of Mineral Town (USA).png", "Harvest Moon: Friends of Mineral Town"),
        cover("Pokemon Pinball - Ruby & Sapphire (USA).png", "Pokémon Pinball: Ruby & Sapphire", "Pokemon Pinball Ruby Sapphire"),
        cover("Pokemon Mystery Dungeon - Red Rescue Team (USA).png", "Pokémon Mystery Dungeon: Red Rescue Team", "Pokemon Mystery Dungeon Red Rescue Team"),
        cover("Mario vs. Donkey Kong (USA).png", "Mario vs. Donkey Kong"),
        cover("Kuru Kuru Kururin (Europe).png", "Kuru Kuru Kururin"),
        cover("Super Puzzle Fighter II (USA).png", "Super Puzzle Fighter II"),
        cover("Game & Watch Gallery 4 (USA).png", "Game & Watch Gallery Advance", "Game and Watch Gallery Advance", "Game & Watch Gallery 4"),
        cover("Super Monkey Ball Jr. (USA).png", "Super Monkey Ball Jr."),
        cover("Yu-Gi-Oh! Worldwide Edition - Stairway to the Destined Duel (USA).png", "Yu-Gi-Oh! Worldwide Edition: Stairway to the Destined Duel"),
        // Extra classics selected to broaden the starter catalogue.
        cover("Pokemon Mystery Dungeon - Red Rescue Team (USA).png", "Pokémon Mystery Dungeon: Red Rescue Team"),
        cover("Mario Party Advance (USA).png", "Mario Party Advance"),
        cover("WarioWare, Inc. - Mega Microgame$ (USA).png", "WarioWare, Inc. Mega Microgame$"),
        cover("Densetsu no Stafy (Japan).png", "The Legendary Starfy", "Densetsu no Stafy"),
        cover("Final Fantasy - Tactics Advance (USA).png", "Final Fantasy Tactics Advance")
    )

    private val coverBase =
        "https://raw.githubusercontent.com/libretro-thumbnails/Nintendo_-_Game_Boy_Advance/master/Named_Boxarts/"

    fun match(gameName: String): Pair<String, String>? {
        val normalized = normalize(gameName.substringBeforeLast('.'))
        val match = covers
            .flatMap { entry -> entry.aliases.map { alias -> normalize(alias) to entry } }
            .filter { (alias, _) -> normalized == alias || normalized.contains(alias) || alias.contains(normalized) }
            .maxByOrNull { (alias, _) -> alias.length }
            ?.second ?: return null

        val url = coverBase + Uri.encode(match.fileName)
        return url to match.label
    }

    private fun normalize(value: String): String = value.lowercase()
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()

    fun cacheFile(context: android.content.Context, url: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xFF) }
        return File(File(context.filesDir, "artwork_cache"), "$digest.jpg")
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
    fallbackLabel: String = "GBA"
) {
    val context = LocalContext.current
    val artwork = GameArtworkCatalog.match(gameName)
    val bitmapState = produceState<Bitmap?>(initialValue = null, gameName, artwork?.first) {
        value = if (artwork == null) null else GameArtworkCatalog.load(context, artwork.first)
    }

    Box(modifier = modifier.background(Color(0xFF21172E)), contentAlignment = Alignment.Center) {
        val bitmap = bitmapState.value
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = artwork?.second ?: gameName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                gameName.firstOrNull()?.uppercase() ?: fallbackLabel,
                color = Color(0xFF9B63FF),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                fallbackLabel,
                modifier = Modifier.align(Alignment.BottomEnd),
                color = Color(0xFFB7AFC2),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
