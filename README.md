<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmDailyRewards: one reward a day from a calendar" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-daily-rewards/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-daily-rewards%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-daily-rewards/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-daily-rewards/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmDailyRewards** gives players one reward a day from a calendar. Each claim moves the player one day along;
missing a day ends the streak and starts the calendar again at day one. Every day can give each rank its own
reward. Days, the window and every line a player reads are plain files you can change, in seven languages.

One jar, nothing else required. The shipped rewards use vanilla commands and experience; Vault, PlayerPoints,
EcoBits, Treasury and LuckPerms are used when you name them.

**[Download](https://github.com/UXPLIMA/uxm-daily-rewards/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmdailyrewards)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-daily-rewards/issues)**

## What it does

### A calendar to come back to

<img src="docs/images/calendar.jpg" alt="The daily rewards calendar with day 7 hovered, showing its reward and that it is not yet due" width="100%">

Players open the calendar with `/dailyrewards`. Each day is claimed, ready, waiting or locked. A claim holds the
player off for 24 hours, and the streak survives another 24 after that; both are settings. After the last day the
calendar starts again while the streak keeps counting.

### A file per day

`days/<number>.conf` holds one day: its icon and the action lines it runs, such as a console command, an item, money,
a message, a title, a sound or particles. A rank can get its own reward on any day, from LuckPerms groups or plain
permission nodes.

### Reminders

A player with a reward waiting is reminded shortly after they join. Every claim ends with a sound and particles on
top of the day's reward. `%uxmdailyrewards_streak%` and `%uxmdailyrewards_day%` show progress anywhere
PlaceholderAPI reaches.

## Install

Download `uxmDailyRewards-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-daily-rewards/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
Progress is kept in SQLite, MySQL, MariaDB or PostgreSQL. More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmdailyrewards).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
