package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomBackground
import com.example.data.CustomEffect
import com.example.data.CustomSkin
import com.example.data.CustomTrail
import com.example.data.GameConfig
import com.example.data.PlayerWallet
import com.example.game.ActiveBlockSkin
import com.example.game.BlockShapesCatalog
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectDef
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailDef
import com.example.game.BuiltInTrailsCatalog
import com.example.game.SkinBitmapCache
import com.example.game.parseHexColor
import com.example.ui.game.PieceShapeCanvas
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private enum class InventoryTab(val label: String) {
  ALL("Todo"),
  SKINS("Skins"),
  TRAILS("Trails"),
  EXPLOSIONS("Explosiones"),
  BACKGROUNDS("Fondos"),
}

@Composable
fun InventoryScreen(
  wallet: PlayerWallet,
  gameConfig: GameConfig,
  customSkins: List<CustomSkin>,
  customBackgrounds: List<CustomBackground>,
  customEffects: List<CustomEffect> = emptyList(),
  customTrails: List<CustomTrail> = emptyList(),
  feedbackMessage: String?,
  onClearFeedback: () -> Unit,
  onEquipSkin: (String) -> Unit,
  onEquipTrail: (String) -> Unit,
  onEquipEffect: (String) -> Unit,
  onEquipBackground: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var selectedTab by remember { mutableStateOf(InventoryTab.ALL) }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(30_000L)
      nowMillis = System.currentTimeMillis()
    }
  }
  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      delay(2400L)
      onClearFeedback()
    }
  }

  val ownedBuiltInSkins =
    remember(wallet.ownedSkinIds, gameConfig.hiddenSkinIds) {
      BuiltInSkinsCatalog.all.filter {
        it.id !in gameConfig.hiddenSkinIds &&
          (it.id in wallet.ownedSkinIds || (!it.exclusive && it.priceCoins == 0))
      }
    }
  val ownedCustomSkins =
    remember(customSkins, wallet.ownedSkinIds, nowMillis) {
      customSkins.filter {
        it.active &&
          (!it.limitedTime || it.expiresAtMillis > nowMillis) &&
          (it.skinId in wallet.ownedSkinIds || it.priceCoins == 0L)
      }
    }
  val ownedTrails =
    remember(wallet.ownedTrailIds, customTrails) {
      val customOwned =
        customTrails
          .filter { it.active && (it.trailId in wallet.ownedTrailIds || (!it.exclusive && it.priceCoins == 0L)) }
          .map { tr ->
            BuiltInTrailDef(
              id = tr.trailId,
              name = tr.name,
              description = tr.description.ifBlank { "Estela personalizada · ${tr.baseStyle}" },
              priceCoins = tr.priceCoins.toInt(),
              style = BuiltInTrailsCatalog.parseStyle(tr.baseStyle),
              accentColor = parseHexColor(tr.primaryHex, ElectricCyan),
              exclusive = tr.exclusive,
            )
          }
      customOwned +
        BuiltInTrailsCatalog.all.filter {
          it.id in wallet.ownedTrailIds || (!it.exclusive && it.priceCoins == 0)
        }
    }
  val ownedEffects =
    remember(wallet.ownedEffectIds, customEffects) {
      val customOwned =
        customEffects
          .filter { it.active && (it.effectId in wallet.ownedEffectIds || (!it.exclusive && it.priceCoins == 0L)) }
          .map { fx ->
            BuiltInEffectDef(
              id = fx.effectId,
              name = fx.name,
              description = fx.description.ifBlank { "Explosión personalizada · ${fx.baseStyle}" },
              priceCoins = fx.priceCoins.toInt(),
              style = BuiltInEffectsCatalog.parseStyle(fx.baseStyle),
              accentColor = parseHexColor(fx.primaryHex, GoldenAmber),
              exclusive = fx.exclusive,
            )
          }
      customOwned +
        BuiltInEffectsCatalog.all.filter {
          it.id in wallet.ownedEffectIds || (!it.exclusive && it.priceCoins == 0)
        }
    }
  val ownedBuiltInBackgrounds =
    remember(wallet.ownedBackgroundIds, gameConfig.hiddenBackgroundIds) {
      BuiltInBackgroundsCatalog.all.filter {
        it.id !in gameConfig.hiddenBackgroundIds &&
          (it.id in wallet.ownedBackgroundIds || it.priceCoins == 0)
      }
    }
  val ownedCustomBackgrounds =
    remember(customBackgrounds, wallet.ownedBackgroundIds, nowMillis) {
      customBackgrounds.filter {
        it.active &&
          (!it.limitedTime || it.expiresAtMillis > nowMillis) &&
          (it.backgroundId in wallet.ownedBackgroundIds || it.priceCoins == 0L)
      }
    }

  val totalOwnedCount =
    ownedBuiltInSkins.size +
      ownedCustomSkins.size +
      ownedTrails.size +
      ownedEffects.size +
      ownedBuiltInBackgrounds.size +
      ownedCustomBackgrounds.size

  val sampleShape =
    remember {
      BlockShapesCatalog.allShapes.firstOrNull { it.id == "corner_tl" }
        ?: BlockShapesCatalog.allShapes.first()
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(NightBgTop, NightBgBottom)))
        .safeDrawingPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 580.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("inventory_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.Backpack,
            contentDescription = null,
            tint = RoyalViolet,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = stringResource(R.string.inventory_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        Surface(
          color = CardGlassElevated,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier.border(1.5.dp, RoyalViolet.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
        ) {
          Text(
            text = "$totalOwnedCount objetos",
            style = MaterialTheme.typography.labelLarge,
            color = GoldenAmber,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      if (feedbackMessage != null) {
        Surface(
          color = EmeraldMint.copy(alpha = 0.16f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = feedbackMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = EmeraldMint,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      // Filter tabs
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        InventoryTab.entries.forEach { tab ->
          val selected = selectedTab == tab
          Surface(
            color = if (selected) RoyalViolet else CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                  width = 1.dp,
                  color = if (selected) RoyalViolet else SurfaceBoardBorder,
                  shape = RoundedCornerShape(14.dp),
                )
                .clickable { selectedTab = tab }
                .testTag("inventory_tab_${tab.name.lowercase()}"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 16.dp),
            ) {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
              )
            }
          }
        }
      }

      // Skins Section
      if (selectedTab == InventoryTab.ALL || selectedTab == InventoryTab.SKINS) {
        InventorySectionHeader(
          title = "Mis Skins (${ownedBuiltInSkins.size + ownedCustomSkins.size})",
          accent = ElectricCyan,
        )
        ownedCustomSkins.forEach { skin ->
          val bmp =
            remember(skin.imageBase64s) {
              skin.imageBase64s.firstOrNull()?.let { SkinBitmapCache.decodeBase64(it) }
            }
          InventoryBitmapCard(
            title = skin.name,
            subtitle = if (skin.packMode) "Pack personalizado" else "Skin personalizada",
            bitmap = bmp,
            fallbackIcon = Icons.Rounded.Palette,
            exclusive = true,
            equipped = wallet.equippedSkinId == skin.skinId,
            tag = "inv_equip_skin_${skin.skinId}",
            onEquip = { onEquipSkin(skin.skinId) },
          )
        }
        ownedBuiltInSkins.forEach { def ->
          val previewSkin =
            remember(def) {
              ActiveBlockSkin(id = def.id, style = def.style, palettes = def.palettes)
            }
          Surface(
            color = if (wallet.equippedSkinId == def.id) CardGlassElevated else CardGlass,
            shape = RoundedCornerShape(20.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(
                  width = if (wallet.equippedSkinId == def.id) 2.dp else 1.5.dp,
                  color =
                    when {
                      wallet.equippedSkinId == def.id -> EmeraldMint
                      def.exclusive -> GoldenAmber.copy(alpha = 0.7f)
                      else -> SurfaceBoardBorder
                    },
                  shape = RoundedCornerShape(20.dp),
                )
                .testTag("inv_skin_${def.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = NightBgTop.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(58.dp),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                  PieceShapeCanvas(
                    shape = sampleShape,
                    cellSize = 18.dp,
                    activeSkin = previewSkin,
                  )
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = def.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (def.exclusive) {
                    ExclusiveBadge()
                  }
                }
                Text(
                  text = def.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              InventoryEquipButton(
                equipped = wallet.equippedSkinId == def.id,
                tag = "inv_equip_skin_${def.id}",
                onEquip = { onEquipSkin(def.id) },
              )
            }
          }
        }
      }

      // Trails Section
      if (selectedTab == InventoryTab.ALL || selectedTab == InventoryTab.TRAILS) {
        InventorySectionHeader(
          title = "Mis Trails (${ownedTrails.size})",
          accent = GoldenAmber,
        )
        ownedTrails.forEach { trail ->
          InventoryIconCard(
            title = trail.name,
            description = trail.description,
            accentColor = trail.accentColor,
            icon = Icons.Rounded.Flare,
            exclusive = trail.exclusive,
            equipped = wallet.equippedTrailId == trail.id,
            tag = "inv_equip_trail_${trail.id}",
            onEquip = { onEquipTrail(trail.id) },
          )
        }
      }

      // Exclusive & Regular Explosions Section
      if (selectedTab == InventoryTab.ALL || selectedTab == InventoryTab.EXPLOSIONS) {
        InventorySectionHeader(
          title = "Mis Explosiones (${ownedEffects.size})",
          accent = RoyalViolet,
        )
        ownedEffects.forEach { fx ->
          InventoryIconCard(
            title = fx.name,
            description = fx.description,
            accentColor = fx.accentColor,
            icon = Icons.Rounded.AutoAwesome,
            exclusive = fx.exclusive,
            equipped = wallet.equippedEffectId == fx.id,
            tag = "inv_equip_effect_${fx.id}",
            onEquip = { onEquipEffect(fx.id) },
          )
        }
      }

      // Backgrounds Section
      if (selectedTab == InventoryTab.ALL || selectedTab == InventoryTab.BACKGROUNDS) {
        InventorySectionHeader(
          title = "Mis Fondos (${ownedBuiltInBackgrounds.size + ownedCustomBackgrounds.size})",
          accent = EmeraldMint,
        )
        ownedCustomBackgrounds.forEach { bg ->
          val bmp = remember(bg.imageBase64) { SkinBitmapCache.decodeBase64(bg.imageBase64) }
          InventoryBitmapCard(
            title = bg.name,
            subtitle = "Fondo personalizado",
            bitmap = bmp,
            fallbackIcon = Icons.Rounded.Wallpaper,
            exclusive = true,
            equipped = wallet.equippedBackgroundId == bg.backgroundId,
            tag = "inv_equip_bg_${bg.backgroundId}",
            onEquip = { onEquipBackground(bg.backgroundId) },
          )
        }
        ownedBuiltInBackgrounds.forEach { def ->
          val equipped = wallet.equippedBackgroundId == def.id
          Surface(
            color = if (equipped) CardGlassElevated else CardGlass,
            shape = RoundedCornerShape(20.dp),
            modifier =
              Modifier.fillMaxWidth()
                .border(
                  width = if (equipped) 2.dp else 1.5.dp,
                  color = if (equipped) EmeraldMint else SurfaceBoardBorder,
                  shape = RoundedCornerShape(20.dp),
                )
                .testTag("inv_bg_${def.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(def.topColor, def.bottomColor)))
                    .border(1.5.dp, def.accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Wallpaper,
                  contentDescription = null,
                  tint = def.accentColor,
                  modifier = Modifier.size(22.dp),
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = def.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = def.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              InventoryEquipButton(
                equipped = equipped,
                tag = "inv_equip_bg_${def.id}",
                onEquip = { onEquipBackground(def.id) },
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}

@Composable
private fun InventorySectionHeader(title: String, accent: Color) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = accent,
    modifier = Modifier.padding(top = 4.dp),
  )
}

@Composable
private fun ExclusiveBadge() {
  Surface(
    color = GoldenAmber.copy(alpha = 0.22f),
    shape = RoundedCornerShape(8.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = null,
        tint = GoldenAmber,
        modifier = Modifier.size(12.dp),
      )
      Text(
        text = "Exclusivo",
        style = MaterialTheme.typography.labelSmall,
        color = GoldenAmber,
      )
    }
  }
}

@Composable
private fun InventoryIconCard(
  title: String,
  description: String,
  accentColor: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  exclusive: Boolean,
  equipped: Boolean,
  tag: String,
  onEquip: () -> Unit,
) {
  Surface(
    color = if (equipped) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color =
            when {
              equipped -> EmeraldMint
              exclusive -> GoldenAmber.copy(alpha = 0.7f)
              else -> accentColor.copy(alpha = 0.45f)
            },
          shape = RoundedCornerShape(20.dp),
        ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = accentColor.copy(alpha = 0.2f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(58.dp),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (exclusive) {
            ExclusiveBadge()
          }
        }
        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      InventoryEquipButton(
        equipped = equipped,
        tag = tag,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun InventoryBitmapCard(
  title: String,
  subtitle: String,
  bitmap: ImageBitmap?,
  fallbackIcon: androidx.compose.ui.graphics.vector.ImageVector,
  exclusive: Boolean,
  equipped: Boolean,
  tag: String,
  onEquip: () -> Unit,
) {
  Surface(
    color = if (equipped) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(20.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else RoyalViolet.copy(alpha = 0.65f),
          shape = RoundedCornerShape(20.dp),
        ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = NightBgTop,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(58.dp),
      ) {
        if (bitmap != null) {
          Image(
            bitmap = bitmap,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
          )
        } else {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(imageVector = fallbackIcon, contentDescription = null, tint = RoyalViolet)
          }
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (exclusive) {
            ExclusiveBadge()
          }
        }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
      InventoryEquipButton(
        equipped = equipped,
        tag = tag,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun InventoryEquipButton(
  equipped: Boolean,
  tag: String,
  onEquip: () -> Unit,
) {
  if (equipped) {
    Surface(
      color = EmeraldMint.copy(alpha = 0.2f),
      shape = RoundedCornerShape(12.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = EmeraldMint,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.shop_equipped),
          style = MaterialTheme.typography.labelLarge,
          color = EmeraldMint,
        )
      }
    }
  } else {
    Button(
      onClick = onEquip,
      colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = NightBgTop),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.height(48.dp).testTag(tag),
    ) {
      Text(
        text = stringResource(R.string.shop_equip),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}
