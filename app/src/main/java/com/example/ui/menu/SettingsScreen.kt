package com.example.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CoralFlame
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.SurfaceBoard
import com.example.ui.theme.SurfaceBoardBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
  displayName: String,
  musicEnabled: Boolean,
  sfxEnabled: Boolean,
  comboMusicScaleEnabled: Boolean = true,
  hapticsEnabled: Boolean,
  feedbackMessage: String? = null,
  onClearFeedback: () -> Unit = {},
  onToggleMusic: () -> Unit,
  onToggleSfx: () -> Unit,
  onToggleComboMusicScale: () -> Unit = {},
  onToggleHaptics: () -> Unit,
  onResetProgress: () -> Unit,
  onDeleteAllData: () -> Unit,
  onSignOut: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var showGuideDialog by remember { mutableStateOf(false) }
  var showResetProgressDialog by remember { mutableStateOf(false) }
  var showDeleteAllDialog by remember { mutableStateOf(false) }

  LaunchedEffect(feedbackMessage) {
    if (feedbackMessage != null) {
      delay(3000L)
      onClearFeedback()
    }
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
          .widthIn(max = 560.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("settings_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.game_back),
            tint = TextPrimary,
          )
        }
        Text(
          text = stringResource(R.string.menu_settings),
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
        )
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

      // Section 1: Audio & Haptics
      SectionTitle(stringResource(R.string.settings_audio_section))
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(22.dp)),
      ) {
        Column {
          SettingSwitchRow(
            icon = Icons.Rounded.MusicNote,
            iconTint = GoldenAmber,
            label = stringResource(R.string.settings_music),
            checked = musicEnabled,
            onCheckedChange = { onToggleMusic() },
            testTag = "settings_music_switch",
          )
          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
          SettingSwitchRow(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            iconTint = ElectricCyan,
            label = stringResource(R.string.settings_sfx),
            checked = sfxEnabled,
            onCheckedChange = { onToggleSfx() },
            testTag = "settings_sfx_switch",
          )
          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
          SettingSwitchRow(
            icon = Icons.Rounded.MusicNote,
            iconTint = EmeraldMint,
            label = stringResource(R.string.settings_combo_scale),
            subtitle = stringResource(R.string.settings_combo_scale_subtitle),
            checked = comboMusicScaleEnabled,
            onCheckedChange = { onToggleComboMusicScale() },
            testTag = "settings_combo_scale_switch",
          )
          HorizontalDivider(color = SurfaceBoardBorder.copy(alpha = 0.6f))
          SettingSwitchRow(
            icon = Icons.Rounded.Vibration,
            iconTint = ElectricCyan,
            label = stringResource(R.string.settings_haptics),
            checked = hapticsEnabled,
            onCheckedChange = { onToggleHaptics() },
            testTag = "settings_haptics_switch",
          )
        }
      }

      // Section 2: Help
      SectionTitle(stringResource(R.string.settings_help_section))
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(22.dp))
            .clickable { showGuideDialog = true }
            .testTag("settings_guide_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(24.dp),
            )
            Text(
              text = stringResource(R.string.menu_how_to_play),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
          )
        }
      }

      // Section 3: Progreso y datos (Resetear progreso + Borrar TODO)
      SectionTitle("Progreso y datos")
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, CoralFlame.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = { showResetProgressDialog = true },
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(50.dp)
                .testTag("settings_reset_progress_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = null,
              tint = GoldenAmber,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Resetear progreso",
              style = MaterialTheme.typography.labelLarge,
              color = GoldenAmber,
            )
          }

          Button(
            onClick = { showDeleteAllDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .height(50.dp)
                .testTag("settings_delete_all_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteForever,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Borrar TODO",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // Section 4: Account
      SectionTitle(stringResource(R.string.settings_account_section))
      Surface(
        color = CardGlass,
        shape = RoundedCornerShape(22.dp),
        modifier =
          Modifier.fillMaxWidth()
            .border(1.5.dp, SurfaceBoardBorder, RoundedCornerShape(22.dp)),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_signed_in_as, displayName),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
          )
          OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = null,
              tint = CoralFlame,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.menu_sign_out),
              style = MaterialTheme.typography.labelLarge,
              color = CoralFlame,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (showGuideDialog) {
    AlertDialog(
      onDismissRequest = { showGuideDialog = false },
      containerColor = SurfaceBoard,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = {
        Text(
          text = stringResource(R.string.guide_title),
          style = MaterialTheme.typography.headlineMedium,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(stringResource(R.string.guide_step_1), style = MaterialTheme.typography.bodyLarge)
          Text(stringResource(R.string.guide_step_2), style = MaterialTheme.typography.bodyLarge)
          Text(stringResource(R.string.guide_step_3), style = MaterialTheme.typography.bodyLarge)
          Text(stringResource(R.string.guide_step_4), style = MaterialTheme.typography.bodyLarge)
        }
      },
      confirmButton = {
        Button(
          onClick = { showGuideDialog = false },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ElectricCyan,
              contentColor = NightBgTop,
            ),
        ) {
          Text(stringResource(R.string.guide_close), style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }

  if (showResetProgressDialog) {
    AlertDialog(
      onDismissRequest = { showResetProgressDialog = false },
      containerColor = SurfaceBoard,
      titleContentColor = GoldenAmber,
      textContentColor = TextSecondary,
      icon = {
        Icon(imageVector = Icons.Rounded.RestartAlt, contentDescription = null, tint = GoldenAmber, modifier = Modifier.size(32.dp))
      },
      title = {
        Text(
          text = "¿Resetear progreso?",
          style = MaterialTheme.typography.headlineMedium,
        )
      },
      text = {
        Text(
          text = "Solo se reiniciará a 0 tu mejor puntuación personal. Conservarás tus skins, efectos, fondos, monedas y niveles completados.",
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showResetProgressDialog = false
            onResetProgress()
          },
          colors = ButtonDefaults.buttonColors(containerColor = GoldenAmber, contentColor = NightBgTop),
          modifier = Modifier.testTag("confirm_reset_progress_button"),
        ) {
          Text("Resetear récord", style = MaterialTheme.typography.labelLarge)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetProgressDialog = false }) {
          Text("Cancelar", color = TextPrimary)
        }
      },
    )
  }

  if (showDeleteAllDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteAllDialog = false },
      containerColor = SurfaceBoard,
      titleContentColor = CoralFlame,
      textContentColor = TextSecondary,
      icon = {
        Icon(imageVector = Icons.Rounded.Warning, contentDescription = null, tint = CoralFlame, modifier = Modifier.size(36.dp))
      },
      title = {
        Text(
          text = "ADVERTENCIA: Borrar TODO",
          style = MaterialTheme.typography.headlineMedium,
        )
      },
      text = {
        Text(
          text = "¡Atención! Esta acción es irreversible y eliminará TODAS tus skins compradas, efectos, fondos, monedas, cofres, niveles de aventura y todos tus puntajes (incluyendo el ranking mundial).",
          style = MaterialTheme.typography.bodyLarge,
          color = TextPrimary,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteAllDialog = false
            onDeleteAllData()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CoralFlame, contentColor = TextPrimary),
          modifier = Modifier.testTag("confirm_delete_all_button"),
        ) {
          Text("Sí, borrar TODO", style = MaterialTheme.typography.labelLarge)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteAllDialog = false }) {
          Text("Cancelar", color = ElectricCyan)
        }
      },
    )
  }
}

@Composable
private fun SectionTitle(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = TextSecondary,
    modifier = Modifier.padding(horizontal = 4.dp),
  )
}

@Composable
private fun SettingSwitchRow(
  icon: ImageVector,
  iconTint: Color,
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
  subtitle: String? = null,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 18.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(24.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        if (subtitle != null) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = NightBgTop,
          checkedTrackColor = ElectricCyan,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}
