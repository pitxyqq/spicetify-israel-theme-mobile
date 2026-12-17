# Israel Mobile

The [Israel Custom](https://github.com/pitxyqq/spicetify-israel-theme) theme for **Spotify on Android**.

![Flag Blue, Jerusalem Gold, Desert Ivory and the Israel Hub](docs/palettes.jpg)

![Opening titles, two bass hits, a drop's light sweep and its cinema bars](docs/effects.jpg)

*Pictures from the stand-in app this repo is tested with, not from Spotify itself. Israel Cinema has passed
its tests on Android 11 and 14 emulators, but hasn't been tried in the real Spotify app yet.*

## Why the desktop theme only changed the colours

Spicetify for Android reads two things from a theme: the colours in `color.ini`, and **one background
image** named in `user.css`. It ignores the rest of the CSS and all JavaScript. The desktop theme draws
its star, backdrop and effects in JavaScript, so on a phone only the colours came through.

This repo has two parts that make up for that. The first works on its own.

| | What you get | What you need |
| --- | --- | --- |
| **1. Themes** | The colours and a glowing Star of David behind every page | The Spicetify patches you already have |
| **2. Israel Cinema** | The star **turns**, the playing artwork glows behind it, and the effects follow the bass | Patching Spotify once more in Morphe |

## 1. The themes

In Spotify, open **Settings and privacy > Spicetify > Spicetify Marketplace**, tap **Refresh** and search
for **Israel Mobile**. Pick one and restart Spotify when it asks:

- **Flag Blue**
- **Jerusalem Gold**
- **Desert Ivory**

Leave **Blur background image** off in **Appearance**, or the star blurs too.

Pasting `color.ini` by hand gives you the colours without the star. Use the Marketplace.

## 2. Israel Cinema

A patch for [Morphe](https://morphe.software), applied together with the Spicetify patches. It needs
Spotify **9.2.4.2644** (ARM64), the version the Spicetify patches use, and Android 11 or later.

1. On your phone, open
   [**Add to Morphe**](https://morphe.software/add-source?github=pitxyqq/spicetify-israel-theme-mobile/tree/main)
   and confirm. To add it by hand instead, open **Sources > Add > Remote** in Morphe and paste:

   ```text
   https://raw.githubusercontent.com/pitxyqq/spicetify-israel-theme-mobile/main/patches-bundle.json
   ```

2. In Morphe, turn on **Expert mode** under **Settings > Advanced**, so that you can choose patches.
3. Select **Spotify** and your original Spotify APK, as you did for Spicetify.
4. Check that both **Theme colors** (Spicetify) and **Israel Cinema** are selected, then patch and install.
   Use the same Morphe signing key as before, or Android will ask you to uninstall Spotify first, which
   deletes your downloads.
5. Apply an Israel Mobile theme as in part 1. The star only turns behind a theme with a background image.

### The Israel Hub

Tap the **star on the right edge** of the screen. Drag it up or down to move it. The Hub has playback
controls, a visualizer, effect previews, and switches and sliders for everything below.

### Bass sync asks for the microphone permission

Android files "read the phone's sound output" under the microphone permission. The patch reads the
output only, in [BassListener.java](cinema/src/main/app/israel/cinema/BassListener.java). It never opens
the microphone, records or sends anything. Say no, and everything else still works: the star keeps
turning, and each new song still gets a light sweep.

## What carried over from desktop

| Desktop | Here |
| --- | --- |
| Turning Star of David, artwork backdrop, flag stripes | Yes |
| Flares, shockwaves, flashes, letterbox drops, camera punch, film grain | Yes |
| Biggest only / every kick, hit strength, cinema intensity | Yes |
| Opening titles, Hub, visualizer, Hebrew greeting | Yes, the greeting is in the Hub |
| Bass map made ahead of time from Spotify's waveform | Heard live instead, so it takes a few seconds of each song to settle |
| Star play button | In the Hub, not in Spotify's own player |
| Command tabs, glass panels, poster cards, page layouts, fonts | No. They are CSS, which Android's Spotify doesn't have |

The effects include flashes. Turn off **Cinematic Mode** in the Hub if flashing light affects you.

## If something doesn't work

- **No star at all:** choose the theme from the Marketplace again, not through *Paste a Spicetify theme*.
- **The star doesn't turn:** check that **Israel Cinema** was selected when you patched, that **Star spin**
  is on in the Hub, and that animations are on in Android's accessibility settings.
- **No bass effects:** open the Hub. The line under the play button says why.

## Building it

`themes/` is made by `python tools/make_wallpapers.py`. The patch is built by
[`cinema/build.sh`](cinema/build.sh). GitHub Actions builds it, applies it to a stand-in app with
Spotify's names but none of its code, and runs that on Android emulators.

## License

[GPL-3.0](LICENSE), as the Morphe patcher that the patch is built on. Not affiliated with Spotify,
Spicetify or Morphe.
