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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomBackground
import com.example.data.CustomChest
import com.example.data.CustomEffect
import com.example.data.CustomSkin
import com.example.data.CustomTrail
import com.example.data.GameConfig
import com.example.data.PlayerWallet
import com.example.game.ActiveBlockSkin
import com.example.game.BlockShapesCatalog
import com.example.game.BuiltInBackgroundDef
import com.example.game.BuiltInBackgroundsCatalog
import com.example.game.BuiltInEffectDef
import com.example.game.BuiltInEffectsCatalog
import com.example.game.BuiltInSkinDef
import com.example.game.BuiltInSkinsCatalog
import com.example.game.BuiltInTrailDef
import com.example.game.BuiltInTrailsCatalog
import com.example.game.CustomChestCodec
import com.example.game.ShopMysteryChestType
import com.example.game.SkinBitmapCache
import com.example.game.parseHexColor
import com.example.ui.game.GradientChestArtwork
import com.example.ui.game.PieceShapeCanvas
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CoralFlame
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

private enum class ShopTab(val label: String) {
  CHESTS("Cofres"),
  SKINS("Skins"),
  EFFECTS("Efectos"),
  TRAILS("Trails"),
  BACKGROUNDS("Fondos"),
}

@Composable
fun ShopScreen(
  wallet: PlayerWallet,
  gameConfig: GameConfig,
  customSkins: List<CustomSkin>,
  customBackgrounds: List<CustomBackground>,
  customEffects: List<CustomEffect> = emptyList(),
  customTrails: List<CustomTrail> = emptyList(),
  customChests: List<CustomChest> = emptyList(),
  feedbackMessage: String?,
  onClearFeedback: () -> Unit,
  onBuySkin: (skinId: String, priceCoins: Int) -> Unit,
  onEquipSkin: (skinId: String) -> Unit,
  onBuyEffect: (effectId: String, priceCoins: Int) -> Unit,
  onEquipEffect: (effectId: String) -> Unit,
  onBuyTrail: (trailId: String, priceCoins: Int) -> Unit,
  onEquipTrail: (trailId: String) -> Unit,
  onBuyBackground: (backgroundId: String, priceCoins: Int) -> Unit,
  onEquipBackground: (backgroundId: String) -> Unit,
  onOpenMysteryChest: (ShopMysteryChestType) -> Unit,
  onOpenCustomChest: (CustomChest) -> Unit = {},
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var selectedTab by remember { mutableStateOf(ShopTab.CHESTS) }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      delay(30_000L)
      nowMillis = System.currentTimeMillis()
    }
  }

  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      delay(2600L)
      onClearFeedback()
    }
  }

  val activeCustomSkins =
    remember(customSkins, nowMillis) {
      customSkins.filter { it.active && (!it.limitedTime || it.expiresAtMillis > nowMillis) }
    }
  val activeCustomBackgrounds =
    remember(customBackgrounds, nowMillis) {
      customBackgrounds.filter { it.active && (!it.limitedTime || it.expiresAtMillis > nowMillis) }
    }
  val activeCustomChests =
    remember(customChests, nowMillis) {
      customChests.filter { it.active && !CustomChestCodec.isExpired(it, nowMillis) }
    }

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
            modifier = Modifier.testTag("shop_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.game_back),
              tint = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.Rounded.ShoppingBag,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(26.dp),
          )
          Text(
            text = "Tienda",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
        }

        Surface(
          color = CardGlassElevated,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.border(1.5.dp, GoldenAmber.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MonetizationOn,
              contentDescription = null,
              tint = GoldenAmber,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = wallet.coins.toString(),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              modifier = Modifier.testTag("shop_coins_text"),
            )
          }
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

      // Active seasonal event banner (if configured in Admin Panel)
      val hasActiveEvent =
        gameConfig.eventName.isNotBlank() ||
          gameConfig.coinMultiplier > 1 ||
          gameConfig.chestDenominator < 15 ||
          gameConfig.eventScoreMultiplier > 1
      if (hasActiveEvent) {
        SeasonalEventBanner(gameConfig = gameConfig)
      }

      // Category Tabs
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ShopTab.entries.forEach { tab ->
          val selected = selectedTab == tab
          Surface(
            color = if (selected) ElectricCyan else CardGlassElevated,
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                  width = 1.dp,
                  color = if (selected) ElectricCyan else SurfaceBoardBorder,
                  shape = RoundedCornerShape(14.dp),
                )
                .clickable { selectedTab = tab }
                .testTag("shop_tab_${tab.name.lowercase()}"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 16.dp),
            ) {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) NightBgTop else TextPrimary,
              )
            }
          }
        }
      }

      when (selectedTab) {
        ShopTab.CHESTS -> {
          if (activeCustomChests.isNotEmpty()) {
            Text(
              text = "Cofres Especiales Personalizados",
              style = MaterialTheme.typography.labelLarge,
              color = EmeraldMint,
            )
            activeCustomChests.forEach { chest ->
              CustomChestShopCard(
                chest = chest,
                timeBadge = CustomChestCodec.remainingTimeLabel(chest, nowMillis),
                canAfford = wallet.coins >= chest.priceCoins,
                onOpen = { onOpenCustomChest(chest) },
              )
            }
          }

          Text(
            text = "Cofres sorpresa",
            style = MaterialTheme.typography.labelLarge,
            color = GoldenAmber,
          )
          Text(
            text = "Abre cofres para conseguir monedas y desbloquear skins, efectos o fondos al azar.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          ShopMysteryChestType.entries.forEach { chestType ->
            MysteryChestShopCard(
              chestType = chestType,
              canAfford = wallet.coins >= chestType.priceCoins,
              onOpen = { onOpenMysteryChest(chestType) },
            )
          }
        }

        ShopTab.SKINS -> {
          if (activeCustomSkins.isNotEmpty()) {
            Text(
              text = stringResource(R.string.shop_custom_section),
              style = MaterialTheme.typography.labelLarge,
              color = RoyalViolet,
            )
            activeCustomSkins.forEach { skin ->
              val owned = skin.skinId in wallet.ownedSkinIds || skin.priceCoins == 0L
              val equipped = wallet.equippedSkinId == skin.skinId
              val bitmaps =
                remember(skin.imageBase64s) {
                  skin.imageBase64s.mapNotNull { SkinBitmapCache.decodeBase64(it) }
                }
              val timeBadge =
                if (skin.limitedTime) formatRemainingDuration(skin.expiresAtMillis - nowMillis)
                else stringResource(R.string.shop_unlimited)

              CustomSkinCard(
                skin = skin,
                bitmaps = bitmaps,
                timeBadge = timeBadge,
                owned = owned,
                equipped = equipped,
                canAfford = wallet.coins >= skin.priceCoins,
                onBuy = { onBuySkin(skin.skinId, skin.priceCoins.toInt()) },
                onEquip = { onEquipSkin(skin.skinId) },
              )
            }
          }

          Text(
            text = stringResource(R.string.shop_builtin_section),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          val visibleBuiltIns =
            remember(gameConfig.hiddenSkinIds) {
              BuiltInSkinsCatalog.all.filter { it.id !in gameConfig.hiddenSkinIds }
            }
          visibleBuiltIns.forEach { def ->
            val owned = def.id in wallet.ownedSkinIds || (!def.exclusive && def.priceCoins == 0)
            val equipped = wallet.equippedSkinId == def.id
            BuiltInSkinCard(
              def = def,
              sampleShape = sampleShape,
              owned = owned,
              equipped = equipped,
              canAfford = wallet.coins >= def.priceCoins,
              onBuy = { onBuySkin(def.id, def.priceCoins) },
              onEquip = { onEquipSkin(def.id) },
            )
          }
        }

        ShopTab.EFFECTS -> {
          if (customEffects.isNotEmpty()) {
            Text(
              text = "Explosiones personalizadas",
              style = MaterialTheme.typography.labelLarge,
              color = RoyalViolet,
            )
            customEffects.forEach { fx ->
              val def =
                BuiltInEffectDef(
                  id = fx.effectId,
                  name = fx.name,
                  description = fx.description.ifBlank { "Explosión personalizada · ${fx.baseStyle}" },
                  priceCoins = fx.priceCoins.toInt(),
                  style = BuiltInEffectsCatalog.parseStyle(fx.baseStyle),
                  accentColor = parseHexColor(fx.primaryHex, GoldenAmber),
                  exclusive = fx.exclusive,
                )
              val owned = def.id in wallet.ownedEffectIds || (!def.exclusive && def.priceCoins == 0)
              val equipped = wallet.equippedEffectId == def.id
              EffectShopCard(
                def = def,
                owned = owned,
                equipped = equipped,
                canAfford = wallet.coins >= def.priceCoins,
                onBuy = { onBuyEffect(def.id, def.priceCoins) },
                onEquip = { onEquipEffect(def.id) },
              )
            }
          }

          Text(
            text = "Efectos al completar líneas",
            style = MaterialTheme.typography.labelLarge,
            color = ElectricCyan,
          )
          BuiltInEffectsCatalog.all.forEach { def ->
            val owned = def.id in wallet.ownedEffectIds || (!def.exclusive && def.priceCoins == 0)
            val equipped = wallet.equippedEffectId == def.id
            EffectShopCard(
              def = def,
              owned = owned,
              equipped = equipped,
              canAfford = wallet.coins >= def.priceCoins,
              onBuy = { onBuyEffect(def.id, def.priceCoins) },
              onEquip = { onEquipEffect(def.id) },
            )
          }
        }

        ShopTab.TRAILS -> {
          if (customTrails.isNotEmpty()) {
            Text(
              text = "Estelas personalizadas",
              style = MaterialTheme.typography.labelLarge,
              color = RoyalViolet,
            )
            customTrails.forEach { tr ->
              val def =
                BuiltInTrailDef(
                  id = tr.trailId,
                  name = tr.name,
                  description = tr.description.ifBlank { "Estela personalizada · ${tr.baseStyle}" },
                  priceCoins = tr.priceCoins.toInt(),
                  style = BuiltInTrailsCatalog.parseStyle(tr.baseStyle),
                  accentColor = parseHexColor(tr.primaryHex, ElectricCyan),
                  exclusive = tr.exclusive,
                )
              val owned = def.id in wallet.ownedTrailIds || (!def.exclusive && def.priceCoins == 0)
              val equipped = wallet.equippedTrailId == def.id
              TrailShopCard(
                def = def,
                owned = owned,
                equipped = equipped,
                canAfford = wallet.coins >= def.priceCoins,
                onBuy = { onBuyTrail(def.id, def.priceCoins) },
                onEquip = { onEquipTrail(def.id) },
              )
            }
          }

          Text(
            text = "Estelas al arrastrar bloques",
            style = MaterialTheme.typography.labelLarge,
            color = GoldenAmber,
          )
          BuiltInTrailsCatalog.all.forEach { def ->
            val owned = def.id in wallet.ownedTrailIds || (!def.exclusive && def.priceCoins == 0)
            val equipped = wallet.equippedTrailId == def.id
            TrailShopCard(
              def = def,
              owned = owned,
              equipped = equipped,
              canAfford = wallet.coins >= def.priceCoins,
              onBuy = { onBuyTrail(def.id, def.priceCoins) },
              onEquip = { onEquipTrail(def.id) },
            )
          }
        }

        ShopTab.BACKGROUNDS -> {
          if (activeCustomBackgrounds.isNotEmpty()) {
            Text(
              text = "Fondos exclusivos de administrador",
              style = MaterialTheme.typography.labelLarge,
              color = RoyalViolet,
            )
            activeCustomBackgrounds.forEach { bg ->
              val owned = bg.backgroundId in wallet.ownedBackgroundIds || bg.priceCoins == 0L
              val equipped = wallet.equippedBackgroundId == bg.backgroundId
              val bmp = remember(bg.imageBase64) { SkinBitmapCache.decodeBase64(bg.imageBase64) }
              val timeBadge =
                if (bg.limitedTime) formatRemainingDuration(bg.expiresAtMillis - nowMillis)
                else stringResource(R.string.shop_unlimited)
              CustomBackgroundCard(
                bg = bg,
                bitmap = bmp,
                timeBadge = timeBadge,
                owned = owned,
                equipped = equipped,
                canAfford = wallet.coins >= bg.priceCoins,
                onBuy = { onBuyBackground(bg.backgroundId, bg.priceCoins.toInt()) },
                onEquip = { onEquipBackground(bg.backgroundId) },
              )
            }
          }

          Text(
            text = "Temas de tablero",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          val visibleBuiltInBackgrounds =
            remember(gameConfig.hiddenBackgroundIds) {
              BuiltInBackgroundsCatalog.all.filter { it.id !in gameConfig.hiddenBackgroundIds }
            }
          visibleBuiltInBackgrounds.forEach { def ->
            val owned = def.id in wallet.ownedBackgroundIds || def.priceCoins == 0
            val equipped = wallet.equippedBackgroundId == def.id
            BuiltInBackgroundCard(
              def = def,
              owned = owned,
              equipped = equipped,
              canAfford = wallet.coins >= def.priceCoins,
              onBuy = { onBuyBackground(def.id, def.priceCoins) },
              onEquip = { onEquipBackground(def.id) },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
fun SeasonalEventBanner(gameConfig: GameConfig, modifier: Modifier = Modifier) {
  val title = gameConfig.eventName.ifBlank { "Evento de Temporada Activo" }
  val perks =
    buildList {
      if (gameConfig.coinMultiplier > 1) add("Monedas x${gameConfig.coinMultiplier}")
      if (gameConfig.eventScoreMultiplier > 1) add("Puntos x${gameConfig.eventScoreMultiplier}")
      if (gameConfig.chestDenominator < 15) add("Cofres 1/${gameConfig.chestDenominator}")
    }
  Surface(
    color = RoyalViolet.copy(alpha = 0.24f),
    shape = RoundedCornerShape(18.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(1.5.dp, GoldenAmber.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Celebration,
        contentDescription = null,
        tint = GoldenAmber,
        modifier = Modifier.size(28.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = GoldenAmber,
        )
        Text(
          text = if (perks.isNotEmpty()) perks.joinToString(" · ") else "Bonificación especial activa",
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )
      }
    }
  }
}

@Composable
private fun MysteryChestShopCard(
  chestType: ShopMysteryChestType,
  canAfford: Boolean,
  onOpen: () -> Unit,
) {
  val accent =
    when (chestType) {
      ShopMysteryChestType.COMMON -> EmeraldMint
      ShopMysteryChestType.EPIC -> RoyalViolet
      ShopMysteryChestType.LEGENDARY -> GoldenAmber
    }
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
        .testTag("chest_card_${chestType.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = accent.copy(alpha = 0.22f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(62.dp),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = Icons.Rounded.CardGiftcard,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(32.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = chestType.title,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
        Text(
          text = chestType.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }

      Button(
        onClick = onOpen,
        enabled = canAfford,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = NightBgTop,
            disabledContainerColor = CoralFlame.copy(alpha = 0.22f),
            disabledContentColor = TextSecondary,
          ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp).testTag("buy_chest_${chestType.id}"),
      ) {
        Icon(imageVector = Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = chestType.priceCoins.toString(), style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun EffectShopCard(
  def: BuiltInEffectDef,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
) {
  Surface(
    color = if (equipped) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else def.accentColor.copy(alpha = 0.45f),
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("effect_card_${def.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = def.accentColor.copy(alpha = 0.18f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(62.dp),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = def.accentColor,
            modifier = Modifier.size(30.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = def.name,
          style = MaterialTheme.typography.titleLarge,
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

      CosmeticActionButton(
        priceCoins = def.priceCoins,
        exclusive = def.exclusive,
        owned = owned,
        equipped = equipped,
        canAfford = canAfford,
        tag = "effect_action_${def.id}",
        onBuy = onBuy,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun TrailShopCard(
  def: BuiltInTrailDef,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
) {
  Surface(
    color = if (equipped) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else def.accentColor.copy(alpha = 0.45f),
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("trail_card_${def.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = def.accentColor.copy(alpha = 0.18f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(62.dp),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = def.accentColor,
            modifier = Modifier.size(30.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = def.name,
          style = MaterialTheme.typography.titleLarge,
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

      CosmeticActionButton(
        priceCoins = def.priceCoins,
        exclusive = def.exclusive,
        owned = owned,
        equipped = equipped,
        canAfford = canAfford,
        tag = "trail_action_${def.id}",
        onBuy = onBuy,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun BuiltInBackgroundCard(
  def: BuiltInBackgroundDef,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
) {
  Surface(
    color = if (equipped) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else SurfaceBoardBorder,
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("bg_card_${def.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(def.topColor, def.bottomColor)))
            .border(1.5.dp, def.accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Wallpaper,
          contentDescription = null,
          tint = def.accentColor,
          modifier = Modifier.size(24.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = def.name,
          style = MaterialTheme.typography.titleLarge,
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

      CosmeticActionButton(
        priceCoins = def.priceCoins,
        owned = owned,
        equipped = equipped,
        canAfford = canAfford,
        tag = "bg_action_${def.id}",
        onBuy = onBuy,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun CustomBackgroundCard(
  bg: CustomBackground,
  bitmap: androidx.compose.ui.graphics.ImageBitmap?,
  timeBadge: String,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
) {
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else RoyalViolet.copy(alpha = 0.65f),
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("bg_card_${bg.backgroundId}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = NightBgTop,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(64.dp),
      ) {
        if (bitmap != null) {
          Image(
            bitmap = bitmap,
            contentDescription = bg.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
          )
        } else {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(imageVector = Icons.Rounded.Wallpaper, contentDescription = null, tint = RoyalViolet)
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = bg.name,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = if (bg.limitedTime) GoldenAmber else EmeraldMint,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "$timeBadge · Fondo",
            style = MaterialTheme.typography.labelSmall,
            color = if (bg.limitedTime) GoldenAmber else EmeraldMint,
          )
        }
      }

      CosmeticActionButton(
        priceCoins = bg.priceCoins.toInt(),
        owned = owned,
        equipped = equipped,
        canAfford = canAfford,
        tag = "bg_action_${bg.backgroundId}",
        onBuy = onBuy,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun BuiltInSkinCard(
  def: BuiltInSkinDef,
  sampleShape: com.example.game.BlockShape,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
) {
  val previewSkin =
    remember(def) {
      ActiveBlockSkin(id = def.id, style = def.style, palettes = def.palettes)
    }

  Surface(
    color = if (equipped) CardGlassElevated else CardGlass,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else SurfaceBoardBorder,
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("skin_card_${def.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = NightBgTop.copy(alpha = 0.7f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          PieceShapeCanvas(
            shape = sampleShape,
            cellSize = 20.dp,
            activeSkin = previewSkin,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = def.name,
          style = MaterialTheme.typography.titleLarge,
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

      CosmeticActionButton(
        priceCoins = def.priceCoins,
        exclusive = def.exclusive,
        owned = owned,
        equipped = equipped,
        canAfford = canAfford,
        tag = "skin_action_${def.id}",
        onBuy = onBuy,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun CustomSkinCard(
  skin: CustomSkin,
  bitmaps: List<androidx.compose.ui.graphics.ImageBitmap>,
  timeBadge: String,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
) {
  Surface(
    color = CardGlassElevated,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = if (equipped) 2.dp else 1.5.dp,
          color = if (equipped) EmeraldMint else RoyalViolet.copy(alpha = 0.65f),
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("skin_card_${skin.skinId}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = NightBgTop,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(64.dp),
      ) {
        val firstBmp = bitmaps.firstOrNull()
        if (firstBmp != null) {
          Image(
            bitmap = firstBmp,
            contentDescription = skin.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
          )
        } else {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(imageVector = Icons.Rounded.Palette, contentDescription = null, tint = RoyalViolet)
          }
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = skin.name,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = if (skin.limitedTime) GoldenAmber else EmeraldMint,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "$timeBadge · ${if (skin.packMode) "Pack ${bitmaps.size} bloques" else "1 foto"}",
            style = MaterialTheme.typography.labelSmall,
            color = if (skin.limitedTime) GoldenAmber else EmeraldMint,
          )
        }
      }

      CosmeticActionButton(
        priceCoins = skin.priceCoins.toInt(),
        owned = owned,
        equipped = equipped,
        canAfford = canAfford,
        tag = "skin_action_${skin.skinId}",
        onBuy = onBuy,
        onEquip = onEquip,
      )
    }
  }
}

@Composable
private fun CosmeticActionButton(
  priceCoins: Int,
  owned: Boolean,
  equipped: Boolean,
  canAfford: Boolean,
  tag: String,
  onBuy: () -> Unit,
  onEquip: () -> Unit,
  exclusive: Boolean = false,
) {
  when {
    equipped -> {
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
    }
    owned -> {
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
    exclusive -> {
      Surface(
        color = RoyalViolet.copy(alpha = 0.24f),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(
          text = "Cofres",
          style = MaterialTheme.typography.labelLarge,
          color = GoldenAmber,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        )
      }
    }
    else -> {
      Button(
        onClick = onBuy,
        enabled = canAfford,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = GoldenAmber,
            contentColor = NightBgTop,
            disabledContainerColor = CoralFlame.copy(alpha = 0.22f),
            disabledContentColor = TextSecondary,
          ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp).testTag(tag),
      ) {
        Icon(
          imageVector = Icons.Rounded.MonetizationOn,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = priceCoins.toString(),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

private fun formatRemainingDuration(remainingMs: Long): String {
  if (remainingMs <= 0L) return "Expirado"
  val totalMinutes = remainingMs / 60_000L
  val days = totalMinutes / (60L * 24L)
  val hours = (totalMinutes % (60L * 24L)) / 60L
  val mins = totalMinutes % 60L
  return when {
    days > 0 -> "${days}d ${hours}h"
    hours > 0 -> "${hours}h ${mins}m"
    else -> "${mins.coerceAtLeast(1)}m"
  }
}

@Composable
private fun CustomChestShopCard(
  chest: CustomChest,
  timeBadge: String?,
  canAfford: Boolean,
  onOpen: () -> Unit,
) {
  val gradientBrush = remember(chest.gradientStartHex, chest.gradientEndHex, chest.gradientDirection) {
    CustomChestCodec.gradientBrush(chest.gradientStartHex, chest.gradientEndHex, chest.gradientDirection)
  }
  val lootCount = remember(chest.lootItemsJson) {
    CustomChestCodec.decodeLootItems(chest.lootItemsJson).size
  }

  Surface(
    color = CardGlass,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier.fillMaxWidth()
        .border(2.dp, gradientBrush, RoundedCornerShape(22.dp)),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(gradientBrush, alpha = 0.22f)
          .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GradientChestArtwork(
        gradientStartHex = chest.gradientStartHex,
        gradientEndHex = chest.gradientEndHex,
        gradientDirection = chest.gradientDirection,
        imageBase64 = chest.imageBase64,
        size = 68.dp,
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = chest.name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (timeBadge != null) {
            Surface(
              color = CoralFlame.copy(alpha = 0.24f),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.border(1.dp, CoralFlame, RoundedCornerShape(8.dp)),
            ) {
              Text(
                text = "⏱ $timeBadge",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFD6DD),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
        Text(
          text = chest.subtitle.ifBlank { "$lootCount premios sorpresa · destellos especiales" },
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Button(
        onClick = onOpen,
        enabled = canAfford,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = GoldenAmber,
            contentColor = NightBgTop,
            disabledContainerColor = CoralFlame.copy(alpha = 0.22f),
            disabledContentColor = TextSecondary,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(48.dp).testTag("shop_open_custom_chest_${chest.chestId}"),
      ) {
        if (chest.priceCoins == 0L) {
          Text("Gratis", style = MaterialTheme.typography.labelLarge)
        } else {
          Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(chest.priceCoins.toString(), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

