# Zoya for Android

The Android app. The other platforms are in the [main README](../README.md).

It needs Android 11 or newer. Test version 0.20 builds and runs.

## What it does on Android

- **Works in your apps:** taps, types, scrolls, draws and zooms, and shows each touch and the plan while it works. The screen is locked for your touches until you press **Take control**. **Stop** is always in the same place.
- **Listens and talks:** hands-free, with the phone's own voice, Azure or Gemini.
- **Thinks with the AI you choose:** Claude, Gemini, any service in the OpenAI format, or your own AI agent over MCP with no API key.
- **Remembers:** tasks, notes and conversations stay on the phone in SQLite. API keys are encrypted by Android's Keystore.
- **Calls and chats:** can answer calls and messages for you and always says that it is an AI. Off until you switch it on.
- **Websites:** studies a page and keeps the site's calls as tools it can use again.

Two apps come from the same code. **Zoya Test** runs tasks straight through. Neither version ever pays. **Zoya** also asks before it sends, calls, deletes or installs.

## Known problems

- **In calls the other person may not hear Zoya.** Seen on a real phone with version 0.13: the loudspeaker is on and Zoya talks, but nothing reaches the other side. To be fixed later.
- On Android 13 and newer the touch lock works in a newer way that has not been tested on a phone yet.

## What is where

| Folder | What it holds |
|---|---|
| `core/` | Plain Java without Android: the agent, safety rules, AI services, MCP, memory and website tools. Runs and is tested on any computer. |
| `app/` | The Android app: screen control, voice, calls, notifications and the pages. |
| `relay/` | A small Node.js server, so that an agent in the cloud can reach the phone. |
| `tools/` | Fetches Google's SDK parts and builds the app without Gradle. |
| `docs/DESIGN.md` | How it all works and why. |
| `AGENTS.md` | What an AI agent has to know before it changes the code. |

## Test and build

```sh
sh core/test/run.sh                      # tests; needs Java 17+, Python 3 and Node
python3 tools/get-sdk.py sdk             # Google's SDK parts; by fetching them you accept Google's licence
ANDROID_HOME=$PWD/sdk bash tools/build.sh testing
```

The app is then in `build/sarthi-testing.apk`. With Android Studio or Gradle 8.14, use `gradle assembleTrialRelease`. It needs a test key first:

```sh
keytool -genkeypair -keystore app/test-only.keystore -storepass sarthi-test -keypass sarthi-test -alias test -dname "CN=Zoya test only" -keyalg RSA -keysize 2048 -validity 10000 -storetype PKCS12
```

**Signing.** No key is in this repository. The test build looks for `app/test-only.keystore`, or the file named in `SARTHI_TEST_KEYSTORE`. Set `SARTHI_NEW_TEST_KEY=1` to make a new one. Android installs an update only when it has the same key as the app on the phone. For the production app set `SARTHI_KEYSTORE`, `SARTHI_KEY_ALIAS` and `SARTHI_KEY_PASSWORD`.

## Install it

There is no app file to download yet. Build it as described above, then copy the file to the phone or install it with `adb install -r`.

1. Open the file on the phone and allow installs from that app when Android asks.
2. Open **Zoya** and follow the steps on its first page.
3. If Android says the setting is restricted: App info, three dots, **Allow restricted settings**, then switch on accessibility again.

**Zoya Test** installs the same way, from your own build. It is a separate app, so both can be on one phone.

If Google Play Protect says **App blocked to protect your device**: in some countries it blocks every app from a browser, chat or file manager that can use accessibility or read notifications. Zoya needs both. Installing from a computer with `adb install -r` may work. That has not been tried on a phone with that block.

## Privacy

There is no Zoya server and no tracking. What a task needs from the screen goes to the AI service you chose, and what is spoken to Zoya goes to the speech service in use. With the wake word on, the microphone is on while the screen is on. A small model on the phone listens for "Zoya", and only a sentence with her name in it, or one she is waiting for, goes to that service. Password fields are never read.

## Licences

Zoya's own code is under the [MIT licence](../LICENSE). The parts that others wrote or inspired, with their licences, are in `THIRD_PARTY_NOTICES.txt`, and those notices have to stay.
