# Eigener Hintergrund für den Hammerhead Karoo 3

*English summary below.*

Setzt dein eigenes Foto als Hintergrund des Startbildschirms. Das Foto kommt per Browser vom Handy oder Computer, ohne Konto und ohne Umweg über das Internet. Kostenlos.

**[⬇ Eigener-Hintergrund.apk herunterladen](../../releases/latest/download/Eigener-Hintergrund.apk)**

| Startbildschirm | Nächstes Profil | App auf dem Karoo | Zuschneiden im Browser |
|---|---|---|---|
| <img src="bilder/startbildschirm-1.jpg" width="200" alt="Karoo-Startbildschirm mit Berglandschaft als Hintergrund"> | <img src="bilder/startbildschirm-2.jpg" width="200" alt="Das Bild wandert beim Wischen mit"> | <img src="bilder/app.jpg" width="200" alt="App mit Adresse, Code und Bildvorschau"> | <img src="bilder/browser.jpg" width="200" alt="Seite im Browser mit Ausschnitt, Reglern und Vorschau"> |

*Die ersten drei Bilder sind echte Bildschirmfotos von einem Karoo 3, das vierte zeigt die Seite im Browser.*

## So geht es

1. Karoo mit dem WLAN verbinden und die App unter **Erweiterungen → Eigener Hintergrund** öffnen.
2. Die angezeigte Adresse samt vierstelligem Code am Handy oder Computer **im selben WLAN** im Browser eingeben. Die App am Karoo dabei offen lassen.
3. **Foto auswählen**, den Ausschnitt ziehen, Größe und Helligkeit einstellen. Die Vorschau zeigt, wie es ungefähr aussehen wird.
4. **An den Karoo senden** und am Karoo zum Startbildschirm gehen. Der Wechsel dauert ein paar Sekunden.

## Tipps

- Querformatfotos passen am besten. Der Karoo schiebt das Bild beim Wischen von Profil zu Profil weiter, deshalb gehört das Wichtigste in die Mitte.
- Bei Hochformatfotos werden die Seiten mit einer unscharfen Fortsetzung des Fotos gefüllt.
- Mit wenigen Profilen zeigt der Karoo einen schmaleren Ausschnitt. Die Vorschau ist für sieben Profile berechnet.
- Erscheint das Bild nicht, in der App auf **Bild setzen** tippen und noch einmal zum Startbildschirm gehen.
- **Normalen Hintergrund zurückholen** macht alles rückgängig.
- Die App im eigenen WLAN benutzen: In Gast- oder Hotelnetzen dürfen sich Geräte oft nicht gegenseitig erreichen.

## Installation

### Weg 1: mit dem Handy (nur Karoo 3)

1. Karoo einschalten und mit dem WLAN verbinden.
2. Diese Seite auf dem Handy öffnen, lange auf [Eigener-Hintergrund.apk](../../releases/latest/download/Eigener-Hintergrund.apk) drücken, „Teilen“ wählen und die Hammerhead-Companion-App antippen.
3. Auf dem Karoo „Installieren“ tippen und den Karoo danach neu starten.

### Weg 2: per USB mit Windows

1. Am Karoo **Einstellungen** (Settings) öffnen, dort die Geräteinfo (About), und siebenmal auf die **Build-Nummer** (Build Number) tippen. Danach in den **Entwickleroptionen** (Developer Options) das **USB-Debugging** einschalten.
2. [Eigener-Hintergrund-USB-Installation.zip](../../releases/latest/download/Eigener-Hintergrund-USB-Installation.zip) laden und **komplett entpacken**.
3. Karoo mit einem Datenkabel anschließen und `Karoo-Installation.bat` starten. Das Skript lädt bei Bedarf ADB von Google.
4. Die Abfrage am Karoo bestätigen und im Fenster mit `J` zustimmen. Danach den Karoo neu starten und USB-Debugging wieder ausschalten.

### Weg 3: mit ADB (Windows, macOS, Linux)

```
adb install -r Eigener-Hintergrund.apk
```

### Wo finde ich die App?

Auf dem Startbildschirm unten links auf das Symbol mit den vier Kästchen tippen, dann **Erweiterungen** (Extensions) öffnen und bei **Eigener Hintergrund** auf **OFFEN** (Open) tippen.

## Status und Datenschutz

Geprüft auf einem Karoo 3 mit Android 12. Noch nicht geprüft ist, ob der Hintergrund nach einem Neustart sofort wieder erscheint. Fehler bitte als Issue melden.

Das Foto bleibt auf dem Karoo, es gibt kein Konto, keine Werbung und keine Statistik. Die Übertragung läuft unverschlüsselt im eigenen WLAN, nur mit dem angezeigten Code und nur, solange die App geöffnet ist.

## Selbst bauen

Auf Ubuntu 24.04, ohne Android Studio:

```
sudo apt install aapt aidl apksigner zipalign dalvik-exchange libandroid-23-java android-sdk-platform-23 default-jdk zip
./bau.sh
```

Beim ersten Bau entsteht ein eigener Signaturschlüssel. Eine selbst gebaute App lässt sich deshalb nicht über die Version aus den Releases installieren, diese muss vorher entfernt werden.

## Lizenz

Code: [Apache License 2.0](LICENSE), siehe auch [NOTICE](NOTICE). Dies ist ein privates Projekt ohne Verbindung zu Hammerhead oder SRAM. Nutzung auf eigene Gefahr.

---

## English summary

An unofficial app that sets your own photo as the Hammerhead Karoo 3 home screen background. The app language is German.

**Use:** connect the Karoo to Wi-Fi and open **Extensions → Eigener Hintergrund**. Enter the address it shows, including the four-digit code, in a browser on a phone or computer on the same Wi-Fi. Pick a photo ("Foto auswählen"), adjust it and send it ("An den Karoo senden"), then go to the home screen. "Normalen Hintergrund zurückholen" restores the default.

**Install:** open this page on your phone, long-press [Eigener-Hintergrund.apk](../../releases/latest/download/Eigener-Hintergrund.apk) and share it with the Hammerhead Companion app. Or run `adb install -r Eigener-Hintergrund.apk`. Restart the Karoo.
