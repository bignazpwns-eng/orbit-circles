# Orbit Circles user guide

How to install, use and adjust the Orbit Circles widget. This guide is for version 3.1.1. You need Android 12 or later.

- [Install the app](#install-the-app)
- [Add the widget](#add-the-widget)
- [Set your weather location](#set-your-weather-location)
- [What you can tap](#what-you-can-tap)
- [Change how it looks](#change-how-it-looks)
- [Move, resize and add circles](#move-resize-and-add-circles)
- [Foldable phones](#foldable-phones)
- [Batteries and extra pages](#batteries-and-extra-pages)
- [Live updates and battery use](#live-updates-and-battery-use)
- [Optional extras](#optional-extras)
- [Save or restore your settings](#save-or-restore-your-settings)
- [Fix a problem](#fix-a-problem)

![The widget on a folded phone](folded.png)

## Install the app

1. On your phone, open the [releases page](https://github.com/bignazpwns-eng/orbit-circles/releases) and download **OrbitCircles-3.1.1.apk**. The "Source code" files are not the app.
2. Open the downloaded file. If Android asks, allow your browser or file app to install apps.
3. Tap **Install**. Play Protect may show a warning because the app is not from Google Play.

If you see "App not installed", you may have an older copy that was signed with a different key. Uninstall it, then try again. Uninstalling erases your widget settings.

## Add the widget

1. Touch and hold an empty spot on your home screen, then tap **Widgets**.
2. Find **Orbit Circles** and drag it to your home screen.
3. To resize it, touch and hold the widget, then drag its edges.

You can also open the Orbit Circles app and tap **Add widget**.

## Set your weather location

Open the Orbit Circles app and go to **Weather location**. Choose one:

- **Use my current location** uses your phone's location. Android will ask for permission.
- **Enter ZIP code** uses a fixed five-digit US ZIP code. No location permission is needed.

**Saved weather locations** lets you switch between ZIP codes. **Refresh weather now** gets a new forecast straight away.

For Celsius, turn on **Celsius** under **Weather display**.

## What you can tap

| Tap this | What happens |
|---|---|
| The large clock | Opens your alarms |
| The weather dial (left) | Opens your weather app |
| The battery dial (right) | Opens your battery settings |
| The pin on the left dial | Opens the Orbit Circles app, where you set the weather location |
| The palette on the right dial | Opens **Customize widget** |
| The tab at the bottom of the clock (**−** or **+**) | Shrinks the widget to one circle, or opens it again |
| The small arrows, when they appear | Switch between batteries and other pages |

To change what the three main dials do, open **Customize widget** and go to **Tap shortcuts**.

## Change how it looks

Tap the palette on the widget. Or open the app and tap **Orbit Studio · customize**. The picture at the top shows your changes as you make them.

| To change | Look for |
|---|---|
| The whole color scheme | **Choose a theme** |
| Colors that change by themselves, such as day and night | **Adaptive colors** |
| How see-through the circles are, and their color | **Glass transparency** and **Glass tint** |
| The edge of the circles | **Outline opacity**, **Outline thickness** and **Outline color** |
| The arrangement of the circles | **Circle arrangement**. The design in the pictures is **Trio dial (large clock in front)** |
| The size of everything | **Dial scale** |
| The clock | **Clock font** and **Clock format** (12-hour, 24-hour or the same as your phone) |
| Text | **Text color** and **Text size** |
| What the left dial shows | **Weather detail**: high and low, feels like, humidity, wind, rain, UV, sunrise, sunset or air quality |
| The city name | **Show city or ZIP** |
| The battery ring | **Gauge thickness** and **Choose gauge color** |
| The animation when it opens and closes | **Expand & collapse animation** |

**Circle arrangement** and **Dial scale** only work with the built-in layouts. If you have saved your own circle layout, use [the circle editor](#move-resize-and-add-circles) instead.

If you like the result, tap **Save look** to keep it. You can save up to 12 looks and return to them from **Saved looks**.

To start over, tap **Reset appearance**. Your weather and location settings are kept.

If you have more than one widget, **Individual widget looks** in the app lets each one look different.

## Move, resize and add circles

1. Open the app and tap **Edit & add circles**.
2. Tap a circle to select it, then drag it where you want it.
3. Use **Circle size** to make it bigger or smaller.
4. Use **Circle content** to choose what it shows.
5. Tap **Add circle** for another one. You can have up to six.
6. Tap **Save**.

**Undo** reverses your last change, and **Auto arrange** tidies the layout for you. **Use default** goes back to the built-in layout.

Some of the things a circle can show: next alarm, next hour's forecast, rain chance, moon phase, a countdown, a world clock, steps, music controls and connected device batteries.

When the widget is shrunk to one circle, it always shows the standard clock, weather and battery.

## Foldable phones

![The widget on an unfolded phone](unfolded.png)

When you unfold the phone, extra circles appear in a row under the clock. The two screens can have different layouts.

Open the app and tap **Foldable layouts**:

- **Edit cover circles** and **Edit unfolded circles** change each screen's layout.
- **Show extra circles when unfolded** can be unchecked to use the same circles on both screens.
- **Swap cover and inner layouts** helps if each screen shows the other one's layout.

## Batteries and extra pages

To see your watch or earbuds, open the app and tap **Enable accessory batteries**, then allow **Nearby devices**. Not every Bluetooth device shares its battery level.

The right dial can also show other pages, such as storage, memory or your next alarm. Choose which ones in **Customize widget**, under **Smart utility dial**. Then use the small arrows on the dial to switch between them.

## Live updates and battery use

Tap **Enable live updates** in the app to keep the battery and weather readings current. Android shows a notification while this is on. Tap **Pause live updates** to stop it.

Under **Power settings**, choose how often the weather should update:

| Profile | Weather target |
|---|---|
| **Performance** | Every 5 minutes |
| **Balanced** | Every 15 minutes |
| **Ultra Saver** | Every 60 minutes |

These are targets. Android may delay updates to save power.

## Optional extras

All of these are off until you turn them on.

- **Calendar:** tap **Enable calendar page** in the app. Event titles stay hidden unless you choose to show them.
- **Steps, music controls, app usage and US weather alerts:** open **Dashboard settings & smart rules**. Android will ask for permission where it is needed.
- **Focus and break timer:** tap **Focus / break timer** in the app. It is a countdown only and does not set an alarm.

Weather alerts here do not replace official emergency alerts.

## Save or restore your settings

Open the app and tap **Backup & restore settings**. You can export your settings to a file, then restore them later or on another phone. Make a backup before you uninstall the app.

The backup does not include your location or Android permissions.

## Fix a problem

| Problem | Try this |
|---|---|
| No weather | Set a ZIP code, or turn on your phone's location. Then tap **Refresh weather now** |
| Weather or battery is out of date | Tap **Enable live updates**. Also check that Android is not restricting the app's battery use |
| The widget is not in the list | Open the Orbit Circles app once, then look again |
| Circles are cut off or skip when opening | In **Expand & collapse animation**, turn on **Launcher compatibility mode** |
| The wrong layout shows on a foldable | In **Foldable layouts**, check **Swap cover and inner layouts** |
| A watch or earbuds do not appear | Make sure they are connected and **Nearby devices** is allowed |
| You changed too much | Tap **Reset appearance** in **Customize widget** |

Still stuck? In the app, open **Diagnostics & update status** and tap **Copy report**. Then open **Privacy & data**, tap **Contact support** and paste the report into your message.

For what the app sends and stores, see the [privacy policy](../store/privacy-policy.md).
