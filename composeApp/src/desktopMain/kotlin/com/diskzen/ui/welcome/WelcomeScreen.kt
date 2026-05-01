package com.diskzen.ui.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.resources.Res
import com.diskzen.resources.app_name
import com.diskzen.resources.app_tagline
import com.diskzen.resources.welcome_primary_action
import com.diskzen.resources.welcome_safety_note
import com.diskzen.resources.welcome_secondary_action
import com.diskzen.ui.theme.DZ
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview

/**
 * P-01 欢迎页 (PRD 4.2). 主界面尚未选中目录时居中卡片.
 *
 * 主按钮 → onChooseFolder
 * 次按钮 → onScanHome (扫描 ~)
 */
@Composable
fun WelcomeScreen(
    onChooseFolder: () -> Unit,
    onScanHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DZ.ContentBg)
            .clip(RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(40.dp),
        ) {
            // Logo (Blurple 圆角方块, 内嵌白方块)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(elevation = 14.dp, shape = RoundedCornerShape(16.dp), clip = false)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DZ.Blurple),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Color.White),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(Res.string.app_name),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DZ.Text,
                letterSpacing = (-0.5).sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.app_tagline),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = DZ.TextMuted,
            )
            Spacer(Modifier.height(28.dp))

            PrimaryButton(stringResource(Res.string.welcome_primary_action), onChooseFolder)
            Spacer(Modifier.height(10.dp))
            SecondaryButton(stringResource(Res.string.welcome_secondary_action), onScanHome)

            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(Res.string.welcome_safety_note),
                fontSize = 11.sp,
                color = DZ.TextFaint,
            )
        }
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DZ.Blurple)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(10.dp), clip = false)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SecondaryButton(label: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
        Text(label, color = DZ.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

// ────────── Preview ──────────
@Preview
@Composable
private fun WelcomeScreenPreview() {
    Box(modifier = Modifier.size(720.dp, 540.dp).background(DZ.Bg)) {
        WelcomeScreen(onChooseFolder = {}, onScanHome = {})
    }
}
