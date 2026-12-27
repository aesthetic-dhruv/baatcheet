# BaatCheet

**Chat by handle, not phone number.**

BaatCheet is an Android messaging app with a dark Neon Glass design (obsidian `#0D1516`, electric cyan `#00E5FF`, magenta `#FF2E93`, violet `#8B5CF6`, glassmorphism cards, 24px rounded bubbles/cards, pill avatars and buttons). Screens: `home_chat_list`, `inside_chat`, `customization_studio`.

## Download

Latest nightly APK: https://github.com/aesthetic-dhruv/baatcheet/releases/download/nightly/BaatCheet.apk

## Login flow

1. Enter your **phone number**.
2. Enter the **verification code** sent to that number.
3. Enter your **real name**.
4. **Add a handle?** (optional)
   - If you add a handle, people see your name and handle - your number stays hidden.
   - If you **Skip**, everyone will see your real number.
   - You can add, change or remove your handle anytime later in Settings, so skipping is not permanent.
5. Choose a **profile picture** (gallery photo or coloured avatar), and login is complete.

Real SMS codes need an SMS service/backend, which will be connected for the public version (`OtpService` in the code is the integration point: `POST /auth/otp/send` and `POST /auth/otp/verify`). Until then, this dev build shows the code on the code screen clearly labelled as a dev code - it never pretends an SMS was sent. There is no password to store.

## Privacy and honesty rules

- There are **no fake contacts, no demo chats, and no fake bot replies**. The chat list starts completely empty.
- A chat appears only when you start a real chat by entering someone's handle, and only messages you actually send are shown.
- **Memo**, the in-app AI assistant, does not appear in the chat list by default. Type `AI` in the search box and the Memo option appears. Memo's replies in this version are simple on-device answers; no API key is used or stored in this repo.

## Customisation

Open the Customization Studio (tap your profile avatar) to change your handle, theme colour (6 neon themes), chat wallpaper (5 dark gradients), profile photo (gallery or coloured avatar) and font style (Modern, Classic, Typewriter, Playful). All customisation is saved on the device and stays after reopening the app.

## Current status and roadmap

Version **1.2** is a local-first build: account, chats, messages and customisation live on the phone, so it works fully offline and is safe to try publicly.

For the full public launch a **backend** is needed: SMS OTP delivery, accounts/handle directory, real message delivery between phones (with end-to-end encryption), push notifications, and media storage. No secrets or API keys are committed to this repository.

## Tech

- Native Android (Java), single activity, no external dependencies
- minSdk 26, targetSdk 34
- Built with GitHub Actions; every push to `main` publishes `BaatCheet.apk` to the `nightly` pre-release
