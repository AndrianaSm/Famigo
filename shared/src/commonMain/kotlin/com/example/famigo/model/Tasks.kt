package com.example.famigo.model

import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.ic_backpack
import famigo.shared.generated.resources.ic_clapperboard
import famigo.shared.generated.resources.ic_cooking_pot
import famigo.shared.generated.resources.ic_dices_sm
import famigo.shared.generated.resources.ic_footprints
import famigo.shared.generated.resources.ic_heart_handshake
import famigo.shared.generated.resources.ic_house
import famigo.shared.generated.resources.ic_leaf
import famigo.shared.generated.resources.ic_paw_print
import famigo.shared.generated.resources.ic_puzzle
import famigo.shared.generated.resources.ic_sun
import famigo.shared.generated.resources.ic_trees
import famigo.shared.generated.resources.ic_utensils
import org.jetbrains.compose.resources.DrawableResource

/** One optional hint shown on the Task Details screen. */
data class Hint(val title: String, val text: String, val art: HintArt = HintArt.Icon)

/** Figma has illustrated hints for table setup; other tasks use their icon. */
enum class HintArt { Icon, CountPlaces, PlatesCutlery, WaterGlass }

data class TaskDef(
    val id: String,
    val title: String,
    val purpose: String,
    val icon: DrawableResource,
    val hints: List<Hint>,
    val thanks: String,
    val owner: String = "child",
    val schedule: String = "",
    val points: Int = 2,
)

data class Activity(val id: String, val title: String, val subtitle: String, val icon: DrawableResource)

val Activities = listOf(
    Activity("games", "Board-game night", "Nefeli + Melina's choice", Res.drawable.ic_dices_sm),
    Activity("walk", "Family walk", "Fresh air and a good conversation", Res.drawable.ic_footprints),
    Activity("cook", "Cooking together", "Make something delicious", Res.drawable.ic_cooking_pot),
    Activity("movie", "Movie night", "Pick a story together", Res.drawable.ic_clapperboard),
    Activity("outdoor", "Outdoor activity", "A park, a ball, a little adventure", Res.drawable.ic_trees),
)

/** Discussion topics from the Figma meeting step 2. */
data class Topic(val id: String, val title: String, val subtitle: String, val icon: DrawableResource, val points: Int)

val Topics = listOf(
    Topic("household", "Household responsibilities", "Meals, our home and shared spaces", Res.drawable.ic_house, 3),
    Topic("routines", "Personal routines", "A calmer start to the day", Res.drawable.ic_sun, 2),
    Topic("school", "School preparation", "What helps mornings feel easier?", Res.drawable.ic_backpack, 1),
    Topic("family", "Helping with family activities", "Make space for doing things together", Res.drawable.ic_puzzle, 2),
    Topic("pets", "Caring for pets", "Food, water and a little love", Res.drawable.ic_paw_print, 3),
)

private val tableHints = listOf(
    Hint("Count our places", "How many people are eating tonight?", HintArt.CountPlaces),
    Hint("Plates & cutlery", "A plate, fork and spoon for each place.", HintArt.PlatesCutlery),
    Hint("Add water glasses", "One glass at each place.", HintArt.WaterGlass),
)

/** The demo family plan shown in the Figma prototype (Nefeli & Melina, 2–8 Nov). */
object DemoPlan {
    val school = TaskDef(
        "school", "Get ready for school", "A calm start makes the whole morning easier.", Res.drawable.ic_backpack,
        listOf(
            Hint("Check tomorrow's timetable", "Which books and notebooks do you need?"),
            Hint("Pack the night before", "Put the bag by the door when it's ready."),
            Hint("Snack and water bottle", "Fill your bottle in the morning."),
        ),
        "You started the day ready to go.", schedule = "Nefeli · School mornings", points = 2,
    )
    val table = TaskDef(
        "table", "Help set the table", "Make a welcoming place for us to enjoy dinner together.", Res.drawable.ic_utensils,
        tableHints, "You helped make dinner feel like family time. Thank you for your part.",
        schedule = "Nefeli · Tue & Thu", points = 4,
    )
    val cook = TaskDef("cook", "Cook dinner", "", Res.drawable.ic_cooking_pot, emptyList(), "", owner = "parent", schedule = "Melina · Mon / Wed / Fri")
    val pet = TaskDef("pet", "Care for our pet", "", Res.drawable.ic_paw_print, emptyList(), "", owner = "together", schedule = "Together · Weekend")

    val all = listOf(school, table, cook, pet)

    /** Child occurrences Mon–Fri: school every weekday, table on Tue & Thu (7 in total, as in Figma). */
    val childSchedule: List<List<String>> = listOf(
        listOf("school"), listOf("school", "table"), listOf("school"), listOf("school", "table"), listOf("school"),
    )
}

/** The two experiment task sets (similar difficulty, one per condition). */
enum class TaskSet(val label: String) { Set1("Set 1"), Set2("Set 2") }

object ExperimentTasks {
    private fun t(id: String, title: String, purpose: String, icon: DrawableResource, hints: List<Hint>, thanks: String) =
        TaskDef(id, title, purpose, icon, hints, thanks)

    val set1 = listOf(
        t("s1_table", "Set the table for dinner", "Make a welcoming place for everyone to eat together.", Res.drawable.ic_utensils,
            tableHints + Hint("Forks and knives", "Forks on the left, knives on the right."),
            "You helped make dinner feel like family time."),
        t("s1_pet", "Feed the pet", "Our pet counts on us for food and water.", Res.drawable.ic_paw_print,
            listOf(Hint("Fill the food bowl", "Use the scoop: one scoop is enough."), Hint("Check the water bowl too", "Fresh water every day.")),
            "Our pet says thank you!"),
        t("s1_desk", "Tidy your desk", "A tidy desk makes homework easier.", Res.drawable.ic_puzzle,
            listOf(Hint("Books in one pile", "Biggest at the bottom."), Hint("Pens in the box", "Throw away any rubbish.")),
            "Your desk is ready for your next idea."),
        t("s1_bag", "Pack your school bag", "Tomorrow morning will be calmer.", Res.drawable.ic_backpack,
            listOf(Hint("Check tomorrow's timetable first", "Which books do you need?"), Hint("Pencil case and water bottle", "Put the bag by the door.")),
            "You're ready for tomorrow."),
        t("s1_recycling", "Take out the recycling", "Helping our home and the planet.", Res.drawable.ic_leaf,
            listOf(Hint("Paper, plastic, glass", "Each goes in its own bin."), Hint("Close the lid", "Wash your hands afterwards.")),
            "Thanks for helping our home and the planet."),
        t("s1_fold", "Fold your clean clothes", "Clean clothes, ready to wear.", Res.drawable.ic_house,
            listOf(Hint("T-shirts first", "Fold them in half, then again."), Hint("Put them away", "Same kind of clothes together.")),
            "Your clothes are ready to wear."),
    )

    val set2 = listOf(
        t("s2_clear", "Clear the table after dinner", "Helping the kitchen get tidy after we eat.", Res.drawable.ic_utensils,
            listOf(Hint("Scrape the plates", "Leftovers in the bin or compost."), Hint("Then stack them", "Carry a few at a time.")),
            "The kitchen thanks you!"),
        t("s2_plants", "Water the plants", "Our plants need a little care to grow.", Res.drawable.ic_trees,
            listOf(Hint("Feel the soil first", "Only water if the soil feels dry."), Hint("A little at a time", "Stop when the soil looks dark.")),
            "Our plants can keep growing, like you."),
        t("s2_bed", "Make your bed", "A tidy room feels calmer.", Res.drawable.ic_house,
            listOf(Hint("Straighten the sheet", "Pull it smooth."), Hint("Then the duvet, then the pillow", "It doesn't have to be perfect.")),
            "Your room looks calm and cosy."),
        t("s2_clothes", "Prepare your clothes for tomorrow", "Mornings are easier when you're ready.", Res.drawable.ic_sun,
            listOf(Hint("Check the weather first", "Warm or cool clothes?"), Hint("Lay them on your chair", "Socks too!")),
            "Tomorrow morning will be easier."),
        t("s2_dishwasher", "Empty the dishwasher", "Clean dishes back where they belong.", Res.drawable.ic_cooking_pot,
            listOf(Hint("Cutlery first", "Into the drawer by type."), Hint("Ask for help with high shelves", "Safety first.")),
            "Everything is back in its place."),
        t("s2_laundry", "Sort the laundry by colour", "Helping the washing go smoothly.", Res.drawable.ic_heart_handshake,
            listOf(Hint("Lights and darks", "Two piles."), Hint("Check the pockets", "Nothing left inside!")),
            "Thanks for helping with the washing."),
    )

    fun tasks(set: TaskSet) = if (set == TaskSet.Set1) set1 else set2
    fun extraTask(set: TaskSet) = if (set == TaskSet.Set1) "Help carry the groceries" else "Help prepare a snack for the family"

    /** Day plan for the 4 chosen tasks: Mon t1 t2 · Tue t3 t4 · Wed t1 · Thu t2 t3 · Fri t4 (8 in total). */
    fun schedule(ids: List<String>): List<List<String>> = listOf(
        listOf(ids[0], ids[1]), listOf(ids[2], ids[3]), listOf(ids[0]), listOf(ids[1], ids[2]), listOf(ids[3]),
    )
}

val WeekDays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
val WeekDates = listOf("2 Nov", "3 Nov", "4 Nov", "5 Nov", "6 Nov")

fun daySituation(day: Int, activity: Activity?): String = when (day) {
    0 -> "You have football practice after school today."
    1 -> "A normal day at home."
    2 -> "Your friend invited you over this afternoon."
    3 -> "You have a test tomorrow."
    else -> if (activity != null) "Family time this evening: ${activity.title}!" else "It's Friday. The weekend is almost here."
}
