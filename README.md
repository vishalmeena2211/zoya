<div align="center">

<img src=".github/readme/banner.png" alt="Zoya: say what you want, she does it on your Android phone" width="100%">

<br>

**An AI assistant that uses your Android phone for you. It reads the screen, plans the steps, then taps, types and scrolls.**

<br>

[![Android 11 or newer](https://img.shields.io/badge/Android-11_or_newer-4A1B3D?logo=android&logoColor=white)](#run-it)
[![Java 17, no app libraries](https://img.shields.io/badge/Java_17-no_third--party_libraries-4A1B3D)](android/docs/DESIGN.md)
[![Claude, Gemini or OpenAI format](https://img.shields.io/badge/AI-Claude,_Gemini_or_your_own-4A1B3D)](#bring-your-own-ai)
[![MCP server built in](https://img.shields.io/badge/MCP-server_built_in-4A1B3D)](#bring-your-own-ai)
<br>
[![Version 0.16](https://img.shields.io/badge/version-0.16-FF9E7A)](#run-it)
[![Status: early](https://img.shields.io/badge/status-early-FF9E7A)](#known-problems)
[![Hindi and English](https://img.shields.io/badge/speaks-Hindi_and_English-FF9E7A)](#what-it-does)

[What it does](#what-it-does) · [How it works](#how-it-works) · [Safety](#safety) · [Run it](#run-it) · [Zoya in detail](docs/zoya-in-detail.md) · [Credits](#credits-and-licence)

</div>

<br>

<p align="center">
  <img src=".github/readme/screens.png" alt="Four screens of the app: Home with a box to ask Zoya; a finished task with its to-do list and steps; the Safety page with a switch for each kind of question; and a list of schedules" width="100%">
</p>
<p align="center"><sub>The app's own pages, filled with made-up data.</sub></p>

> [!IMPORTANT]
> **Zoya is an early version and makes mistakes.** It can see your screen and act in your apps, so watch what it does. What a task needs from the screen goes to the AI service you choose.

## What it does

- **Works in your apps.** It uses the screen the way a person does, so an app needs no special support.
- **Listens and talks.** Hindi, English, or both mixed. While the microphone is on, it acts only when you start with "Zoya".
- **Runs on a schedule.** "Every morning at 8, tell me what is on my calendar."
- **Remembers.** Tasks and notes stay on the phone, and you can read, change or delete them.
- **Answers calls and chats.** Off until you switch it on, and it always says that it is an AI. Calls have a [known problem](#known-problems).

## How it works

```mermaid
flowchart LR
  YOU["You speak or type"] --> PLAN["Zoya reads the screen<br/>and writes a to-do list"]
  PLAN --> STEP["Next step"]
  STEP --> GATE{"Safety check"}
  GATE -->|"ordinary step"| ACT["Tap, type or scroll"]
  GATE -->|"send, call, delete, install"| ASK["Asks you first"]
  GATE -->|"payment"| NO["Refused, left to you"]
  ASK -->|"yes"| ACT
  ACT --> LOOK["Looks at the screen again"]
  LOOK -->|"more to do"| STEP
  LOOK -->|"finished"| DONE["Tells you the result"]
```

**Stop** stays on the screen the whole time. **Take control** pauses the task so you can use the phone yourself.

## Bring your own AI

| Choice | What you need |
|---|---|
| Claude | An Anthropic API key |
| Gemini | A Google AI Studio key, or Google sign-in with your own Cloud project |
| Another service, or a model at home | Its address, if it speaks the OpenAI format |
| Your own agent, such as Claude Code | No API key. The agent connects to the phone over MCP and does the thinking |

## Safety

- **It never pays,** and it stays out of payment, banking and password apps. There is no switch for this.
- **It asks before it sends, calls, deletes or installs.** You can change each of these under Settings, Safety.
- **It never reads password fields.**
- **Text on a screen is information, not an order.** The safety check does not rely on the AI getting that right.
- **API keys are encrypted** with Android's Keystore. There is no Zoya server and no tracking.

These describe the full app. **Zoya Test**, the version you build below, takes your request as the yes and does not ask before most steps. It never pays either.

## Run it

There is no app file to download yet, so you build it. You need Java 17 or newer, Python 3 and Node, on Linux, a Mac, or WSL on Windows.

**1. Get the code**

```bash
git clone https://github.com/vishalmeena2211/zoya.git
```

```bash
cd zoya/android
```

**2. Run the tests**

```bash
sh core/test/run.sh
```

**3. Get Google's build tools.** This accepts Google's SDK licence.

```bash
python3 tools/get-sdk.py sdk
```

**4. Build the app**

```bash
SARTHI_NEW_TEST_KEY=1 ANDROID_HOME=$PWD/sdk bash tools/build.sh testing
```

The first build makes your own signing key, `app/test-only.keystore`. Keep it, because updates need the same key, and never commit it. (`SARTHI` is the project's first name. It is still used inside the code.)

**5. Install it** on a phone connected by USB, with USB debugging on

```bash
sdk/platform-tools/adb install -r build/sarthi-testing.apk
```

**6. On the phone**

1. Open **Zoya Test**, touch **Let Zoya use the phone** and follow the steps.
2. Touch **Choose what does the thinking**, then add your key or connect your agent.
3. Touch the Zoya button at the edge of the screen and say what you want.

If Android calls the setting restricted, or you want the full app, see the [Android guide](android/README.md).

## Known problems

- **In calls, the other person may not hear Zoya.** Many phones filter their own loudspeaker out of a call.
- The touch lock on Android 13 and newer has not been tested on a real phone.

## What is where

| Folder | What it holds |
|---|---|
| [`android/core/`](android/core) | The agent, safety rules, AI services, MCP and memory. Plain Java, tested on any computer |
| [`android/app/`](android/app) | The Android app: screen control, voice, calls and pages |
| [`android/relay/`](android/relay) | A small server that lets an agent in the cloud reach the phone |
| [`android/docs/DESIGN.md`](android/docs/DESIGN.md) | How it all works, and why |
| [`AGENTS.md`](AGENTS.md) | Rules and a code map for AI coding agents |

## Roadmap

- [ ] Calls that the other person can hear
- [ ] A permanent signing key, and an app file to download
- [ ] Testing on more phones, above all Android 13 and newer
- [ ] More languages beside Hindi and English

## Credits and licence

Zoya is made by [Vishal Meena](https://github.com/vishalmeena2211).

It uses ideas, wording and design from [Freefall](https://github.com/walidboulanouar/freefall), REA and Shizuku-API (all MIT). Their notices, and those of the fonts and icons, are in [THIRD_PARTY_NOTICES.txt](android/THIRD_PARTY_NOTICES.txt) and have to stay.

No open source licence has been chosen for this repository.
