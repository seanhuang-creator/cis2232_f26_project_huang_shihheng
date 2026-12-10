# PEIFOA 2026 Tackle Penalty Tracker

An app for PEIFOA officials to track tackle penalties and view team discipline.

For each penalty, it will keep track of which teams played, which team was penalized, which referee made the call, and how much impact the penalty had.

Officials will be able to see team discipline based on total impact score, and run reports by referee / team or by impact score range.

## Demo Video

[Sprint 5 Demo Video](PASTE_YOUR_VIDEO_LINK_HERE)

## Development Team

BA / Business Client: Jake Henderson

Developer: Sean Huang

Project Manager / QA: Jonathan Dumaguing

## Fields

| Name | Data Type | Description |
| --- | --- | --- |
| id | int | Unique id for the penalty. |
| homeTeam | String | Name of the home team. |
| awayTeam | String | Name of the away team. |
| date | String | Game date (yyyy-MM-dd). |
| penalty | String | Infraction type. |
| quarter | int | Quarter (1-4). |
| penalizedTeam | String | Team that committed the penalty. |
| offendingPlayer | int | Player number who committed the penalty. |
| ageDivision | String | Age division (e.g. AFL, U18, U15). |
| referee | String | Official who made the call. |
| impactScore | double | Calculated impact score. |

## Calculation

Impact Score = Severity x Quarter Multiplier

### Severity

| Infraction Category | Base Score | Example Penalties |
| --- | --- | --- |
| Mouth Guard Warning | 0.5 | Mouth Guard Warning |
| Minor | 1.0 | Offside, Procedure, No Yards, Time Count Violation, Illegal Formation, Illegal Kick Out of Bounds, Intentional Grounding |
| Moderate | 2.0 | Holding, Illegal Use of Hands, Illegal Block in the Back, Tandem Buck Block, Objectionable Conduct, Default |
| Pass Interference | 3.0 | Pass Interference |
| Safety Related | 5.0 | Unnecessary Roughness, Personal Foul |

### Quarter Multiplier

| Quarter | Multiplier |
| --- | --- |
| Q1 | 1.0x |
| Q2 | 1.25x |
| Q3 | 1.5x |
| Q4 | 2.0x |

### Examples

| Penalty | Quarter | Calculation | Impact Score |
| --- | --- | --- | --- |
| Offside | Q1 | 1.0 x 1.0 | 1.0 |
| Holding | Q2 | 2.0 x 1.25 | 2.5 |
| Pass Interference | Q3 | 3.0 x 1.5 | 4.5 |
| Personal Foul | Q4 | 5.0 x 2.0 | 10.0 |

## Report

### Home Page

On the home page, teams are displayed in order of total impact score (sorted in descending order).

A chart displays total impact score by penalized team. A time range filter is available: All, 1 Year, 6 Months, 3 Months, 1 Month.

### Report 1: Referee / Team Report

Select a name from the dropdown and get a list of all penalties for
