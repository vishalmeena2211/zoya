<div align="center">

<img src=".github/readme/banner.png" alt="Zoya: say what you want, she does it on your Android phone" width="100%">

<br>

**An open source AI assistant that uses your Android phone for you.**<br>
It reads the screen, plans the steps, then taps, types and scrolls.

[![Licence: MIT](https://img.shields.io/badge/licence-MIT-FF9E7A)](LICENSE)
[![Version 0.18](https://img.shields.io/badge/version-0.18_early-FF9E7A)](#roadmap)
[![Android 11 or newer](https://img.shields.io/badge/Android-11_or_newer-4A1B3D?logo=android&logoColor=white)](#build-it)
[![Java, no third-party libraries](https://img.shields.io/badge/Java-no_third--party_libraries-4A1B3D)](android/docs/DESIGN.md)
[![Contributions welcome](https://img.shields.io/badge/contributions-welcome-4A1B3D)](#contributing)

[Build it](#build-it) · [How it works](#how-it-works) · [Contributing](#contributing) · [Roadmap](#roadmap) · [More detail](docs/zoya-in-detail.md)

</div>

<img src=".github/readme/screens.png" alt="Four screens of the app: Home with a box to ask Zoya; a finished task with its to-do list and steps; the Safety page with a switch for each kind of question; and a list of schedules" width="100%">

## Why Zoya

- **Works in your apps.** It uses the screen like a person does, so apps need no special support.
- **Your choice of AI.** Claude, Gemini or any service in the OpenAI format, with your own key. Or connect an agent such as Claude Code over MCP, with no key.
- **No Zoya server, no tracking.** Tasks and notes stay on the phone. What a task needs from the screen goes to the AI you choose.
- **Speaks Hindi and English,** also mixed.
- **Never pays,** and never reads password fields.

> [!IMPORTANT]
> Zoya is an early version and makes mistakes. It can see your screen and act in your apps, so watch what it does.

## How it works

```mermaid
flowchart LR
  YOU["You speak or type"] --> PLAN["Reads the screen,<br/>plans the steps"]
  PLAN --> GATE{"Safety check"}
  GATE -->|"ordinary step"| ACT["Tap, type or scroll"]
  GATE -->|"send, call, delete"| ASK["Asks you first"]
  GATE -->|"payment"| NO["Left to you"]
  ASK -->|"yes"| ACT
  ACT -->|"more to do"| PLAN
  ACT -->|"finished"| DONE["Tells you the result"]
```

## Build it

There is no app file to download yet. You need Java 17 or newer, Python 3 and Node, on Linux, a Mac, or WSL on Windows. The third command downloads Google's build tools and accepts their licence.

```bash
git clone https://github.com/vishalmeena2211/zoya.git
cd zoya/android
python3 tools/get-sdk.py sdk
SARTHI_NEW_TEST_KEY=1 ANDROID_HOME=$PWD/sdk bash tools/build.sh testing
sdk/platform-tools/adb install -r build/sarthi-testing.apk
```

Then open **Zoya Test** on the phone and follow its steps. Keep `app/test-only.keystore`, because updates need the same key.

> [!WARNING]
> **Zoya Test** does not ask before most steps, unlike the full app in the diagram. The [Android guide](android/README.md) covers both, and what to do if Android blocks a setting.

## Contributing

Bug reports, ideas and pull requests are welcome. [Open an issue](https://github.com/vishalmeena2211/zoya/issues) first for anything large.

1. Read the [code map and rules](android/AGENTS.md). They are for people and AI agents alike.
2. Put logic in `core/` where you can, with a test. It runs on any computer, no phone needed.
3. Run the tests from `android/`: `sh core/test/run.sh`
4. In the pull request, say what you tried and what you did not.

| Folder | What it holds |
|---|---|
| [`android/core/`](android/core) | The agent, safety rules, AI services, MCP and memory, in plain Java |
| [`android/app/`](android/app) | The Android app: screen control, voice, calls and pages |
| [`android/relay/`](android/relay) | A small server that lets an agent in the cloud reach the phone |
| [`android/docs/DESIGN.md`](android/docs/DESIGN.md) | How it all works, and why |

## Roadmap

Good places to help:

- [ ] **Calls:** the other person may not hear Zoya (known problem)
- [ ] Testing on more phones, above all the touch lock on Android 13 and newer
- [ ] A permanent signing key, and an app file to download
- [ ] More languages beside Hindi and English

## Licence

[MIT](LICENSE) © 2026 [Vishal Meena](https://github.com/vishalmeena2211)

Zoya uses ideas, wording and design from [Freefall](https://github.com/walidboulanouar/freefall), REA and Shizuku-API, all MIT. Their notices, and those of the fonts and icons, are in [THIRD_PARTY_NOTICES.txt](android/THIRD_PARTY_NOTICES.txt) and have to stay.
