<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/brand/sarthi-logo-dark.svg">
    <img src="docs/brand/sarthi-logo-light.svg" alt="Sarthi, AI voice assistant and phone agent for Android, by Vishal Meena" width="380">
  </picture>
</p>

<p align="center">
  <b>Vishal Meena</b>: <a href="https://github.com/vishalmeena2211">GitHub</a>
</p>

<p align="center">
  <a href="#use-cases">Use cases</a> · <a href="#download">Download</a> · <a href="#use-the-source-code-step-by-step">Use the source code</a> · <a href="#similar-products-and-alternatives">Alternatives</a> · <a href="#what-comes-next">What comes next</a>
</p>

# Sarthi by Vishal Meena: AI voice assistant and phone agent for Android

Sarthi is an **AI agent that uses your phone for you**. Tell it what you want, and it looks at the screen, plans the steps and does them: taps, typing and scrolling. It floats over your apps, shows what it is doing, and **Stop** is always there.

Looking for an **OpenAI Skydive alternative**? Sarthi brings the same idea to Android phones, with the AI you choose.

It thinks with the AI you choose: Claude, Gemini, any service in the OpenAI format, or your own AI agent over MCP (Model Context Protocol) with no API key.

## The idea

Phones are full of apps, and each one makes you learn its buttons. Sarthi turns that around: you say what you want, and it finds the buttons.

- **It works where you are.** It floats over your apps and reads the screen that is open, so "send hi" with a chat open means that chat.
- **It works in apps that offer no connection to AI,** because it uses the screen the way a person does.
- **You choose the brain.** Use your own key for Claude, Gemini or another service, or let an AI agent that you already have do the thinking over MCP.
- **You can watch it and stop it.** The plan and every touch are shown, and **Stop** is always in the same place.
- **It remembers on your device.** Tasks, notes and conversations are kept there, not on a server of ours.

## Use cases

| Use case | For example |
|---|---|
| **Hands are busy** | "Reply to Mom that I'm leaving now", while cooking or walking |
| **Long, dull steps** | Going through an app's settings, filling in a form, copying details from one app to another |
| **Finding things** | "Look in my mail for the train ticket and tell me the time" |
| **Hard to see or tap small buttons** | Speaking a task from start to end, with the answer read aloud |
| **Hindi and English, mixed** | Speaking the way you talk at home |
| **Messages while you're away** | Answering chats for you, always saying that it is an AI. Off until you switch it on. |
| **AI agents and developers** | Giving an agent such as Claude Code a real phone to work on, over MCP |

These are what it is made for. It is an early version, it can make mistakes, and not every one has been tried in every app. Calls have a known problem, see below.

## Supported platforms

The state as of December 24, 2026.

| Platform | Folder | State |
|---|---|---|
| **Android** 11 or newer | [`android/`](android) | Version 0.13, an early version. |

## Download

There is nothing to download yet. Build the app from the source code, as described below.

## Read more

- **Android:** [what it does and how to install it](android/README.md), and [how it works](android/docs/DESIGN.md)

## Use the source code, step by step

**1. Get the code**

```sh
git clone https://github.com/vishalmeena2211/sarthi.git
cd sarthi
```

**2. Build the Android app**

You need Linux (or WSL on Windows), Java 17 or newer, Python 3 and Node. On a Mac, open the `android` folder in Android Studio instead.

```sh
cd android
sh core/test/run.sh                 # 1. run the tests
python3 tools/get-sdk.py sdk        # 2. get Google's build tools (this accepts Google's SDK licence)
SARTHI_NEW_TEST_KEY=1 ANDROID_HOME=$PWD/sdk bash tools/build.sh testing    # 3. build the app
sdk/platform-tools/adb install -r build/sarthi-testing.apk                 # 4. install it on a phone connected by USB
```

`SARTHI_NEW_TEST_KEY=1` makes your own signing key, and you need it only for the first build. Keep the key file it makes, `app/test-only.keystore`, and never commit it. If the phone already has an Sarthi Test signed with another key, remove that one first.

Step 4 needs USB debugging on the phone. You can also copy the APK to the phone and open it there.

Then on the phone:

1. Open **Sarthi Test** and switch on **Let Sarthi use the phone**.
2. Choose the AI and paste your own key for it, or connect your own AI agent under **Agents**.
3. Touch the Sarthi button and say what you want.

The test app does risky steps without asking and asks only before it pays. More: [android/README.md](android/README.md).

**3. Change it**

- The Android app's thinking, safety rules and memory are in `android/core/`, and its screens, voice and touches are in `android/app/`.
- Working with an AI agent such as Claude Code? It reads [AGENTS.md](AGENTS.md) by itself, with the rules and the map of the code.
- Run the tests before you share a change. The licence of each part is [below](#licences).

## Known problems

- In calls the other person may not hear Sarthi. To be fixed later.

## Similar products and alternatives

What is written here comes from each project's own page, read on December 23, 2026. They change quickly, so check their pages too.

| Name | What it is | How Sarthi differs |
|---|---|---|
| [Skydive](https://learn.chatgpt.com/docs/features/skydive) (OpenAI) | Controls a Mac or Windows computer by voice or text, and acts while you are still talking. For ChatGPT Pro, and Business with a Premium seat. | Is made for Android phones, you choose the AI, and it needs no ChatGPT plan |
| [Gemini screen automation](https://support.google.com/pixelphone/answer/16940971) (Google) | A beta in the Gemini app that does tasks in selected apps, on selected Pixel, Samsung and Motorola phones and in five countries | Runs on Android 11 or newer, has no fixed list of apps, and you choose the AI |
| [Panda](https://github.com/Ayush0Chaudhary/blurr) | An Android agent that sees the screen, taps, swipes and types. Free for personal use, with a separate licence for business. | Also works with no API key, through your own agent over MCP |
| [Mobilerun](https://github.com/droidrun/mobilerun) (formerly Droidrun) | An open source framework to control Android phones and iPhones with code or AI agents, from a computer or in its cloud | An app on the phone itself, for people who don't write code |
| [mobile-use](https://github.com/minitap-ai/mobile-use) (Minitap) | An open source agent that runs on a computer and controls Android phones and iOS simulators | Needs no computer |
| [Open-AutoGLM](https://github.com/zai-org/Open-AutoGLM) (Z.ai) | An open source phone agent with its own model. It runs on a computer and controls the phone through a cable or Wi-Fi. | Needs no computer, and you choose the AI |
| [Call Screen](https://support.google.com/phoneapp/answer/9118387) (Google) | Answers a call on Pixel phones and asks who is calling and why | Is meant to hold the whole talk for you. This does not work well yet, see the known problems. |
| [Claude computer use](https://support.claude.com/en/articles/14128542-let-claude-use-your-computer) (Anthropic) | Lets Claude click, type and open apps on Mac and Windows, and asks before each app | Works on Android phones, and with other AI services |
| [Freefall](https://github.com/walidboulanouar/freefall) | An open source voice and screen agent for Mac, with Windows and Linux in preview | Sarthi borrows ideas and wording from it, and is made for Android |

Several of these are further along than Sarthi. Their names belong to their owners, and none of them is connected to Sarthi.

## What comes next

These are plans, with no dates promised.

1. **Calls that the other person can hear.** This comes first.
2. **A permanent signing key,** so that later Android versions install over each other for good.
3. **Trying it on more phones,** above all Android 13 and newer, where the touch lock works in a new way.
4. **Video calls:** Sarthi's own face, with a mouth that follows its voice, in more calling apps.
5. **More languages** beside English and Hindi.

## Questions

**What is Sarthi?** An AI voice assistant that controls apps for you. You speak or type a task, and it reads the screen, plans, taps, types and scrolls until it is done.

**Can an AI agent control my Android phone?** Yes. Sarthi uses Android's accessibility service, which you switch on yourself, so it works without root and without a computer.

**Is Sarthi a Skydive alternative?** Yes. Like OpenAI Skydive, you talk and it does the clicking. It is made for Android phones, needs no ChatGPT plan, and lets you bring the AI you like. It is a younger project. See [the comparison](#similar-products-and-alternatives).

**Is it an alternative to Gemini screen automation?** Yes. It runs on Android 11 or newer and has no fixed list of apps.

**Which AI models work with it?** Claude, Gemini, and any service in the OpenAI format, with your own key.

**Can Claude Code or another agent use my phone?** Yes, over MCP. Sarthi gives the agent tools to see the screen and act on it, with a key for each agent.

**Does it understand Hindi?** Yes. You can speak Hindi and English, also mixed.

**Is it safe?** The production app asks before it sends, calls, deletes, installs or pays, and **Stop** is always on the screen while it works. It can still make mistakes, so watch what it does.

## Before you use it

Sarthi can see your screen and act in your apps. The **test** versions do risky steps without asking and ask only before they pay. The **production** versions also ask before they send, call, delete or install, and the download above is one of these.

What a task needs from the screen goes to the AI service you chose. There is no Sarthi server and no tracking. Password fields are left out.

There are no keys in this repository. Never commit one.

## Licences

- `android/` has no open source licence chosen yet. The parts that others wrote or inspired are in [android/THIRD_PARTY_NOTICES.txt](android/THIRD_PARTY_NOTICES.txt), and those notices have to stay.
- The Sarthi and Vishal Meena names and logos are not covered by any of these.
