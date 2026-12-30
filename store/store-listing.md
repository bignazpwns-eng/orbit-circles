# Google Play listing draft

**App name (30 max):** Orbit Circles: Clock Widget

**Short description (80 max):** Clock, weather and battery dials for your home screen. Adapts to foldables.

**Full description**

Orbit Circles puts the time, weather and battery on your home screen as a set of overlapping dials.

- A large clock with date, city and temperature
- A battery ring around the clock, with your phone and supported Bluetooth accessories
- High and low, or a detail you choose: feels like, humidity, wind, rain, UV, sunrise, sunset or air quality
- More dials when you open a foldable: next hour, next alarm and accessory battery
- Collapse to a single dial with one tap
- Change colors, glass, rims, fonts, sizes and positions, or build your own layout
- Works with location, or just a US ZIP code

No account, no ads and no analytics. Every permission is optional.

Weather data by Open-Meteo.com (CC BY 4.0). ZIP data from the US Census Bureau.

# Play Console declarations

**Foreground service types**
- Special use: keeps the battery reading on the home screen widget current while the user has live updates turned on.
- Location: updates the widget's weather when the user has moved, only while live updates are on.
- Connected device: reads battery levels from connected Bluetooth accessories.
- Health: counts steps for the optional step dial.

**Usage access (PACKAGE_USAGE_STATS):** optional, for the "App usage today" dial. Processed on the phone only.

**Notification listener:** optional, used only to control the active music player. Notification text is not read.

**Data safety:** approximate location is sent to weather providers for app functionality. Check the precise location answer against Google's definitions, because the app also asks for precise location. No data is sold or used for ads.
