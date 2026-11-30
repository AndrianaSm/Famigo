package com.example.famigo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.famigo.model.Activity
import com.example.famigo.model.HintArt
import com.example.famigo.model.TaskDef
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoType
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.ic_add
import famigo.shared.generated.resources.ic_dices
import famigo.shared.generated.resources.ic_minus
import famigo.shared.generated.resources.melina_portrait
import famigo.shared.generated.resources.nefeli_full
import famigo.shared.generated.resources.nefeli_portrait
import famigo.shared.generated.resources.step_count
import famigo.shared.generated.resources.step_plates
import org.jetbrains.compose.resources.painterResource

/** Yellow "OUR TIME TOGETHER" card. */
@Composable
fun ActivityCard(activity: Activity, when_: String = "Saturday 7 Nov · 18:30 · Everyone joins", overline: String = "OUR TIME TOGETHER") {
    InfoCard(color = FamigoColors.Yellow) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (activity.id == "games") Icon(Res.drawable.ic_dices, 30.dp) else Icon(activity.icon, 30.dp, tint = FamigoColors.Green)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(overline, style = FamigoType.Overline)
                Text(activity.title, style = FamigoType.CardTitle)
            }
        }
        Text(when_, style = FamigoType.Small)
        Text("Shared goal only · no points. Time together is never earned or locked.", style = FamigoType.SmallMuted)
    }
}

/** White responsibility row used by the planner and the weekly agreement. */
@Composable
fun ResponsibilityCard(task: TaskDef, subtitle: String = task.schedule) {
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(task.icon, 22.dp, tint = FamigoColors.Green)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(task.title, style = FamigoType.CardTitle)
                if (subtitle.isNotBlank()) Text(subtitle, style = FamigoType.SmallMuted)
            }
        }
    }
}

/** "THE WEEK AT A GLANCE" strip. */
@Composable
fun WeekAtGlance(days: List<Triple<String, String, String>>, legend: String) {
    InfoCard(color = FamigoColors.Sky) {
        Overline("The week at a glance")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            days.forEach { (letter, date, codes) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(FamigoColors.White).padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(letter, style = FamigoType.Caption)
                    Text(date, style = FamigoType.CardTitle.copy(fontWeight = FontWeight.Black, fontSize = 16.sp))
                    Text(codes, style = FamigoType.Caption.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = FamigoColors.Green))
                }
            }
        }
        Text(legend, style = FamigoType.Small)
    }
}

/** Lavender individual-points card ("16 / 20 stars"). */
@Composable
fun StarsCard(
    name: String,
    stars: Int,
    goal: Int,
    goalTitle: String? = "Choose a new book",
    note: String? = "Chosen by Nefeli, agreed with Melina",
    detail: String? = null,
    controls: Boolean = false,
) {
    InfoCard(color = FamigoColors.Lavender) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(72.dp, 100.dp).clip(RoundedCornerShape(24.dp)).background(FamigoColors.Lavender)) {
                Image(
                    painterResource(Res.drawable.nefeli_full), null, contentScale = ContentScale.FillBounds,
                    modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).offset((-17).dp, 3.dp).requiredSize(100.dp, 170.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(name, style = FamigoType.CardTitle)
                if (goalTitle != null) Text(goalTitle, style = FamigoType.Body)
                if (note != null) Text(note, style = FamigoType.SmallMuted)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text("$stars / $goal stars", style = FamigoType.Title.copy(fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = 0.sp))
            if (stars > 0) Text("${stars * 100 / goal}%", style = FamigoType.Link)
        }
        ProgressBar(stars / goal.toFloat())
        if (detail != null) Text(detail, style = FamigoType.Small)
        if (controls) {
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Text("Edit Goal", style = FamigoType.Link)
                Text("Discuss Reward", style = FamigoType.Link)
            }
        }
    }
}

/** "Both voices say yes" consent card. */
@Composable
fun ConsentCard(childName: String) {
    InfoCard(color = FamigoColors.GreenLight) {
        Text("Both voices say yes", style = FamigoType.CardTitle)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Portrait(Res.drawable.nefeli_portrait, FamigoColors.Lavender)
            Text("✓ $childName: “I chose these and I'm comfortable with the plan.”", style = FamigoType.Body, modifier = Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Portrait(Res.drawable.melina_portrait, FamigoColors.Peach)
            Text("✓ Melina: “I agree too. We can ask for help or change it together.”", style = FamigoType.Body, modifier = Modifier.weight(1f))
        }
    }
}

/** Small illustrated hint tile (64×60) from the Task Details screen. */
@Composable
fun HintArtTile(art: HintArt, task: TaskDef) {
    when (art) {
        HintArt.CountPlaces -> Image(painterResource(Res.drawable.step_count), null, Modifier.size(64.dp, 60.dp))
        HintArt.PlatesCutlery -> Image(painterResource(Res.drawable.step_plates), null, Modifier.size(64.dp, 60.dp))
        HintArt.WaterGlass -> Box(Modifier.size(64.dp, 60.dp).clip(RoundedCornerShape(15.dp)).background(FamigoColors.Yellow)) {
            Box(Modifier.offset(20.dp, 11.dp).size(26.dp, 37.dp).clip(RoundedCornerShape(5.dp)).background(FamigoColors.Sky).border(2.dp, Color(0xFF7FA8BC), RoundedCornerShape(5.dp)))
            Box(Modifier.offset(23.dp, 27.dp).size(20.dp, 17.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF9AC9DD)))
        }
        HintArt.Icon -> Box(Modifier.size(64.dp, 60.dp).clip(RoundedCornerShape(15.dp)).background(FamigoColors.Yellow), contentAlignment = Alignment.Center) {
            Icon(task.icon, 28.dp, tint = FamigoColors.Green)
        }
    }
}

/** Plus · value · minus stepper used to agree on task points. */
@Composable
fun PointsStepper(value: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(FamigoColors.White).border(1.5.dp, FamigoColors.Border, CircleShape)
                .clickable { onChange((value + 1).coerceAtMost(9)) },
            contentAlignment = Alignment.Center,
        ) { Image(painterResource(Res.drawable.ic_add), "More points", Modifier.size(18.dp)) }
        Text(value.toString(), style = FamigoType.SmallMuted, modifier = Modifier.width(32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(FamigoColors.White).border(1.5.dp, FamigoColors.Border, CircleShape)
                .clickable { onChange((value - 1).coerceAtLeast(0)) },
            contentAlignment = Alignment.Center,
        ) { Image(painterResource(Res.drawable.ic_minus), "Fewer points", Modifier.requiredSize(32.dp)) }
    }
}

@Composable
fun SceneHeight(h: Int) = Box(Modifier.height(h.dp))
