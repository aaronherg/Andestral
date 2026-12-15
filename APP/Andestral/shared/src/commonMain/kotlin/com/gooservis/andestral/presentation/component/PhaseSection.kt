package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.MarronEnd
import com.gooservis.andestral.ui.theme.MoradoStart
import com.gooservis.andestral.ui.theme.PrimaryText
import com.gooservis.andestral.ui.theme.SecondaryText

@Composable
fun PhaseSection(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Row (modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(MoradoStart, MarronEnd)
                    )
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PrimaryText
            )

            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = SecondaryText
            )

            content()
        }
    }
}