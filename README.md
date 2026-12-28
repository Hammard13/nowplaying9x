**English** | [Español](README.es.md)

# NowPlaying9x

An Android widget styled after the **Windows 9x CD Player**. It controls whatever is playing on your phone.

## Themes
Each theme is a separate widget.

### Windows 98 theme

<img src="docs/win98.png" width="420" alt="Windows 98">

### Windows 98 Wine theme

<img src="docs/wine.png" width="420" alt="Windows 98 Wine">

### Windows XP Luna theme

<img src="docs/xp.png" width="420" alt="Windows XP Luna">

### XP Olive theme

<img src="docs/olive.png" width="420" alt="XP Olive">

### XP Silver theme

<img src="docs/silver.png" width="420" alt="XP Silver">

### Choosing a theme
The theme is picked from the widget menu, not inside the app:

1. Long press an empty spot on the home screen.
2. Tap **Widgets** and open **NowPlaying9x**.
3. Swipe to the theme you want and add it.

You can have several themes at once. To switch, remove the widget and add another one.

## Features
- Album art, artist and track (pixelated text on 98, smooth Tahoma on XP)
- Previous, next, play/pause and stop buttons
- The maximize button opens the settings
- Minimize, close and record are decorative

## Installation
**Requires Android 12 or newer.** Tested on a Samsung Galaxy A34 5G with Spotify and Resonous (a Navidrome client).

1. Download the APK from [Releases](../../releases) and install it.
2. Open the app and grant notification access. If Android blocks it: app info, ⋮ menu, "Allow restricted settings".
3. Add the widget. If it looks cut off, make it two rows tall.

On One UI the corners may look rounded, because the launcher clips them.

<img src="docs/icon.png" width="140" alt="App icon">

## Credits
- Based on [ex4dev/music-widget](https://github.com/ex4dev/music-widget). All the base work belongs to its authors.
- Changes in this fork (December 2026): Win98 design, pixelated text, media key controls and icon.
- Built with help from [Claude](https://claude.ai) (Anthropic).
- [MS W98 UI font](docs/fuente-MSW98UI.md): a conversion of Microsoft's MS Sans Serif, by Lev Leontev and martyr.
- [Tahoma from Wine](docs/fuente-Tahoma-Wine.md) for the XP themes, under the LGPL.
- The CD icon and visual style come from Windows 98 and XP and belong to Microsoft. This project is not affiliated with Microsoft.

## License
The code is under [GPL-3.0](LICENSE), like the original. The font and icon are not covered by that license and belong to their owners.
