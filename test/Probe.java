package de.karoohintergrund;
import java.nio.file.*;
/** Startet den Empfang am PC: Code 1234, empfangene Datei nach args[1]. */
public class Probe { public static void main(String[] a) throws Exception {
    new Empfang("1234", Files.readAllBytes(Paths.get(a[0])), new Empfang.Ziel() { public String bild(byte[] d) {
        try { Files.write(Paths.get(a[1]), d); return null; } catch (Exception e) { return "Fehler"; } } }).starte(18088);
} }
