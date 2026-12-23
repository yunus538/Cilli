# CILLI Client – Alpha 0.2
Experimenteller Fabric-Quellcode für Minecraft Java 26.3. Kein fertiges JAR.

## GitHub
ZIP entpacken. Neues privates Repository erstellen. Alle Projektdateien inklusive .github hochladen (am besten per Git). Unter Actions > Build CILLI den Build öffnen bzw. Run workflow wählen. Nach erfolgreichem Build unter Artifacts CILLI-0.2 herunterladen und entpacken. JAR zusammen mit Fabric API für 26.3 in den mods-Ordner einer Fabric-26.3-Installation kopieren.

## IntelliJ
JDK 25 und Gradle 9.6.0 installieren, Projektordner öffnen, Gradle importieren. `gradle build` erzeugt die JAR unter build/libs. `gradle runClient` startet die Entwicklungsinstanz. Keine Python-Installation erforderlich.

## Funktionen
Client-HUD mit CILLI-Schriftzug, FPS und Blockkoordinaten. Einstellungen in config/cilli.properties (Neustart erforderlich). Das originale Texture Pack wird beim ersten Start in resourcepacks kopiert, ohne eine vorhandene Datei zu überschreiben. Im Minecraft-Menü manuell aktivieren. Packformat 75 ist nicht auf 26.3 verifiziert. Logo als Asset enthalten, eigenes grafisches Hauptmenü noch nicht implementiert.

## Status
Quellcode-Prototyp; nicht kompiliert oder im Spiel getestet. Insbesondere HUD-API und Loom-Version müssen beim ersten Build bestätigt werden. Keine FPS-Optimierung, Cosmetics, Updates oder eigener Launcher in dieser Version. Bei Buildfehlern vollständiges Actions-Log sichern. Keine Minecraft-Spieldateien enthalten.
