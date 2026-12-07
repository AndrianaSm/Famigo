# Famigo

**Growing together through shared family routines.**

Famigo helps families move from *assigning* household tasks to *sharing* responsibilities.
At the centre of the app is a **Weekly Family Meeting**: parents and children talk about the coming week,
the child suggests and chooses tasks, and together they pick a shared offline family activity.
The parent records the agreed plan; the child then follows it in a simple **My Day** view with optional hints and positive feedback.

The app was built for the *User-Centered Design* course at the University of Fribourg (Autumn Semester 2026),
given by Prof. Denis Lalanne, by Group 11: Andriana Sima, Ashritha Minukuri and Vilas Harapanahalli.
It is a working implementation of our Figma prototype and includes an **experiment mode** used for our controlled evaluation.

## Project deliverables

| Deliverable | Where |
|---|---|
| **Final report** (ACM SIG format) | [`docs/report/UCD26_Group11_Sima_Minukuri_Harapanahalli.pdf`](docs/report/UCD26_Group11_Sima_Minukuri_Harapanahalli.pdf) · LaTeX source: [`famigo_report.tex`](docs/report/famigo_report.tex) |
| **Final presentation** | [`docs/presentation/Famigo_Final_Presentation.pdf`](docs/presentation/Famigo_Final_Presentation.pdf) · PowerPoint: [`UCD26_Group11_Sima_Minukuri_Harapanahalli.pptx`](docs/presentation/UCD26_Group11_Sima_Minukuri_Harapanahalli.pptx) |
| Milestone document (exploratory study, personas, design rationale, evaluation plan and results) | [`docs/milestones/Famigo_Milestones.pdf`](docs/milestones/Famigo_Milestones.pdf) |
| Intermediary presentation | [`docs/presentation/Famigo_Intermediary_Presentation.pdf`](docs/presentation/Famigo_Intermediary_Presentation.pdf) |
| Low-fidelity wireframes | First version with points and photo proof: [`01-early-wireframes-points.png`](docs/wireframes/01-early-wireframes-points.png) · revised version: [`02-revised-wireframes.png`](docs/wireframes/02-revised-wireframes.png) |
| **Evaluation data** (anonymised, 6 children) | [`docs/evaluation/data/famigo_all_participants.csv`](docs/evaluation/data/famigo_all_participants.csv) · column descriptions in [`docs/evaluation/README.md`](docs/evaluation/README.md) |
| Analysis script (reproduces the results table) | [`docs/evaluation/analysis.py`](docs/evaluation/analysis.py) |
| Figma prototype | [figma.com/design/nu9ymBAIc30ad62Jr6f33i/Famigo](https://www.figma.com/design/nu9ymBAIc30ad62Jr6f33i/Famigo) |
| Working app (this repository) | see [Running the app](#running-the-app) |

<p align="center">
  <img src="docs/screenshots/01-welcome.png" width="200" alt="Welcome screen">
  <img src="docs/screenshots/03-child-home.png" width="200" alt="Child family dashboard">
  <img src="docs/screenshots/04-my-day.png" width="200" alt="My Day">
  <img src="docs/screenshots/08-parent-home.png" width="200" alt="Parent dashboard">
</p>

---

## Features

**For the child**
- **Family dashboard** with the agreed plan, the shared family activity and the next planning session
- **My Day**: today's agreed tasks, what is done and what comes next
- **Task details** with *optional* illustrated hints, so children can work independently and still get help
- **Positive feedback** after completing a task, and a weekly **progress** view
- **Family planner** with the whole week

**For the parent**
- **Parent dashboard** with the agreed responsibilities and the family activity
- **Weekly Family Meeting** in five steps: discuss topics (or add your own) → choose *Points* or *No Points* →
  agree on points *or* choose a shared family activity → read and confirm the plan together
- **Weekly review** to look back before planning the next week

**Design principles**
- No photo proof, no public rankings, no stranger messaging, only the data needed for planning
- Short check-ins that send children back to offline life
- Two motivation approaches: individual points *or* a shared family goal

A small **"Switch view"** link at the top of each screen lets you see both the parent and the child perspective in the demo.

## Screenshots

### Getting started
| Welcome | Choose your role |
|:---:|:---:|
| <img src="docs/screenshots/01-welcome.png" width="230"> | <img src="docs/screenshots/02-role.png" width="230"> |

### Child experience
| Family dashboard | My Day | Optional hints |
|:---:|:---:|:---:|
| <img src="docs/screenshots/03-child-home.png" width="230"> | <img src="docs/screenshots/04-my-day.png" width="230"> | <img src="docs/screenshots/05-task-hints.png" width="230"> |

| Task completed | My progress |
|:---:|:---:|
| <img src="docs/screenshots/06-task-done.png" width="230"> | <img src="docs/screenshots/07-progress.png" width="230"> |

### Parent experience and Weekly Family Meeting
| Parent dashboard | Start the meeting | Discuss topics | Points or family goal |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/08-parent-home.png" width="200"> | <img src="docs/screenshots/09-meeting-start.png" width="200"> | <img src="docs/screenshots/10-meeting-topics.png" width="200"> | <img src="docs/screenshots/11-meeting-approach.png" width="200"> |

### Experiment mode
| Researcher setup | Condition B: tasks assigned | Simulated week |
|:---:|:---:|:---:|
| <img src="docs/screenshots/12-researcher-mode.png" width="230"> | <img src="docs/screenshots/13-condition-b-tasks.png" width="230"> | <img src="docs/screenshots/14-simulated-week.png" width="230"> |

---

## Experiment mode

Our evaluation tests Famigo's central design decision: **do children engage more with tasks they agreed on in a family meeting
than with tasks that are simply assigned?** The app contains everything needed to run this within-subject experiment.

Open it with **"Researcher mode"** at the bottom of the Welcome screen.

| Condition | What happens |
|---|---|
| **A · Meeting** | One of the three researchers plays the parent and runs the Weekly Family Meeting with the child: the child picks 4 of 6 tasks (or suggests their own) and a family activity. |
| **B · Assigned** | No discussion. The 4 tasks appear in the app: *"You have 4 new tasks"*. No family activity. |

Each condition is followed by the same steps, which the app guides:

1. **Simulated week (Monday–Friday):** each day shows the day's tasks and a short situation (e.g. *"You have football practice today"*); the child marks each task **Done** or **Later**
2. **2 minutes of free exploration** with a timer
3. **Smiley questionnaire** (five items, 1–5) and an optional **extra task** (yes / no)
4. **Researcher screen:** recall score (after a short distraction task), help requests and notes

The researcher setup suggests the **order of conditions** (A→B / B→A) and the **task set** (Set 1 / Set 2) for each new participant
so that both are counterbalanced. After the two conditions, the final questions (preferred way and why) are recorded.

Long-press the *"name · child"* label at the top during a session to open a small researcher menu
(log a help request, skip a day, or abort).

### Measured automatically

| Area | Metrics |
|---|---|
| Motivation | tasks Done (of 8), Later, untouched, postponed-then-done, extra task accepted |
| Usability | time and number of screens to reach *My Day*, wrong turns, hints opened |
| Free exploration | time spent in the app and screens visited |
| Questionnaire | five smiley ratings (enjoyment, opinion counted, own tasks, want to do, app easy) |
| Planning | meeting / assignment duration, number of tasks suggested by the child |

Recall (0–4), help requests, notes and the final answers are entered by the researcher in the app.

### Exporting the data

**Researcher mode → Saved data → Export CSV** opens the share sheet (Drive, e-mail, …) with one row per child per condition,
followed by the final answers. Data is stored only on the device, under participant codes; the child's first name is never saved.
Use **Delete all saved data** before starting real sessions to remove test runs.

---

## Evaluation results

We ran the experiment with **6 children aged 9–13** (within-subject, order and task sets counterbalanced).
Full details are in the report; the data and the analysis script are in [`docs/evaluation/`](docs/evaluation/).

| Measure | A · Meeting | B · Assignment | p |
|---|---|---|---|
| Tasks completed (of 8) | 7.17 | 7.00 | 0.74 |
| Extra task accepted (of 6) | 4 | 4 | 1.00 |
| Tasks recalled (of 4) | 3.17 | 3.50 | 0.47 |
| Mean of the 5 smiley ratings (post-hoc) | 4.13 | 3.73 | 0.012 |

*p: two-tailed paired-samples t-test (df = 5).*

- **Behaviour (H1–H3) did not differ.** Completion was close to the maximum in both conditions (in 6 of 12 sessions the child did all 8 tasks), a ceiling effect.
- **Feelings (H4) were partly supported.** All six children rated the meeting higher on average (combined score, p = 0.012), mainly for *"my opinion counted"* and *"these feel like my own tasks"*, but no single item differed significantly and the combined score was chosen post hoc.
- With six children and a combined score chosen after seeing the data, these results are **exploratory**: the meeting changed how children felt about their tasks, not (yet) what they did.

---

## Tech stack

- **Kotlin Multiplatform** with **Compose Multiplatform** (shared UI for Android and iOS)
- Material 3, Compose resources (vector illustrations converted from the Figma file, Nunito font)
- No backend and no network access: all state is local

```
shared/src/commonMain/kotlin/com/example/famigo/
├── App.kt                  root composable and screen routing
├── model/
│   ├── AppState.kt         navigation, family plan and experiment flow
│   ├── Experiment.kt       sessions, measurements and CSV export
│   └── Tasks.kt            demo plan, experiment task sets and hints
├── platform/               local storage and sharing (Android / iOS)
└── ui/
    ├── theme/              colours and typography from the Figma design
    ├── components/         cards, buttons, navigation and the family illustrations
    └── screens/            onboarding, parent, meeting, child and experiment screens
androidApp/                 Android entry point
iosApp/                     iOS entry point (Xcode project)
docs/
├── report/                 final report (PDF and LaTeX source)
├── presentation/           final and intermediary presentations
├── milestones/             milestone document (sections 1–10)
├── evaluation/             anonymised data and analysis script
├── wireframes/             low-fidelity wireframes (first and revised version)
└── screenshots/            screenshots used in this README
```

## Running the app

**Android**
- Open the project in **Android Studio** and run the `androidApp` configuration, or build from the command line:
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
  The APK is created in `androidApp/build/outputs/apk/debug/`.

**iOS**
- Open `iosApp/iosApp.xcodeproj` in **Xcode**, choose your team under *Signing & Capabilities*, select a simulator or iPhone and press *Run*.
- On iOS, *Export CSV* copies the data to the clipboard.

## Credits

- Design and research: Group 11 (Andriana Sima, Ashritha Minukuri, Vilas Harapanahalli), User-Centered Design, University of Fribourg
- Font: [Nunito](https://github.com/googlefonts/nunito) by The Nunito Project Authors, licensed under the SIL Open Font License 1.1 (see `shared/src/commonMain/composeResources/font/OFL.txt`)
