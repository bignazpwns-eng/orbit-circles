package com.orbitcircles.widget; import android.content.*; import java.util.*;
final class State { int layout,widgetScale,clockFormat,clockFont,glassEffect,outlineWidth,weatherDetail,textColor,textScale,gaugeWidth,temp,high,low,weatherCode,batteryPageIndex; long updated;
 boolean stale,showHiLo,showDate,showZip,showBatteryLabel,charging,isDay,tabletopRendering,ringWarnings; String city,zip,calendarLine; FreeLayout freeLayout,foldLayout,landscapeLayout; CircleOptions[] circles; List<BatterySources.Page> batteryPages;
 FreeLayout designForBase(float a,float b,int c){return null;} BatterySources.Page selectedBattery(){return null;} int displayedBattery(){return 0;} boolean multipleBatteries(){return false;} BatterySources.Page extraPage(int i){return null;}
 int circleTint(int i){return 0;} int circleRim(int i){return 0;} int circleOpacity(int i){return 0;} int circleRimOpacity(int i){return 0;} String weatherDetailText(){return "";} String batteryDetailText(){return "";}
 int[] colors(boolean z,int i){return null;} String temperature(int i){return "";} String condition(){return "";} static SharedPreferences prefs(Context c){return null;} }
