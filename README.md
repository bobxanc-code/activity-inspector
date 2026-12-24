# Activity Inspector (Fabric, Minecraft 1.21.1, client only)

## Build
GitHub Actions builds this project on every push and can be started manually from Actions.
The compiled JAR is uploaded as the `activity-inspector-jar` workflow artifact.
Requires Java 21 and Fabric Loader/Fabric API for Minecraft 1.21.1.

Press **K** to toggle the overlay and **O** to open settings.

## Limits
The mod only reads chunk/block data that the server has actually sent to the client. It cannot reveal data withheld or replaced by a server, and markers may be false positives or become stale. The Minecraft-facing code has not yet been verified in-game.
