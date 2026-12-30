# Orbit Circles

An Android home screen widget that shows the time, weather and battery as overlapping dials. It adapts when a foldable is opened. Current version: 3.1.1 (Android 12 and later).

![Folded](docs/folded.png)
![Unfolded](docs/unfolded.png)

## Using the app

See the [user guide](docs/USER-GUIDE.md) for how to install the app, add the widget, set your weather location, change the look and fix common problems.

## How this repo works

The original Android project is not here. Each build starts from the 3.0.4 RC5 app in `base/`, applies `patch/patch.py`, and adds the new design from `src/`.

| Path | What it is |
|---|---|
| `src/` | `Trio.java`: the dial design, layout, drawing and editor support |
| `patch/` | Every change made to the original app |
| `base/` | The 3.0.4 RC5 app the build starts from |
| `compile-stubs-*/` | Stand-in classes used only to compile `Trio.java` |
| `fonts/` | Montserrat, under the SIL Open Font License |
| `store/` | Privacy policy, store listing draft, icon and phone test list |

If the original project turns up, move `Trio.java` into it, replace the `0x7f...` ids with `R.*` names, and make the changes in `patch.py` there.

## Build

Needs Java 17 or later, Python 3, curl, zip and unzip on macOS or Linux.

```bash
./build.sh
```

To sign, set these first. Never commit the key or its password.

```bash
export KEYSTORE=/path/to/orbit-circles.jks KEY_ALIAS=orbit
read -rs KEY_PASSWORD; export KEY_PASSWORD
```

Updates must be signed with the same key, or phones will refuse to install them over the current version. For a new version, change the version name and code in both `build.sh` and `patch/patch.py`.

## Credits

Weather by [Open-Meteo](https://open-meteo.com/) (CC BY 4.0; the free service is for non-commercial use). US alerts by the National Weather Service. ZIP data from the US Census Bureau.
