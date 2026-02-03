This repo includes:

- The original starter Blackjack implementation in `src/` (default package).
- A complete **text-based Blackjack card-counting practice tool** in `src/practice/` (package `practice`).

## Run the practice tool (recommended)

Requirements: Java 18+ (works on Java 17+ as well).

Compile:

```bash
mkdir -p out
javac -d out $(find src/practice -name "*.java")
```

Run:

```bash
java -cp out practice.BlackjackPractice
```

Optional: disable ANSI colors:

```bash
java -DnoColor=true -cp out practice.BlackjackPractice
```

## What it supports

- 6-deck shoe with a cut card + reshuffle
- Hi-Lo counting (running count; true count shown on-demand and at end of each round)
- Full round flow: betting → dealing → player turns → dealer rules (H17 by default) → resolution/payout
- Chips + support for **doubling** and **splitting**
- 5 players total: **1 human + 4 bots** (dealer not included)