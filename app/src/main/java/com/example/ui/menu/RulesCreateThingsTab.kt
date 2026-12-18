package com.example.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomAchievement
import com.example.data.CustomBackground
import com.example.data.CustomBoss
import com.example.data.CustomChest
import com.example.data.CustomDifficulty
import com.example.data.CustomEffect
import com.example.data.CustomGameMode
import com.example.data.CustomLevel
import com.example.data.CustomMap
import com.example.data.CustomPiece
import com.example.data.CustomRank
import com.example.data.CustomSkin
import com.example.data.CustomTrail
import com.example.game.AchievementConditionType
import com.example.game.CustomChestCodec
import com.example.game.parseHexColor
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoard
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun RulesCreateThingsTab(
  scopeColor: Color,
  customSkins: List<CustomSkin>,
  customTrails: List<CustomTrail>,
  customEffects: List<CustomEffect>,
  customBackgrounds: List<CustomBackground>,
  customLevels: List<CustomLevel>,
  customPieces: List<CustomPiece>,
  customGameModes: List<CustomGameMode>,
  customMaps: List<CustomMap>,
  customDifficulties: List<CustomDifficulty>,
  customRanks: List<CustomRank>,
  customBosses: List<CustomBoss> = emptyList(),
  customChests: List<CustomChest> = emptyList(),
  customAchievements: List<CustomAchievement> = emptyList(),
  onOpenCreateSkin: () -> Unit,
  onOpenCreateTrail: () -> Unit,
  onOpenCreateEffect: () -> Unit,
  onOpenCreateBackground: () -> Unit,
  onOpenLevelEditor: () -> Unit,
  onOpenManageLevels: () -> Unit,
  onOpenPieceEditor: () -> Unit,
  onOpenManagePieces: () -> Unit,
  onOpenCreateMode: () -> Unit,
  onOpenCreateMap: () -> Unit,
  onOpenCreateDifficulty: () -> Unit,
  onOpenCreateRank: () -> Unit,
  onOpenBossEditor: () -> Unit = {},
  onOpenChestEditor: () -> Unit = {},
  onOpenAchievementEditor: () -> Unit = {},
  onOpenGiftChest: () -> Unit,
  onPlayCustomMode: (CustomGameMode) -> Unit,
  onPlayCustomLevel: (CustomLevel) -> Unit,
  onPlayCustomBoss: (CustomBoss) -> Unit = {},
  onPreviewCustomChest: (CustomChest) -> Unit = {},
  onDeleteSkin: (String) -> Unit,
  onDeleteTrail: (String) -> Unit,
  onDeleteEffect: (String) -> Unit,
  onDeleteBackground: (String) -> Unit,
  onDeleteLevel: (String) -> Unit,
  onDeletePiece: (String) -> Unit,
  onDeleteMode: (String) -> Unit,
  onDeleteMap: (String) -> Unit,
  onDeleteDifficulty: (String) -> Unit,
  onDeleteRank: (String) -> Unit,
  onDeleteBoss: (String) -> Unit = {},
  onDeleteChest: (String) -> Unit = {},
  onDeleteAchievement: (String) -> Unit = {},
) {
  var listFilter by remember { mutableStateOf("ALL") }

  val totalCreated =
    customSkins.size +
      customTrails.size +
      customEffects.size +
      customBackgrounds.size +
      customLevels.size +
      customPieces.size +
      customGameModes.size +
      customMaps.size +
      customDifficulties.size +
      customRanks.size +
      customBosses.size +
      customChests.size +
      customAchievements.size

  // Hero Studio Banner
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.5.dp, scopeColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Estudio Crear Cosas",
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
        Surface(
          color = scopeColor.copy(alpha = 0.24f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.border(1.dp, scopeColor, RoundedCornerShape(10.dp)),
        ) {
          Text(
            text = "$totalCreated creados",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
      Text(
        text = "Creá absolutamente todo desde acá: jefes Boss Rush, cosméticos para la tienda, niveles, piezas, modos, mapas, dificultades, rangos de liga y cofres.",
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }
  }

  // GROUP 1: COSMÉTICOS PARA LA TIENDA
  RulesSectionHeading("Cosméticos para la Tienda", GoldenAmber)
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CreatorLauncherTile(
      title = "Crear Skin",
      subtitle = "Foto o pack 7 bloques",
      count = customSkins.size,
      icon = Icons.Rounded.Palette,
      accent = CoralFlame,
      testTag = "create_thing_skin_button",
      onClick = onOpenCreateSkin,
      modifier = Modifier.weight(1f),
    )
    CreatorLauncherTile(
      title = "Crear Trail",
      subtitle = "Estela al arrastrar",
      count = customTrails.size,
      icon = Icons.Rounded.Flare,
      accent = ElectricCyan,
      testTag = "create_thing_trail_button",
      onClick = onOpenCreateTrail,
      modifier = Modifier.weight(1f),
    )
  }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CreatorLauncherTile(
      title = "Crear Explosión",
      subtitle = "Efecto al hacer líneas",
      count = customEffects.size,
      icon = Icons.Rounded.AutoAwesome,
      accent = GoldenAmber,
      testTag = "create_thing_effect_button",
      onClick = onOpenCreateEffect,
      modifier = Modifier.weight(1f),
    )
    CreatorLauncherTile(
      title = "Crear Fondo",
      subtitle = "Degradado o foto",
      count = customBackgrounds.size,
      icon = Icons.Rounded.Wallpaper,
      accent = EmeraldMint,
      testTag = "create_thing_bg_button",
      onClick = onOpenCreateBackground,
      modifier = Modifier.weight(1f),
    )
  }

  // GROUP 2: NIVELES, PIEZAS, MODOS, MAPAS Y DIFICULTADES
  RulesSectionHeading("Jugabilidad, Mundos y Retos", ElectricCyan)
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CreatorLauncherTile(
      title = "Crear Nivel",
      subtitle = "Editor Tilemap completo",
      count = customLevels.size,
      icon = Icons.Rounded.GridOn,
      accent = EmeraldMint,
      testTag = "create_thing_level_button",
      onClick = onOpenLevelEditor,
      modifier = Modifier.weight(1f),
    )
    CreatorLauncherTile(
      title = "Crear Pieza",
      subtitle = "Forma, escala y color",
      count = customPieces.size,
      icon = Icons.Rounded.Extension,
      accent = RoyalViolet,
      testTag = "create_thing_piece_button",
      onClick = onOpenPieceEditor,
      modifier = Modifier.weight(1f),
    )
  }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CreatorLauncherTile(
      title = "Crear Modo",
      subtitle = "Reglas, objetivos y xPts",
      count = customGameModes.size,
      icon = Icons.Rounded.SportsEsports,
      accent = RulesCrimsonBright,
      testTag = "create_thing_mode_button",
      onClick = onOpenCreateMode,
      modifier = Modifier.weight(1f),
    )
    CreatorLauncherTile(
      title = "Crear Mapa",
      subtitle = "Tablero 6×6 a 10×10",
      count = customMaps.size,
      icon = Icons.Rounded.Map,
      accent = ElectricCyan,
      testTag = "create_thing_map_button",
      onClick = onOpenCreateMap,
      modifier = Modifier.weight(1f),
    )
  }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CreatorLauncherTile(
      title = "Crear Dificultad",
      subtitle = "IA, basura y xMonedas",
      count = customDifficulties.size,
      icon = Icons.Rounded.Tune,
      accent = GoldenAmber,
      testTag = "create_thing_difficulty_button",
      onClick = onOpenCreateDifficulty,
      modifier = Modifier.weight(1f),
    )
    CreatorLauncherTile(
      title = "Crear Rango",
      subtitle = "División de Liga + LP",
      count = customRanks.size,
      icon = Icons.Rounded.WorkspacePremium,
      accent = Color(0xFF00F5D4),
      testTag = "create_thing_rank_button",
      onClick = onOpenCreateRank,
      modifier = Modifier.weight(1f),
    )
  }
  CreatorWideTile(
    title = "Crear Boss (${customBosses.size})",
    subtitle = "Dibujá su cara o elegí una foto, configurá presets de ataques, timer real y fases de fuego",
    icon = Icons.Rounded.LocalFireDepartment,
    accent = CoralFlame,
    testTag = "create_thing_boss_button",
    onClick = onOpenBossEditor,
  )

  // GROUP 3: LOGROS, EMBLEMAS, COFRES Y RECOMPENSAS
  RulesSectionHeading("Logros, Emblemas y Cofres", RoyalViolet)
  CreatorWideTile(
    title = "Crear Logro / Emblema (${customAchievements.size})",
    subtitle = "Presets de insignias, formas, colores y cómo conseguirlos (filas, puntos, nivel, rango y más)",
    icon = Icons.Rounded.MilitaryTech,
    accent = GoldenAmber,
    testTag = "rules_create_achievement_button",
    onClick = onOpenAchievementEditor,
  )
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    CreatorLauncherTile(
      title = "Crear Cofre",
      subtitle = "Gradientes, rarezas e imagen",
      count = customChests.size,
      icon = Icons.Rounded.AutoAwesome,
      accent = EmeraldMint,
      testTag = "rules_create_chest_button",
      onClick = onOpenChestEditor,
      modifier = Modifier.weight(1f),
    )
    CreatorLauncherTile(
      title = "Dar Cofre",
      subtitle = "Enviar regalo a un Gmail",
      count = 0,
      icon = Icons.Rounded.CardGiftcard,
      accent = GoldenAmber,
      testTag = "create_thing_chest_button",
      onClick = onOpenGiftChest,
      modifier = Modifier.weight(1f),
    )
  }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      color = CardGlass,
      shape = RoundedCornerShape(14.dp),
      modifier =
        Modifier.weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(1.dp, EmeraldMint.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
          .clickable(onClick = onOpenManageLevels)
          .testTag("create_thing_manage_levels"),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
        Text(
          text = "Gestionar Niveles (${customLevels.size})",
          style = MaterialTheme.typography.labelMedium,
          color = EmeraldMint,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Surface(
      color = CardGlass,
      shape = RoundedCornerShape(14.dp),
      modifier =
        Modifier.weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(1.dp, RoyalViolet.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
          .clickable(onClick = onOpenManagePieces)
          .testTag("create_thing_manage_pieces"),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
        Text(
          text = "Gestionar Piezas (${customPieces.size})",
          style = MaterialTheme.typography.labelMedium,
          color = RoyalViolet,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }

  // MIS CREACIONES (LIVE LIST WITH DELETE / PLAY)
  RulesSectionHeading("Mis creaciones activas ($totalCreated)", TextPrimary)
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    val filters =
      listOf(
        "ALL" to "Todo ($totalCreated)",
        "ACHIEVEMENTS" to "Logros (${customAchievements.size})",
        "CHESTS" to "Cofres (${customChests.size})",
        "BOSSES" to "Jefes (${customBosses.size})",
        "SHOP" to "Tienda (${customSkins.size + customTrails.size + customEffects.size + customBackgrounds.size})",
        "RANKS" to "Rangos (${customRanks.size})",
        "GAMEPLAY" to "Mundos (${customLevels.size + customPieces.size + customGameModes.size + customMaps.size + customDifficulties.size})",
      )
    filters.forEach { (id, label) ->
      FilterChip(
        selected = listFilter == id,
        onClick = { listFilter = id },
        label = { Text(label) },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = scopeColor,
            selectedLabelColor = TextPrimary,
            containerColor = CardGlass,
            labelColor = TextSecondary,
          ),
      )
    }
  }

  if (totalCreated == 0) {
    Surface(
      color = CardGlass,
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBoardBorder, RoundedCornerShape(18.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Todavía no creaste nada", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(
          text = "Tocá cualquiera de los botones de arriba para crear logros, emblemas, skins, trails, explosiones, fondos, niveles, piezas, modos, mapas, dificultades o rangos.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      }
    }
  } else {
    if (listFilter == "ALL" || listFilter == "ACHIEVEMENTS") {
      customAchievements.forEach { ach ->
        val condLabel = AchievementConditionType.fromName(ach.conditionType).labelEs
        CreatedItemRow(
          badge = "EMBLEMA",
          title = "${ach.title} (${ach.badgeName})",
          subtitle = "$condLabel · Meta ${ach.targetValue} · +${ach.rewardCoins} mon · ${if (ach.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(ach.accentHex, GoldenAmber),
          secondaryAccent = parseHexColor(ach.secondaryHex, CoralFlame),
          onDelete = { onDeleteAchievement(ach.achievementId) },
        )
      }
    }

    if (listFilter == "ALL" || listFilter == "CHESTS") {
      customChests.forEach { chest ->
        val timeText = CustomChestCodec.remainingTimeLabel(chest)?.let { " · ⏱ $it" } ?: ""
        CreatedItemRow(
          badge = "COFRE",
          title = chest.name,
          subtitle = "${if (chest.priceCoins == 0L) "Gratis" else "${chest.priceCoins} mon"}$timeText · ${if (chest.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = CustomChestCodec.parseColor(chest.gradientStartHex, CoralFlame),
          secondaryAccent = CustomChestCodec.parseColor(chest.gradientEndHex, EmeraldMint),
          onPlay = { onPreviewCustomChest(chest) },
          onDelete = { onDeleteChest(chest.chestId) },
        )
      }
    }

    if (listFilter == "ALL" || listFilter == "BOSSES") {
      customBosses.forEach { boss ->
        CreatedItemRow(
          badge = "BOSS",
          title = boss.name,
          subtitle = "${boss.maxHp} HP · ${boss.attackType} c/${boss.attackIntervalMoves} · +${boss.rewardCoins} mon · ${if (boss.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(boss.accentHex, CoralFlame),
          onPlay = { onPlayCustomBoss(boss) },
          onDelete = { onDeleteBoss(boss.bossId) },
        )
      }
    }

    if (listFilter == "ALL" || listFilter == "SHOP") {
      customSkins.forEach { skin ->
        CreatedItemRow(
          badge = "SKIN",
          title = skin.name,
          subtitle = "${skin.priceCoins} monedas · ${if (skin.packMode) "Pack 7" else "Foto única"}",
          accent = CoralFlame,
          onDelete = { onDeleteSkin(skin.skinId) },
        )
      }
      customTrails.forEach { tr ->
        CreatedItemRow(
          badge = "TRAIL",
          title = tr.name,
          subtitle = "${tr.baseStyle} · ${tr.priceCoins} mon · ${if (tr.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(tr.primaryHex, ElectricCyan),
          secondaryAccent = parseHexColor(tr.secondaryHex, RoyalViolet),
          onDelete = { onDeleteTrail(tr.trailId) },
        )
      }
      customEffects.forEach { fx ->
        CreatedItemRow(
          badge = "EXPLOSIÓN",
          title = fx.name,
          subtitle = "${fx.baseStyle} · ${fx.priceCoins} mon · ${if (fx.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(fx.primaryHex, GoldenAmber),
          secondaryAccent = parseHexColor(fx.secondaryHex, CoralFlame),
          onDelete = { onDeleteEffect(fx.effectId) },
        )
      }
      customBackgrounds.forEach { bg ->
        CreatedItemRow(
          badge = "FONDO",
          title = bg.name,
          subtitle = "${bg.priceCoins} monedas · ${if (bg.limitedTime) "Temporal" else "Permanente"}",
          accent = EmeraldMint,
          onDelete = { onDeleteBackground(bg.backgroundId) },
        )
      }
    }

    if (listFilter == "ALL" || listFilter == "RANKS") {
      customRanks.forEach { r ->
        CreatedItemRow(
          badge = "RANGO",
          title = r.name,
          subtitle = "${r.minLp} LP · Premio +${r.rewardCoins} mon · ${if (r.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(r.primaryHex, ElectricCyan),
          secondaryAccent = parseHexColor(r.secondaryHex, RoyalViolet),
          onDelete = { onDeleteRank(r.rankId) },
        )
      }
    }

    if (listFilter == "ALL" || listFilter == "GAMEPLAY") {
      customGameModes.forEach { mode ->
        CreatedItemRow(
          badge = "MODO",
          title = mode.name,
          subtitle = "${mode.boardSize}×${mode.boardSize} · x${mode.scoreMultiplier} pts · ${if (mode.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(mode.accentHex, RulesCrimsonBright),
          onPlay = { onPlayCustomMode(mode) },
          onDelete = { onDeleteMode(mode.modeId) },
        )
      }
      customLevels.forEach { lvl ->
        CreatedItemRow(
          badge = "NIVEL",
          title = lvl.name,
          subtitle = "${lvl.boardSize}×${lvl.boardSize} · ${lvl.goalType} · +${lvl.rewardCoins} mon",
          accent = EmeraldMint,
          onPlay = { onPlayCustomLevel(lvl) },
          onDelete = { onDeleteLevel(lvl.levelId) },
        )
      }
      customPieces.forEach { piece ->
        CreatedItemRow(
          badge = "PIEZA",
          title = piece.name,
          subtitle = "${piece.rows}×${piece.cols} · Escala x${piece.scale}",
          accent = RoyalViolet,
          onDelete = { onDeletePiece(piece.pieceId) },
        )
      }
      customMaps.forEach { map ->
        CreatedItemRow(
          badge = "MAPA",
          title = map.name,
          subtitle = "${map.boardSize}×${map.boardSize} · ${if (map.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = ElectricCyan,
          onDelete = { onDeleteMap(map.mapId) },
        )
      }
      customDifficulties.forEach { diff ->
        CreatedItemRow(
          badge = "DIFICULTAD",
          title = diff.name,
          subtitle = "x${diff.scoreMultiplier} pts · x${diff.coinMultiplier} mon · ${if (diff.visibilityScope == "PERSONAL") "Solo vos" else "Global"}",
          accent = parseHexColor(diff.accentHex, GoldenAmber),
          onDelete = { onDeleteDifficulty(diff.difficultyId) },
        )
      }
    }
  }
}

@Composable
private fun RulesSectionHeading(title: String, accent: Color) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier.size(width = 4.dp, height = 16.dp).clip(RoundedCornerShape(2.dp)).background(accent)
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = TextPrimary,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun CreatorLauncherTile(
  title: String,
  subtitle: String,
  count: Int,
  icon: ImageVector,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(18.dp),
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(11.dp))
              .background(accent.copy(alpha = 0.2f))
              .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(21.dp),
          )
        }
        Surface(
          color = SurfaceBoard,
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
        ) {
          Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun CreatorWideTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.2f))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
private fun CreatedItemRow(
  badge: String,
  title: String,
  subtitle: String,
  accent: Color,
  secondaryAccent: Color? = null,
  onPlay: (() -> Unit)? = null,
  onDelete: () -> Unit,
) {
  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(16.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(28.dp)
            .clip(CircleShape)
            .background(
              if (secondaryAccent != null) Brush.linearGradient(listOf(accent, secondaryAccent))
              else Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.5f)))
            )
            .border(1.dp, TextPrimary.copy(alpha = 0.5f), CircleShape),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            color = accent.copy(alpha = 0.22f),
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = badge,
              style = MaterialTheme.typography.labelSmall,
              color = accent,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (onPlay != null) {
        IconButton(onClick = onPlay) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Jugar",
            tint = EmeraldMint,
          )
        }
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Rounded.Delete,
          contentDescription = "Eliminar",
          tint = CoralFlame,
        )
      }
    }
  }
}
