package home.semd.model;

import java.text.Normalizer;
import java.util.Locale;

public record Mesto(String jmeno, long pocetObyvatel) {
    public Mesto {
        jmeno = text(jmeno, "Zadejte jmeno mesta.");
        if (pocetObyvatel < 0) throw new IllegalArgumentException("Pocet obyvatel nesmi byt zaporny.");
    }

    public String klic() { return klic(jmeno); }

    public static String klic(String jmeno) {
        return Normalizer.normalize(text(jmeno, "Zadejte jmeno mesta."), Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }

    public static String text(String text, String chyba) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(chyba);
        String hodnota = text.strip();
        if (hodnota.contains(";") || hodnota.contains("\n") || hodnota.contains("\r")) {
            throw new IllegalArgumentException("Text nesmi obsahovat strednik ani novy radek.");
        }
        return hodnota;
    }
}
