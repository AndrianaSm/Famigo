package com.example.famigo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.famigo.model.AppState
import com.example.famigo.model.Perspective
import com.example.famigo.model.Screen
import com.example.famigo.ui.components.BackLink
import com.example.famigo.ui.components.FamigoScreen
import com.example.famigo.ui.components.Icon
import com.example.famigo.ui.components.InfoCard
import com.example.famigo.ui.components.LabeledField
import com.example.famigo.ui.components.Overline
import com.example.famigo.ui.components.Portrait
import com.example.famigo.ui.components.PrimaryButton
import com.example.famigo.ui.components.SecondaryButton
import com.example.famigo.ui.components.TableScene
import com.example.famigo.ui.components.TitleBlock
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoType
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.melina_portrait
import famigo.shared.generated.resources.nefeli_portrait
import famigo.shared.generated.resources.sprout
import androidx.compose.ui.unit.Dp

@Composable
fun WelcomeScreen(app: AppState) = FamigoScreen {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Res.drawable.sprout, 38.dp)
        Text("famigo", style = FamigoType.Title.copy(fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = (-2).sp, color = FamigoColors.Green))
    }
    TableScene(height = Dp(290f), melinaTop = 96f, nefeliTop = 106f)
    Text("Little moments.\nGrowing together.", style = FamigoType.Title)
    Text("Growing together through shared family routines.", style = FamigoType.Body)
    InfoCard(color = FamigoColors.Yellow) {
        Text("From assigning tasks to sharing responsibilities.", style = FamigoType.CardTitle)
        Text("Make room for every voice, a little independence and more time together.", style = FamigoType.Small)
    }
    PrimaryButton("Get Started") { app.go(Screen.Role) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Plan here. Grow together out there.", style = FamigoType.SmallMuted)
        Text(
            "Researcher mode",
            style = FamigoType.SmallMuted.copy(color = Color(0xFF9AA59F)),
            modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { app.go(Screen.ResearcherSetup) },
        )
    }
}

@Composable
fun RoleScreen(app: AppState) = FamigoScreen {
    BackLink("Welcome", { app.back() })
    TitleBlock("A family has\nmany voices.", "How would you like to begin? Everyone gets a say.")
    RoleCard(
        color = FamigoColors.Peach, portraitBg = FamigoColors.Peach, parent = true,
        title = "Parent", meet = "Meet Melina · 41",
        text = "Create a family space and plan with your child, not for them.",
    ) {
        PrimaryButton("I'm a Parent · Create a Family") { app.perspective = Perspective.Parent; app.go(Screen.CreateFamily) }
    }
    RoleCard(
        color = FamigoColors.Lavender, portraitBg = FamigoColors.Lavender, parent = false,
        title = "Child", meet = "Meet Nefeli · 10",
        text = "Bring your ideas, choose together and try things your way.",
    ) {
        SecondaryButton("I'm a Child · Join a Family") { app.perspective = Perspective.Child; app.go(Screen.JoinFamily) }
    }
    Text("Just exploring? A small demo switch later lets you see both perspectives.", style = FamigoType.SmallMuted)
}

@Composable
private fun RoleCard(color: Color, portraitBg: Color, parent: Boolean, title: String, meet: String, text: String, action: @Composable () -> Unit) {
    InfoCard(color = color, radius = 26.dp, padding = 22.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Portrait(if (parent) Res.drawable.melina_portrait else Res.drawable.nefeli_portrait, portraitBg)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = FamigoType.CardTitle)
                    Text(meet, style = FamigoType.Small)
                }
            }
            Text(text, style = FamigoType.Body)
            action()
        }
    }
}

@Composable
fun CreateFamilyScreen(app: AppState) {
    var created by remember { mutableStateOf(false) }
    FamigoScreen {
        BackLink("Choose your role", { app.back() })
        TitleBlock("Your little\nfamily space.", "Melina, give your family a name that feels like home.")
        TableScene(height = Dp(190f), melinaTop = 8f, nefeliTop = 10f)
        LabeledField("Family name", app.familyName) { app.familyName = it }
        PrimaryButton("Create Family") { created = true }
        if (created) {
            InfoCard(color = FamigoColors.GreenLight) {
                Overline("Example · Family created")
                Text("Invite Nefeli with this example invitation code.", style = FamigoType.Body)
                Text("FAM726", style = FamigoType.Title.copy(fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = 7.sp, color = FamigoColors.Green))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton("Copy code", Modifier.weight(1f)) {}
                    SecondaryButton("Share code", Modifier.weight(1f)) {}
                }
                Text("Share privately with your family, not publicly. This is a sample code, not a live invitation.", style = FamigoType.SmallMuted)
            }
            PrimaryButton("Go to Family") { app.perspective = Perspective.Parent; app.reset(Screen.ParentHome) }
        }
    }
}

@Composable
fun JoinFamilyScreen(app: AppState) {
    var code by remember { mutableStateOf("FAM726") }
    FamigoScreen {
        BackLink("Choose your role", { app.back() })
        TitleBlock("Your family\nis right here.", "Hi, ${app.childName}! Use the code Melina shared with you.")
        LabeledField("Your name", app.childName) { app.childName = it }
        LabeledField("Family invitation code", code) { code = it }
        InfoCard(color = FamigoColors.GreenLight) {
            Overline("Family preview · Example")
            Text(app.familyName, style = FamigoType.CardTitle)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Portrait(Res.drawable.melina_portrait, FamigoColors.Peach)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Melina is here", style = FamigoType.CardTitle)
                    Text("A place for your ideas and your choices, too.", style = FamigoType.Small)
                }
            }
        }
        PrimaryButton("Join the Family") { app.perspective = Perspective.Child; app.reset(Screen.ChildHome) }
        Text("Not your family? Check the code together before joining.", style = FamigoType.SmallMuted)
    }
}
