# Expanded UI 1.0.1

Standalone utility mod for Starsector 0.98.5a-RC10 only. Enlarges the available area for Command, Intel, Cargo, trading dialogs that use Cargo limits, and Refit. Text, art and input remain under game control. Fleet height follows the screen and its hardcoded five-column limit remains. Character stays at its fixed dimensions.

| Before · Without Expanded UI | After · With Expanded UI |
| :---: | :---: |
| [![Intel panel centered with wide margins](docs/images/original-intel.png)](docs/images/original-intel.png) | [![Expanded Intel map and filters spanning the screen](docs/images/expanded-intel.png)](docs/images/expanded-intel.png) |

## Install

Exit the game. Extract ExpandedUI-1.0.1.zip into mods so the path ends in mods/ExpandedUI/mod_info.json. Enable Expanded UI in the launcher and restart. No libraries are required. Disable and restart to remove it. It adds no saved data. Keep a backup while testing.

## TriOS updates

If you have 1.0.0, install [the latest release ZIP](https://github.com/GaiusCassiusL/Starsector_Expanded-UI/releases/latest) once through TriOS or manually. From 1.0.1 onward, TriOS can check for new versions and download the install ZIP directly.

## Settings

Edit data/config/expanded_ui.json and restart. Use the shipped file as the schema.

* Set enabled to false or vanillaFallback to true to skip all writes.
* maximumWidthPercent and maximumHeightPercent are integers from 0 through 100. Each applies after subtracting twice the associated margin (horizontalMargin or verticalMargin in scaled pixels). Default 98 with 10 per edge. For more space try 100. Native navigation, side panels and Intel can reserve additional room.
* maximumWidth and maximumHeight limit the result in scaled pixels. Zero means no extra cap. With automaticSizing false, only axes with a positive override expand. Overrides and margins take integers from 0 through 100000. No setting lowers a vanilla maximum.
* ultrawide false limits the calculation to a 16:9 width. For extremely wide screens try maximumWidth 2400 if the controls feel too far apart.
* Either expandCommand or expandIntel set to false disables both. The same applies to expandCargo and expandMarkets. expandRefit is independent.
* expandBlueprintRows adds rows when selecting Doctrine & blueprints in a taller Command window. Reopened tabs, later filter changes and Custom Production can retain the original count. Set it to false to keep 14 rows. The plugin leaves a custom row count or row height alone.
* With LunaLib installed, set useLunaSettings true to allow its additional on/off switches. Restart after changes. A disabled JSON option always wins.
* diagnostics true logs virtual dimensions and limits in Intel, Cargo, Refit order. Search starsector.log for expandedui.Plugin. If a layout clips, disable its group and restart.

## Build from source

From the development directory run ./build.ps1 then ./test.ps1 in PowerShell 7. Both accept -Game followed by the installation root containing jre and starsector-core. Requires the bundled JDK with javac and jar. Uses local game dependencies only. The optional second test runtime is jdk-28+29.
