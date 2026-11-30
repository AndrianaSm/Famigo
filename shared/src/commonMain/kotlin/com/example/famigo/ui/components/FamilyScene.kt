package com.example.famigo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.famigo.ui.theme.FamigoColors
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.backdrop_circle_peach
import famigo.shared.generated.resources.backdrop_circle_yellow
import famigo.shared.generated.resources.dinner_plate
import famigo.shared.generated.resources.dot_a
import famigo.shared.generated.resources.dot_b
import famigo.shared.generated.resources.flourish
import famigo.shared.generated.resources.game_piece_a
import famigo.shared.generated.resources.game_piece_b
import famigo.shared.generated.resources.grass_sprig
import famigo.shared.generated.resources.nefeli_cheer
import famigo.shared.generated.resources.play_ball
import famigo.shared.generated.resources.steam
import famigo.shared.generated.resources.tomato
import famigo.shared.generated.resources.tree_crown
import famigo.shared.generated.resources.helping_hand
import famigo.shared.generated.resources.melina_full
import famigo.shared.generated.resources.nefeli_full
import famigo.shared.generated.resources.sun
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val SceneWidth = 364.dp

/**
 * Illustration canvas laid out in Figma coordinates (364dp wide) and scaled to the
 * available width, so the hand-placed shapes keep their proportions on any phone.
 */
@Composable
fun SceneCanvas(height: Dp, background: Color, content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val s = maxWidth / SceneWidth
        Box(Modifier.fillMaxWidth().height(height * s).clip(RoundedCornerShape(26.dp)).background(background)) {
            Box(
                Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(SceneWidth, height)
                    .graphicsLayer { scaleX = s; scaleY = s; transformOrigin = TransformOrigin(0f, 0f) },
                content = content,
            )
        }
    }
}

/** Places a drawable at Figma (x, y) with its Figma size. */
@Composable
fun BoxScope.Art(res: DrawableResource, x: Number, y: Number, w: Number, h: Number) {
    Image(
        painterResource(res), null, contentScale = ContentScale.FillBounds,
        modifier = Modifier.align(Alignment.TopStart).wrapContentSize(Alignment.TopStart, unbounded = true).offset(x.toFloat().dp, y.toFloat().dp).requiredSize(w.toFloat().dp, h.toFloat().dp),
    )
}

/** Places a plain rounded rectangle at Figma (x, y). */
@Composable
fun BoxScope.Block(x: Number, y: Number, w: Number, h: Number, color: Color, radius: Number = 0, rotation: Float = 0f, border: Color? = null) {
    var m = Modifier.align(Alignment.TopStart).wrapContentSize(Alignment.TopStart, unbounded = true).offset(x.toFloat().dp, y.toFloat().dp).requiredSize(w.toFloat().dp, h.toFloat().dp)
    if (rotation != 0f) m = m.rotate(rotation)
    val shape = RoundedCornerShape(radius.toFloat().dp)
    m = m.clip(shape).background(color)
    if (border != null) m = m.border(2.dp, border, shape)
    Box(m)
}

enum class TableProps { Planner, Dinner, Cooking, GameBoard, None }

/** Nefeli and Melina standing outside (child Family Dashboard). */
@Composable
fun OutdoorScene() {
    SceneCanvas(190.dp, FamigoColors.Sky) {
        Art(Res.drawable.backdrop_circle_peach, 48, 16, 260, 220)
        Block(0, 158, 364, 42, Color(0xFFC9DEBE))
        Art(Res.drawable.sun, 294, 24, 34, 34)
        Block(41, 67, 12, 120, Color(0xFFA97855))
        Art(Res.drawable.tree_crown, 6, 16, 84, 104)
        Art(Res.drawable.melina_full, 204, 8, 100, 170)
        Art(Res.drawable.nefeli_full, 72, 10, 100, 170)
        Art(Res.drawable.grass_sprig, 303.21f, 158, 21.5852f, 21.6401f)
        Art(Res.drawable.play_ball, 132, 157, 24, 24)
    }
}

/** Nefeli cheering (Task Completion). */
@Composable
fun CheerScene() {
    SceneCanvas(280.dp, FamigoColors.Yellow) {
        Art(Res.drawable.backdrop_circle_yellow, 48, 16, 260, 220)
        Block(0, 248, 364, 42, FamigoColors.Floor)
        Art(Res.drawable.sun, 294, 24, 34, 34)
        Art(Res.drawable.nefeli_cheer, 130, 96, 100, 170)
        Art(Res.drawable.dot_a, 72, 118, 9, 9)
        Art(Res.drawable.dot_b, 272, 56, 12, 12)
        Art(Res.drawable.flourish, 63, 40, 34, 34)
    }
}

/**
 * Nefeli and Melina at the family table (Welcome, Create a Family, My Day…).
 * Coordinates follow the Figma frames; [tableTop] anchors the table, props and arms.
 */
@Composable
fun TableScene(
    height: Dp,
    background: Color = FamigoColors.GreenLight,
    tableTop: Float = height.value - 77f,
    melinaTop: Float,
    nefeliTop: Float,
    props: TableProps = TableProps.Planner,
    backdrop: Boolean = true,
) {
    SceneCanvas(height, background) {
        if (backdrop) Art(Res.drawable.backdrop_circle_peach, 48, 16, 260, 220)
        Block(0, height.value - 32f, 364, 42, FamigoColors.Floor)
        Art(Res.drawable.sun, 294, 24, 34, 34)
        Art(Res.drawable.melina_full, 204, melinaTop, 100, 170)
        Art(Res.drawable.nefeli_full, 72, nefeliTop, 100, 170)
        Block(285, tableTop + 21, 13, 54, FamigoColors.TableLeg, 4)
        Block(66, tableTop + 21, 13, 54, FamigoColors.TableLeg, 4)
        Block(44, tableTop, 276, 26, FamigoColors.Table, 13)
        when (props) {
            TableProps.Planner -> {
                Block(120, tableTop - 26, 112, 29, Color.White, 7)
                listOf(131, 150, 169, 188, 207).forEachIndexed { i, x ->
                    Block(x, tableTop - 18, 12, 12, if (i % 2 == 0) FamigoColors.Yellow else FamigoColors.Coral, 3)
                }
            }
            TableProps.Dinner -> {
                Block(177, tableTop - 27, 21, 29, FamigoColors.Sky, 5, border = Color(0xFF89ACC0))
                Art(Res.drawable.dinner_plate, 220, tableTop - 11, 57, 17)
                Art(Res.drawable.dinner_plate, 93, tableTop - 11, 57, 17)
            }
            TableProps.Cooking -> {
                Art(Res.drawable.steam, 172f, tableTop - 66.83f, 36.001f, 25.6994f)
                Block(145, tableTop - 26, 94, 8, FamigoColors.Coral, 4)
                Block(157, tableTop - 35, 70, 36, FamigoColors.Coral, 12)
                Block(99, tableTop + 2, 48, 8, FamigoColors.Yellow, 4)
                Block(119, tableTop - 19, 5, 10, FamigoColors.Green, 3)
                Art(Res.drawable.tomato, 111, tableTop - 13, 23, 19)
            }
            TableProps.GameBoard -> {
                Block(132, tableTop - 20, 106, 24, FamigoColors.Lavender, 8)
                listOf(215 to -26, 197 to -18, 179 to -26, 161 to -18, 143 to -26).forEach { (x, dy) ->
                    Art(if (dy == -26) Res.drawable.game_piece_a else Res.drawable.game_piece_b, x, tableTop + dy, 9, 12)
                }
            }
            TableProps.None -> Unit
        }
        // Reaching arms (rotated ±16° inside their Figma bounding boxes) and hands.
        Box(Modifier.align(Alignment.TopStart).offset(232.14.dp, (tableTop - 26).dp).requiredSize(40.387.dp, 23.932.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.requiredSize(38.dp, 14.dp).rotate(16f).clip(RoundedCornerShape(8.dp)).background(FamigoColors.Skin))
        }
        Box(Modifier.align(Alignment.TopStart).offset(121.dp, (tableTop - 36.03f).dp).requiredSize(42.309.dp, 24.483.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.requiredSize(40.dp, 14.dp).rotate(-16f).clip(RoundedCornerShape(8.dp)).background(FamigoColors.Skin))
        }
        Art(Res.drawable.helping_hand, 231, tableTop - 17, 24, 14)
        Art(Res.drawable.helping_hand, 141, tableTop - 15, 24, 14)
    }
}

@Composable
fun SceneSpacer(size: Dp) = Box(Modifier.size(size))
