package home.semd.table;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class AbstrArrayTable<K extends Comparable<K>, V> implements IAbstrArrayTable<K, V> {
    public record Polozka<K, V>(K klic, V data) {}
    private Polozka<K, V>[] pole;
    private int pocet;
    private boolean setridena = true;

    @SuppressWarnings("unchecked")
    public AbstrArrayTable() {
        pole = (Polozka<K, V>[]) new Polozka<?, ?>[8];
    }

    private int index(K klic) {
        Objects.requireNonNull(klic, "Klic nesmi byt null.");
        if (!setridena) {
            for (int i = 0; i < pocet; i++) {
                if (pole[i].klic().compareTo(klic) == 0) return i;
            }
            return -1;
        }
        int od = 0;
        int doIndexu = pocet - 1;
        while (od <= doIndexu) {
            int stred = od + (doIndexu - od) / 2;
            int rozdil = pole[stred].klic().compareTo(klic);
            if (rozdil == 0) return stred;
            if (rozdil < 0) od = stred + 1;
            else doIndexu = stred - 1;
        }
        return -1;
    }

    @Override public V najdi(K klic) {
        int i = index(klic);
        return i < 0 ? null : pole[i].data();
    }

    @Override public void vloz(K klic, V data) {
        Objects.requireNonNull(data, "Data nesmi byt null.");
        if (index(klic) >= 0) throw new IllegalArgumentException("Klic jiz existuje: " + klic);
        if (pocet == pole.length) pole = Arrays.copyOf(pole, pole.length * 2);
        if (pocet > 0 && pole[pocet - 1].klic().compareTo(klic) > 0) setridena = false;
        pole[pocet++] = new Polozka<>(klic, data);
    }

    @Override public V odeber(K klic) {
        int i = index(klic);
        if (i < 0) return null;
        V data = pole[i].data();
        System.arraycopy(pole, i + 1, pole, i, pocet - i - 1);
        pole[--pocet] = null;
        if (pocet < 2) setridena = true;
        return data;
    }

    @Override public void setrid() {
        Arrays.sort(pole, 0, pocet, Comparator.comparing(Polozka::klic));
        setridena = true;
    }

    @Override public boolean jeSetridena() { return setridena; }
    @Override public boolean jePrazdna() { return pocet == 0; }
    @Override public int velikost() { return pocet; }

    @Override public void zrus() {
        Arrays.fill(pole, 0, pocet, null);
        pocet = 0;
        setridena = true;
    }

    @Override public Iterator<Polozka<K, V>> iterator() {
        List<Polozka<K, V>> kopie = new ArrayList<>(pocet);
        for (int i = 0; i < pocet; i++) kopie.add(pole[i]);
        return List.copyOf(kopie).iterator();
    }
}
