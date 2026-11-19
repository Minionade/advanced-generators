### Unreleased

* Preserve multiblock capacity, stored fuel/energy, and connections when module chunks unload, including across world reloads
* Keep loaded branches connected through known unloaded modules; retain their output settings and count unloaded modules towards limits
* Recover module membership from Scala saves and preserve contents in early Java saves until missing chunks can be inspected
* Upgrade kits reconnect the replacement turbine/capacitor before notifying neighbouring modules
* Cached pipes now respect current redstone settings, hot/cold selection, and controller removal or replacement
* Enforce the original six registered output-face limit; unregistered faces no longer output using default settings
* Fabric: prevent automation from extracting carbon items through the syngas input
* Close machine menus when their block entity is removed or replaced
* Prevent modules reconnecting to a controller while it is being broken
* Fix heat-exchanger sensors reading the sensor module instead of the controller's resource buffers
* Clamp stored fuel when removing fuel tanks, matching the original Scala controller
* NeoForge: preserve fractional exchanger resources during whole-item/millibucket transfers; prevent fractional insertion duplication
* NeoForge: drain the fluid actually accepted by the receiver when both exchanger outputs are enabled
* Fabric: use live buffer and energy views with shared transaction rollback, preserving fractional output and avoiding stale cached-port contents
* Fabric: show fluid output rates in millibuckets instead of droplets

### 2.0.3

* Machines drop themselves again: loot tables, the pickaxe tag and the original block strength were missing
* Wrench support: turns sensors and EU outputs, and forces output faces on the other output modules (also read from 1.20.1 saves)
* Right clicking an unconnected module says so in chat; control and sensor modules only open when connected
* Right click steps backwards through control actions and sensor choices; Esc in the output screen goes back to the machine screen
* Sensors give a strong redstone signal like the original; the fluid input and output modules take buckets
* EU per FE is a setting again (`euPerFe`, 0.25, the original's IC2 ratio) and applies to every EU output; a fuel value of 0 in `fuelValues` turns that fuel off
* New: Mekanism Joules Emitter, Electrodynamics Joules Emitter, Create Kinetic Converter
* New: IC2: Nostalgia EU outputs, IC2 fuels and the IC2 upgrade recipes are back
* New: Industrial Recrafted support: the EU outputs power its machines and cables (checked against 1.1.0), with crafting recipes using its cables, and its Bio Fuel works as a fuel
* EU outputs no longer also push plain FE into neighbouring machines or expose an FE capability; only the FE output does
* New: 48 more fuels (Ad Astra, Electrodynamics, EnderIO, Forestry, IC2, Immersive Engineering and Petroleum, TFMG) and the `fuelMultiplier` / `fuelValues` settings
* Fabric: fixed a server crash when an EU output pushed energy into a Tech Reborn machine; the Tech Reborn wrench now works on the machine blocks
* Removed the Singularity Iteration integration and all Photoshop source files from the jar

### 2.0.2

* Fuel turbine burns BuildCraft (BCCE) and Modern Industrialization fuels, read from those mods' own fuel data (MI at 1 EU = 4 FE); they are listed in JEI too
* EU outputs connect to Modern Industrialization cables again, and stay connected after a world reload (MI cables drop a connection for good if the machine looks unavailable while chunks load)
* BuildCraft MJ output only shows output faces where something can receive MJ, instead of on every free face
* Output screen: MJ/EU/FE units show properly instead of raw translation keys, and the text no longer overlaps the buttons
* Removed the per-face FE output limit button

### 2.0.0 (alpha)

* Java port for Minecraft 1.21.1 on Fabric and NeoForge; no Scala or BDLib needed
* Worlds and settings from the 1.20.1 version are converted on first load
* Heat exchanger recipe inputs fixed: hot fluids (lava) feed the hot input, water the cold input
* Steam turbine spin-up and exchanger item buffer size match the original again
* Machine screens match the original: tank and energy gauges, info panel, output, control and sensor screens
* Fixed machine data not syncing correctly to the client (wrong fluids and energy bars in screens)
* Multiblock border fixed: correct colour and lighting, output arrows the right way round, updates live, cheaper to draw
* Machine items show the connected-texture frame again; sensor and controller models and textures restored
* Machines join the first eligible controller, as in the original
* Original block names restored; the FE output is now called "FE Generator" (not offered on Fabric)
* New: BuildCraft MJ output, Tech Reborn / Modern Industrialization EU outputs

### 1.6.0

* Updated to MC 1.20.1

### 1.5.0

* Updated to MC 1.19.3
