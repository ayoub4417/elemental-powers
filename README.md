# Elemental Powers - Stage 1 (Minecraft 1.21.11, Fabric)
Not yet compiled or tested.

## Build online (nothing to install)
1. Create a GitHub repository and upload everything in this folder, including `.github`.
2. Open the Actions tab, run "build" (it also runs on upload).
3. Download the `elemental-powers-jar` artifact and unzip it.

## Or build on your PC
Install JDK 21 and Gradle 9.2.1, then run `gradle build`. The jar is in `build/libs`.

## Install
Put the jar (not the -sources one) and Fabric API for 1.21.11 in `mods`. Server and every player need both.

## Play
G menu, R primary, V secondary (level 2). Collect XP orbs to level the selected element.
Testing: `/xp add @s 700 points` maxes the selected element.
