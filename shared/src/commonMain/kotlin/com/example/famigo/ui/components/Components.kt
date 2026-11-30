package com.example.famigo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoType
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.ic_house
import famigo.shared.generated.resources.ic_sun
import famigo.shared.generated.resources.ic_users_round
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Screen frame: perspective switch row, scrolling content and optional bottom navigation. */
@Composable
fun FamigoScreen(
    perspective: String? = null,
    onSwitchPerspective: (() -> Unit)? = null,
    navSelected: NavTab? = null,
    onNav: (NavTab) -> Unit = {},
    scrollKey: Any? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().background(FamigoColors.Background).statusBarsPadding()) {
        if (perspective != null) PerspectiveSwitch(perspective, onSwitchPerspective)
        val scroll = rememberScrollState()
        LaunchedEffect(scrollKey) { scroll.scrollTo(0) }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            content = content,
        )
        bottomBar?.invoke()
        if (navSelected != null) BottomNav(navSelected, onNav)
        else if (bottomBar == null) Spacer(Modifier.navigationBarsPadding())
    }
}

/** "Nefeli · child" row from Figma; tapping switches between the parent and child view. */
@Composable
fun PerspectiveSwitch(label: String, onSwitch: (() -> Unit)?) {
    val onLongPress = LocalResearcherMenu.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label, style = FamigoType.Caption,
            modifier = Modifier.pointerInput(onLongPress) { detectTapGestures(onLongPress = { onLongPress?.invoke() }) },
        )
        if (onSwitch != null) {
            Text(
                "Switch view ⇄",
                style = FamigoType.Caption.copy(color = FamigoColors.Green, fontWeight = FontWeight.Bold),
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onSwitch).padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

/** Long-pressing the "name · role" label opens the researcher menu during a session. */
val LocalResearcherMenu = staticCompositionLocalOf<(() -> Unit)?> { null }

enum class NavTab(val label: String) { Home("Home"), MyDay("My Day"), Plan("Plan") }

@Composable
fun BottomNav(selected: NavTab, onSelect: (NavTab) -> Unit) {
    Column(Modifier.fillMaxWidth().background(FamigoColors.White)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(FamigoColors.Border))
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NavTab.entries.forEach { tab ->
                val active = tab == selected
                val icon = when (tab) {
                    NavTab.Home -> Res.drawable.ic_house
                    NavTab.MyDay -> Res.drawable.ic_sun
                    NavTab.Plan -> Res.drawable.ic_users_round
                }
                Column(
                    Modifier.weight(1f).height(58.dp).clip(RoundedCornerShape(18.dp))
                        .background(if (active) FamigoColors.GreenLight else FamigoColors.White)
                        .clickable { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    Image(
                        painterResource(icon), null, Modifier.size(21.dp),
                        colorFilter = ColorFilter.tint(if (active) FamigoColors.Green else FamigoColors.Muted),
                    )
                    Text(
                        tab.label,
                        style = FamigoType.Nav.copy(
                            color = if (active) FamigoColors.Green else FamigoColors.Muted,
                            fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun BackLink(text: String, onBack: () -> Unit, step: String? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("‹ $text", style = FamigoType.Link, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onBack))
        if (step != null) Text(step, style = FamigoType.SmallMuted)
    }
}

/** Five-segment meeting progress indicator. */
@Composable
fun StepIndicator(current: Int, total: Int = 5) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            Box(
                Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(5.dp))
                    .background(if (i < current) FamigoColors.Green else FamigoColors.Border),
            )
        }
    }
}

@Composable
fun TitleBlock(title: String, lead: String? = null) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = FamigoType.Title)
        if (lead != null) Text(lead, style = FamigoType.Lead)
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier.heightIn(min = 54.dp).clip(RoundedCornerShape(18.dp))
            .background(if (enabled) FamigoColors.Green else FamigoColors.Border)
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = FamigoType.Button.copy(color = if (enabled) FamigoColors.White else FamigoColors.Muted), textAlign = TextAlign.Center)
    }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier.fillMaxWidth(), onClick: () -> Unit) {
    Box(
        modifier.heightIn(min = 54.dp).clip(RoundedCornerShape(18.dp)).background(FamigoColors.White)
            .border(1.5.dp, FamigoColors.Green, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = FamigoType.Button, textAlign = TextAlign.Center)
    }
}

/** Small pill button, e.g. "Add Task". */
@Composable
fun PillButton(text: String, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(12.dp)).background(FamigoColors.GreenLight)
            .border(1.5.dp, FamigoColors.Green, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp),
    ) { Text(text, style = FamigoType.Small.copy(fontWeight = FontWeight.ExtraBold, color = FamigoColors.Green)) }
}

/** Rounded information card (radius 22, padding 18, gap 10). */
@Composable
fun InfoCard(
    color: Color = FamigoColors.White,
    border: BorderStroke? = if (color == FamigoColors.White) BorderStroke(1.dp, FamigoColors.Border) else null,
    radius: Dp = 22.dp,
    padding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    var m = modifier.fillMaxWidth().clip(shape).background(color)
    if (border != null) m = m.border(border, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(padding), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
fun Overline(text: String, color: Color = FamigoColors.Ink) = Text(text.uppercase(), style = FamigoType.Overline.copy(color = color))

@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier.fillMaxWidth(), color: Color = FamigoColors.Green) {
    Box(modifier.height(10.dp).clip(RoundedCornerShape(10.dp)).background(FamigoColors.Border)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(10.dp)).background(color))
    }
}

@Composable
fun ProgressSummary(label: String, fraction: Float) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(label, style = FamigoType.CardTitle)
        ProgressBar(fraction)
    }
}

/** Round 76dp portrait with a 100dp illustration offset by -12dp, as in Figma. */
@Composable
fun Portrait(image: DrawableResource, background: Color, size: Dp = 76.dp) {
    val scale = size / 76.dp
    Box(Modifier.size(size).clip(CircleShape).background(background)) {
        Image(
            painterResource(image), null, contentScale = ContentScale.FillBounds,
            modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).offset(x = (-12).dp * scale).requiredSize(100.dp * scale),
        )
    }
}

@Composable
fun Icon(image: DrawableResource, size: Dp, tint: Color? = null, modifier: Modifier = Modifier) {
    Image(painterResource(image), null, modifier.size(size), colorFilter = tint?.let { ColorFilter.tint(it) })
}

/** Icon tile used inside topic / activity rows (white when selected, yellow otherwise). */
@Composable
fun IconTile(image: DrawableResource, background: Color = FamigoColors.White, size: Dp = 40.dp, iconSize: Dp = 22.dp, tint: Color? = FamigoColors.Green) {
    Box(Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(background), contentAlignment = Alignment.Center) {
        Icon(image, iconSize, tint)
    }
}

@Composable
fun LabeledField(label: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = FamigoType.Overline)
        BasicTextField(
            value, onChange, singleLine = true, textStyle = FamigoType.Body,
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(RoundedCornerShape(16.dp))
                .background(FamigoColors.White).border(1.5.dp, FamigoColors.Border, RoundedCornerShape(16.dp)).padding(16.dp),
        )
    }
}

/** Radio/check circle used in selectable rows. */
@Composable
fun SelectionDot(selected: Boolean, size: Dp = 24.dp) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(if (selected) FamigoColors.Green else FamigoColors.White)
            .border(1.5.dp, if (selected) FamigoColors.Green else FamigoColors.Border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Text("✓", style = FamigoType.Small.copy(color = FamigoColors.White, fontWeight = FontWeight.Black))
    }
}

/** Selectable row card (meeting topics, activities, approaches). */
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = { SelectionDot(selected) },
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 66.dp).clip(shape)
            .background(if (selected) FamigoColors.GreenLight else FamigoColors.White)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) FamigoColors.Green else FamigoColors.Border, shape)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp), content = content)
        trailing()
    }
}

@Composable
fun RowScope.Gap(w: Dp) = Spacer(Modifier.width(w))
