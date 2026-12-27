# BaatCheet

**Chat by handle, not phone number.**

BaatCheet is an Android messaging app with a dark Neon Glass design (obsidian `#0D1516`, electric cyan `#00E5FF`, magenta `#FF2E93`, violet `#8B5CF6`, glassmorphism cards, 24px rounded bubbles/cards, pill avatars and buttons). Screens: `home_chat_list`, `inside_chat`, `customization_studio`.

## Download

Latest nightly APK: https://github.com/aesthetic-dhruv/baatcheet/releases/download/nightly/BaatCheet.apk

## How handle privacy works

- You sign up with a **handle** (like `@your.handle`) and a password. No phone number is asked for, stored, or shown.
- Other people only ever see your handle - never a phone number.
- Passwords are **never stored in plain text**; only a SHA-256 hash is kept on the device.
- There are **no fake contacts, no demo chats, and no fake bot replies**. The chat list starts completely empty. A chat appears only when you start a real chat by entering someone's handle, and only messages you actually send are shown.
- **Memo**, the in-app AI assistant, does not appear in the chat list by default. Type `AI` in the search box and the Memo option appears. Memo's replies in this version are simple on-device answers; no API key is used or stored in this repo.

## Customisation

Open the Customization Studio (tap your profile avatar) to change:

- **Theme colour** - 6 neon themes
- **Chat wallpaper** - 5 dark gradient wallpapers
- **Profile photo** - pick from your gallery, or use a coloured avatar
- **Font style** - Modern, Classic, Typewriter, Playful

All customisation is saved on the device and stays after reopening the app.

## Current status and roadmap

Version **1.1** is a local-first build: accounts, chats, messages and customisation live on the phone, so it works fully offline and is safe to try publicly.

Real messaging between two phones needs a **backend** next: a server for accounts/handle directory, message delivery (with end-to-end encryption), push notifications, and media storage. That is the planned next step before a full public launch. No secrets or API keys are committed to this repository.

## Tech

- Native Android (Java), single activity, no external dependencies
- minSdk 26, targetSdk 34
- Built with GitHub Actions; every push to `main` publishes `BaatCheet.apk` to the `nightly` pre-release
