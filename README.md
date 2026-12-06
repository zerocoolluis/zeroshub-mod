# Zeros Hub (Fabric 1.21.2, nur Client)

Taste **J** öffnet den Glas-Hub. Oben in der Leiste: Icons aller Tools.
Linksklick = öffnen, Rechtsklick (oder Shift+Klick) = Tool an/aus. Zahnrad rechts = Konfiguration.
Taste **Z** (halten) = Zoom. Alle Tasten findest du unter Optionen > Steuerung > Zeros Hub.

## Tools
Rechner (auch als Button im Inventar), Nachrichten (pro Spieler, sendet per /msg), Koordinaten
(Wegpunkte, Nether-Umrechnung), Uhrzeit (Stoppuhr, Timer), Sky-Studio (Zeit, Wetter, Farbfilter),
Totem-Editor (16x16 Pixelart, speichert ein Resourcepack und aktiviert es), Notizen, Stack-Rechner,
Makros (Schnellbefehle), Spieler (Online-Liste), HUD (Overlay mit Totem-Zähler), Komfort (Nachtsicht, Auto-Sprint, Zoom).

## Bauen
1. JDK 21 installieren.
2. Im Ordner einmal `gradle wrapper --gradle-version 8.10.2` ausführen (oder die Dateien
   `gradlew`, `gradlew.bat` und den Ordner `gradle/` aus der offiziellen Fabric-Vorlage kopieren:
   https://fabricmc.net/develop/template/).
3. `./gradlew build` (Windows: `gradlew build`).
4. Die Datei `build/libs/zeroshub-1.0.0.jar` (nicht die -sources) in den mods-Ordner legen.
   Fabric API muss installiert sein.

## Daten
Einstellungen: `config/zeroshub.json`, Chats: `config/zeroshub_chats.json`.

## Falls es beim Bauen Fehler gibt
Der Code wurde ohne Compiler-Test geschrieben. Die Stellen, die sich zwischen Minecraft-Versionen
am ehesten ändern, sind: `SkyApply.java`, `Messages.java` (MessageType.Parameters),
`TotemTool.java` (Resourcepack-Aktivierung) und `HudOverlay.java`. Schick die Fehlermeldung, dann wird es dort angepasst.
