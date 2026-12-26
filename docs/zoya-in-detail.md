# Zoya in detail

The longer answers behind the [README](../README.md). For how the code works, read [the system design](../android/docs/DESIGN.md).

## What people use it for

| Use case | For example |
|---|---|
| **Hands are busy** | "Reply to Mom that I'm leaving now", while cooking or walking |
| **Long, dull steps** | Going through an app's settings, filling in a form, copying details between apps |
| **Finding things** | "Look in my mail for the train ticket and tell me the time" |
| **Small buttons are hard to see or tap** | Speaking a task from start to end, with the answer read aloud |
| **Hindi and English, mixed** | Speaking the way you talk at home |
| **Things that repeat** | "Every morning at 8, tell me what is on my calendar" |
| **Messages while you're away** | Answering chats for you, always saying that it is an AI. Off until you switch it on |
| **AI agents and developers** | Giving an agent such as Claude Code a real phone to work on, over MCP |

These are what it is made for. Not every one has been tried in every app.

## Similar products and alternatives

What is written here comes from each project's own page, read on December 23, 2026. They change quickly, so check their pages too.

| Name | What it is | How Zoya differs |
|---|---|---|
| [Skydive](https://learn.chatgpt.com/docs/features/skydive) (OpenAI) | Controls a Mac or Windows computer by voice or text, and acts while you are still talking. For ChatGPT Pro, and Business with a Premium seat. | Is made for Android phones, you choose the AI, and it needs no ChatGPT plan |
| [Gemini screen automation](https://support.google.com/pixelphone/answer/16940971) (Google) | A beta in the Gemini app that does tasks in selected apps, on selected Pixel, Samsung and Motorola phones and in five countries | Runs on Android 11 or newer, has no fixed list of apps, and you choose the AI |
| [Panda](https://github.com/Ayush0Chaudhary/blurr) | An Android agent that sees the screen, taps, swipes and types. Free for personal use, with a separate licence for business. | Also works with no API key, through your own agent over MCP |
| [Mobilerun](https://github.com/droidrun/mobilerun) (formerly Droidrun) | An open source framework to control Android phones and iPhones with code or AI agents, from a computer or in its cloud | An app on the phone itself, for people who don't write code |
| [mobile-use](https://github.com/minitap-ai/mobile-use) (Minitap) | An open source agent that runs on a computer and controls Android phones and iOS simulators | Needs no computer |
| [Open-AutoGLM](https://github.com/zai-org/Open-AutoGLM) (Z.ai) | An open source phone agent with its own model. It runs on a computer and controls the phone through a cable or Wi-Fi. | Needs no computer, and you choose the AI |
| [Call Screen](https://support.google.com/phoneapp/answer/9118387) (Google) | Answers a call on Pixel phones and asks who is calling and why | Is meant to hold the whole talk for you. This does not work well yet, see the known problems. |
| [Claude computer use](https://support.claude.com/en/articles/14128542-let-claude-use-your-computer) (Anthropic) | Lets Claude click, type and open apps on Mac and Windows, and asks before each app | Works on Android phones, and with other AI services |
| [Freefall](https://github.com/walidboulanouar/freefall) | An open source voice and screen agent for Mac, with Windows and Linux in preview | Zoya borrows ideas and wording from it, and is made for Android |

Several of these are further along than Zoya. Their names belong to their owners, and none of them is connected to Zoya.

## Questions

**Does it need root or a computer?** Not to use it. Zoya works through Android's accessibility service, which you switch on yourself. You need a computer once, to build the app.

**Which AI models work with it?** Claude, Gemini, and any service in the OpenAI format, with your own key. Or your own agent over MCP, with no key.

**Does it understand Hindi?** Yes. You can speak Hindi and English, also mixed.

**Is it always listening?** While the screen is on, yes, unless you switch it off. The wake word is on from the start on phones that support it, once Zoya has accessibility and the microphone. The microphone then stays on, and a small model on the phone listens only for "Zoya". When it hears her name, that sentence goes to the speech service in use (Azure, Gemini or the phone's own) to be turned into words, and Zoya acts on it only if it begins with her name. After her name alone, a touch on the button or a question from her, the next sentence needs no name for about ten seconds. The rest is not kept or sent. With the screen off the microphone is off, except in a call that Zoya is talking in. To stop it, switch off **Wake her by saying "Zoya"** in the app. The microphone then goes on when you touch the button, and for a moment after a spoken answer.

**Why is it not on Google Play?** Google Play does not allow apps that use the accessibility service to plan and carry out actions on their own.

**Where does my data go?** Tasks and notes stay on the phone. What a task needs from the screen goes to the AI service you chose, and what is spoken goes to the speech service in use.
