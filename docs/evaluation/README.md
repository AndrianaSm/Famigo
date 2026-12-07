# Controlled evaluation: materials and data

This folder contains everything from the controlled evaluation described in the report
([`../report/UCD26_Group11_Sima_Minukuri_Harapanahalli.pdf`](../report/UCD26_Group11_Sima_Minukuri_Harapanahalli.pdf)).

| File | What it is |
|---|---|
| [`data/famigo_all_participants.csv`](data/famigo_all_participants.csv) | Anonymised results of all 6 children (12 sessions, one row per child per condition), combined from the CSV files that each researcher exported from the app's experiment mode; the child's age was asked during the session and added by hand |
| [`analysis.py`](analysis.py) | Script that reproduces every number in the results table of the report (Python 3, standard library only) |

## Study in short

- **Question:** do children engage more with tasks they agreed on in a family meeting than with tasks that are simply assigned?
- **Design:** within-subject, 6 children aged 9–13, every child tried both conditions.
  - **A · Meeting:** one of the three researchers plays the parent; the child picks 4 of 6 tasks (or suggests their own) and a shared family activity.
  - **B · Assigned:** no discussion; the app shows *"You have 4 new tasks"*.
- **Per condition:** simulated school week (Monday–Friday, 8 task occasions, *Done* or *Later*), 2 minutes of free exploration,
  five smiley ratings (1–5), an optional extra task (yes/no), a 4-minute distraction task and a recall question.
- **Counterbalancing:** 3 children started with A, 3 with B; two task sets of similar difficulty were rotated.
- **Analysis:** means and two-tailed paired-samples t-tests (within-group design, df = 5); for the yes/no extra task, yes = 1 and no = 0. With 6 children, all results are exploratory.

## Reproducing the results

```bash
cd docs/evaluation
python3 analysis.py
```

| Measure | A · Meeting | B · Assignment | p |
|---|---|---|---|
| Tasks completed (of 8) | 7.17 | 7.00 | 0.74 |
| Extra task accepted (of 6) | 4 | 4 | 1.00 |
| Tasks recalled (of 4) | 3.17 | 3.50 | 0.47 |
| Mean of the 5 smiley ratings (post-hoc) | 4.13 | 3.73 | 0.012 |

All six children gave the meeting a higher average rating, mainly for *"my opinion counted"* and *"these feel like my own tasks"*.
Completion, extra-task acceptance and recall did not differ (ceiling effect: in 6 of 12 sessions the child completed all 8 tasks).

## Data dictionary

Children are identified only by participant codes (P01–P06). Names were never stored by the app and were removed from the free-text notes.

| Column | Meaning |
|---|---|
| `participant` | Participant code (P01–P06) |
| `age` | Age of the child in years |
| `order` | Order of conditions: `AB` (meeting first) or `BA` (assignment first) |
| `position` | `1` = first condition of the session, `2` = second |
| `condition` | `A` = Weekly Family Meeting, `B` = simple assignment |
| `task_set` | Task set used in this condition (`Set1` or `Set2`) |
| `started_at` | Start time of the condition (UTC) |
| `tasks` | The four tasks of the week (`custom_*` = a task the child suggested) |
| `child_suggestions` | Number of tasks the child suggested in the meeting |
| `planning_s` | Duration of the meeting (A) or of the assignment hand-over (B), in seconds |
| `time_to_my_day_s` | Seconds until the child first reached *My Day* |
| `steps_to_my_day` | Screen changes before the child first reached *My Day* |
| `wrong_turns` | Of those screen changes, the ones to a screen other than the home screen or *My Day* |
| `done_of_8` | Task occasions marked *Done* (main behavioural measure, 0–8) |
| `later` | Task occasions marked *Later* |
| `untouched` | Task occasions neither marked *Done* nor *Later* |
| `later_then_done` | Tasks first postponed and then completed |
| `hints_opened` | Number of optional hints opened |
| `free_time_s` | Seconds spent in the free exploration (maximum 120) |
| `free_screens_count`, `free_screens` | Number of different screens, and the sequence of screens, visited during the free exploration |
| `r_enjoyed` … `r_app_easy` | Smiley ratings 1–5: *I enjoyed planning my tasks this way*, *I felt that my opinion counted*, *These feel like my own tasks*, *I want to do these tasks*, *Using the app was easy* |
| `extra_task` | Whether the child accepted the optional extra task (`yes` / `no`) |
| `recall_0_4` | Tasks correctly recalled after the distraction task (0–4) |
| `help_requests` | Times the child asked the researcher for help |
| `notes` | Short observation notes of the researcher |
| `preferred`, `more_motivated`, `why`, `more_fun` | Final questions after both conditions (only P01 and P02 answered); `first:A` means the first condition, which was A |
