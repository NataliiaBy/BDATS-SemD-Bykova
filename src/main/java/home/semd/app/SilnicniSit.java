package home.semd.app;

import home.semd.graf.ABSTGRAF;
import home.semd.graf.TypProhlidky;
import home.semd.model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SilnicniSit {
    private final ABSTGRAF<String, Mesto, Komunikace> graf = new ABSTGRAF<>();

    public void vlozMesto(String jmeno, long pocet) {
        Mesto mesto = new Mesto(jmeno, pocet);
        graf.vlozVrchol(mesto.klic(), mesto);
    }

    public Mesto najdiMesto(String jmeno) { return graf.najdiVrchol(Mesto.klic(jmeno)); }
    public Mesto odeberMesto(String jmeno) { return graf.odeberVrchol(Mesto.klic(jmeno)); }

    public void vlozKomunikaci(String od, String doMesta, String cislo, TridaKomunikace trida) {
        graf.vlozHranu(Mesto.klic(od), Mesto.klic(doMesta), new Komunikace(cislo, trida));
    }

    public Komunikace najdiKomunikaci(String od, String doMesta) {
        return graf.najdiHranu(Mesto.klic(od), Mesto.klic(doMesta));
    }

    public Komunikace odeberKomunikaci(String od, String doMesta) {
        return graf.odeberHranu(Mesto.klic(od), Mesto.klic(doMesta));
    }

    public ABSTGRAF<String, Mesto, Komunikace> graf() { return graf; }

    public List<Mesto> prohlidka(String start, TypProhlidky typ) {
        var iterator = start == null || start.isBlank()
                ? graf.vrcholovaProhlidka(typ)
                : graf.vrcholovaProhlidka(Mesto.klic(start), typ);
        List<Mesto> mesta = new ArrayList<>();
        iterator.forEachRemaining(v -> mesta.add(v.data()));
        return List.copyOf(mesta);
    }

    public String vypis() {
        StringBuilder text = new StringBuilder("MESTA\n");
        for (var v : graf.vrcholy()) {
            text.append(v.data().jmeno()).append(" | obyvatel: ").append(v.data().pocetObyvatel()).append('\n');
        }
        text.append("\nKOMUNIKACE\n");
        for (var h : graf.hrany()) {
            text.append(graf.najdiVrchol(h.od()).jmeno()).append(" <-> ")
                .append(graf.najdiVrchol(h.doVrcholu()).jmeno()).append(" | ")
                .append(h.data().cislo()).append(" | ").append(h.data().trida()).append('\n');
        }
        return text.toString();
    }

    public void uloz(Path soubor) throws IOException {
        List<String> radky = new ArrayList<>();
        radky.add("# Silnicni sit - UTF-8");
        for (var v : graf.vrcholy()) {
            radky.add("MESTO;" + v.data().jmeno() + ";" + v.data().pocetObyvatel());
        }
        for (var h : graf.hrany()) {
            radky.add("SILNICE;" + graf.najdiVrchol(h.od()).jmeno() + ";"
                    + graf.najdiVrchol(h.doVrcholu()).jmeno() + ";" + h.data().cislo() + ";" + h.data().trida());
        }
        Files.write(soubor, radky, StandardCharsets.UTF_8);
    }

    public static SilnicniSit nacti(Path soubor) throws IOException {
        List<String> radky = Files.readAllLines(soubor, StandardCharsets.UTF_8);
        SilnicniSit nova = new SilnicniSit();
        List<Integer> hrany = new ArrayList<>();
        for (int i = 0; i < radky.size(); i++) {
            String radek = radky.get(i);
            if (i == 0 && radek.startsWith("\uFEFF")) radek = radek.substring(1);
            radek = radek.strip();
            if (radek.isEmpty() || radek.startsWith("#")) continue;
            String[] casti = radek.split(";", -1);
            try {
                if (casti[0].equals("MESTO") && casti.length == 3) {
                    nova.vlozMesto(casti[1], Long.parseLong(casti[2].strip()));
                } else if (casti[0].equals("SILNICE") && casti.length == 5) {
                    hrany.add(i);
                } else {
                    throw new IllegalArgumentException("Neplatny typ nebo pocet poli.");
                }
            } catch (RuntimeException ex) {
                throw chybaRadku(i, ex);
            }
        }
        // Druhy pruchod dovoluje komunikace pred definicemi mest.
        for (int i : hrany) {
            String[] casti = radky.get(i).strip().split(";", -1);
            if (i == 0) casti[0] = casti[0].replace("\uFEFF", "");
            try {
                nova.vlozKomunikaci(casti[1], casti[2], casti[3], TridaKomunikace.valueOf(casti[4].strip()));
            } catch (RuntimeException ex) {
                throw chybaRadku(i, ex);
            }
        }
        return nova;
    }

    private static IllegalArgumentException chybaRadku(int i, RuntimeException ex) {
        return new IllegalArgumentException("Radek " + (i + 1) + ": " + ex.getMessage(), ex);
    }

    public static SilnicniSit priklad() {
        SilnicniSit sit = new SilnicniSit();
        sit.vlozMesto("Praha", 1384732);
        sit.vlozMesto("Brno", 400566);
        sit.vlozMesto("Jihlava", 54005);
        sit.vlozMesto("Plzen", 185599);
        sit.vlozMesto("Olomouc", 102293);
        sit.vlozMesto("Liberec", 108090);
        sit.vlozMesto("Znojmo", 34797);
        sit.vlozKomunikaci("Praha", "Jihlava", "D1", TridaKomunikace.DALNICE);
        sit.vlozKomunikaci("Jihlava", "Brno", "D1", TridaKomunikace.DALNICE);
        sit.vlozKomunikaci("Praha", "Plzen", "D5", TridaKomunikace.DALNICE);
        sit.vlozKomunikaci("Praha", "Liberec", "35", TridaKomunikace.I_TRIDA);
        sit.vlozKomunikaci("Brno", "Olomouc", "D46", TridaKomunikace.DALNICE);
        sit.vlozKomunikaci("Brno", "Znojmo", "52", TridaKomunikace.I_TRIDA);
        sit.vlozKomunikaci("Jihlava", "Znojmo", "38", TridaKomunikace.I_TRIDA);
        return sit;
    }
}
