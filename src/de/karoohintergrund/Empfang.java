package de.karoohintergrund;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/** Kleiner Webserver im WLAN. Läuft nur, solange die App offen ist, und verlangt den angezeigten Code. */
final class Empfang {
    interface Ziel {
        /** @return null bei Erfolg, sonst eine Fehlermeldung */
        String bild(byte[] daten);
    }

    static final int PORT = 8088, MAX = 6000000;
    private final String code;
    private final byte[] seite;
    private final Ziel ziel;
    private volatile ServerSocket lauscher;
    private int falsch;

    Empfang(String code, byte[] seite, Ziel ziel) { this.code = code; this.seite = seite; this.ziel = ziel; }

    void starte(int port) throws IOException {
        final ServerSocket s = new ServerSocket(port, 5, InetAddress.getByName("0.0.0.0"));
        lauscher = s;
        new Thread("empfang") {
            @Override public void run() {
                while (!s.isClosed()) {
                    try {
                        final Socket c = s.accept();
                        new Thread("anfrage") { @Override public void run() { bediene(c); } }.start();
                    } catch (IOException e) {
                        if (!s.isClosed()) try { Thread.sleep(200); } catch (InterruptedException ignored) { return; }
                    }
                }
            }
        }.start();
    }

    void stoppe() {
        ServerSocket s = lauscher;
        if (s != null) try { s.close(); } catch (IOException ignored) { }
    }

    private synchronized boolean erlaubt(String pfad) {
        if (falsch >= 20) return false;
        if (pfad.equals("/" + code) || pfad.equals("/" + code + "/bild")) return true;
        // Browser fragen von selbst nach Symbolen: nicht als Fehlversuch zählen.
        if (pfad.matches("/[0-9]+(/.*)?")) falsch++;
        return false;
    }

    private void bediene(Socket c) {
        try {
            c.setSoTimeout(20000);
            InputStream in = new BufferedInputStream(c.getInputStream());
            String[] a = zeile(in).split(" ");
            int laenge = 0;
            boolean warten = false;
            String z;
            int n = 0;
            while (!(z = zeile(in)).isEmpty()) {
                if (++n > 100) throw new IOException("zu viele Kopfzeilen");
                String k = z.toLowerCase(java.util.Locale.ROOT);
                if (k.startsWith("content-length:")) {
                    try { laenge = Integer.parseInt(k.substring(15).trim()); } catch (NumberFormatException e) { laenge = -1; }
                }
                if (k.startsWith("expect:") && k.contains("100-continue")) warten = true;
            }
            OutputStream out = c.getOutputStream();
            if (a.length < 2 || !erlaubt(a[1])) {
                antworte(out, "404 Not Found", "text/plain", "Code falsch. Bitte die Adresse vom Karoo abtippen.".getBytes("UTF-8"));
            } else if (a[0].equals("GET") && a[1].equals("/" + code)) {
                antworte(out, "200 OK", "text/html", seite);
            } else if (a[0].equals("POST") && a[1].endsWith("/bild")) {
                if (laenge <= 0 || laenge > MAX) {
                    antworte(out, "413 Payload Too Large", "text/plain", "Das Bild ist zu groß.".getBytes("UTF-8"));
                    return;
                }
                if (warten) { out.write("HTTP/1.1 100 Continue\r\n\r\n".getBytes("US-ASCII")); out.flush(); }
                byte[] d = new byte[laenge];
                int p = 0, g;
                while (p < laenge && (g = in.read(d, p, laenge - p)) > 0) p += g;
                String f = p < laenge ? "Übertragung abgebrochen." : ziel.bild(d);
                antworte(out, f == null ? "200 OK" : "400 Bad Request", "text/plain",
                        (f == null ? "Übertragen." : f).getBytes("UTF-8"));
            } else {
                antworte(out, "405 Method Not Allowed", "text/plain", new byte[0]);
            }
        } catch (Exception ignored) {
        } finally {
            try { c.close(); } catch (IOException ignored) { }
        }
    }

    private static String zeile(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) >= 0 && b != '\n') {
            if (b != '\r') o.write(b);
            if (o.size() > 8192) throw new IOException("Zeile zu lang");
        }
        return o.toString("UTF-8");
    }

    private static void antworte(OutputStream o, String status, String typ, byte[] d) throws IOException {
        o.write(("HTTP/1.1 " + status + "\r\nContent-Type: " + typ + "; charset=utf-8\r\nContent-Length: " + d.length
                + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n").getBytes("US-ASCII"));
        o.write(d);
        o.flush();
    }
}
