# ImageFrame

Place images from HTTP or HTTPS URLs on item frames in Minecraft 1.21.1 with NeoForge or Fabric. Install the same `imageframe-universal-<version>.jar` on either loader. Fabric installations also require Fabric API.

- Right-click an item frame with the screwdriver to add or edit an image. Left-click an image with the screwdriver to remove it.
- Find both items in the ImageFrame tab in Creative mode.
- Craft the screwdriver with a stick and an iron ingot arranged diagonally, with the ingot above and to the right of the stick.
- Craft a transparent frame from an item frame and a glass block. It can display both URL images and ordinary items.
- Run `/imageframe list` to browse pictures across dimensions. Hover over an entry for a preview, or select it to open the delete option. You can delete your own pictures and nearby pictures. Operators and single-player world owners can delete any picture.


## Development

Open the repository root as a Gradle project in IntelliJ IDEA and use JDK 21. The shared run configurations are **NeoForge Client**, **NeoForge Server**, **Fabric Client**, and **Fabric Server**.

| Loader | Gradle client | Gradle server | JAR directory |
| --- | --- | --- | --- |
| NeoForge | `:runClient` | `:runServer` | `build/libs/` |
| Fabric | `:fabric:runClient` | `:fabric:runServer` | `fabric/build/libs/` |

Run `./gradlew universalJar` to build the universal JAR in `build/libs/`. The normal `:build` task also assembles it. Development worlds and configuration files are kept in `run/` for NeoForge and `fabric/run/` for Fabric.
