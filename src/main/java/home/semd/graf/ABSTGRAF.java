package home.semd.graf;

import home.semd.abstrtable.AbstrTable;
import home.semd.fifo.AbstrFIFO;
import home.semd.lifo.AbstrLIFO;
import home.semd.table.AbstrArrayTable;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public class ABSTGRAF<K extends Comparable<K>, V, H> implements IAbstrGraf<K, V, H> {
    public record Vrchol<K, V>(K klic, V data) {}
    public record Hrana<K, H>(K od, K doVrcholu, H data) {}

    private class Hvezda {
        final Vrchol<K, V> vrchol;
        final AbstrArrayTable<K, Hrana<K, H>> sousede = new AbstrArrayTable<>();
        Hvezda(K klic, V data) { vrchol = new Vrchol<>(klic, data); }
    }

    // Vnejsi tabulka je BVS, kazda hvezda ma vlastni tabulku na poli.
    private final AbstrTable<K, Hvezda> tabulka = new AbstrTable<>();
    private int verze;

    @Override public void vlozVrchol(K klic, V data) {
        Objects.requireNonNull(klic, "Zadejte klic vrcholu.");
        Objects.requireNonNull(data, "Zadejte data vrcholu.");
        tabulka.vloz(klic, new Hvezda(klic, data));
        verze++;
    }

    @Override public V najdiVrchol(K klic) {
        Hvezda h = tabulka.najdi(klic);
        return h == null ? null : h.vrchol.data();
    }

    private Hvezda vyzaduj(K klic) {
        Hvezda h = tabulka.najdi(klic);
        if (h == null) throw new IllegalArgumentException("Vrchol neexistuje: " + klic);
        return h;
    }

    @Override public V odeberVrchol(K klic) {
        Hvezda h = tabulka.najdi(klic);
        if (h == null) return null;
        for (var soused : h.sousede) {
            vyzaduj(soused.klic()).sousede.odeber(klic);
        }
        tabulka.odeber(klic);
        verze++;
        return h.vrchol.data();
    }

    @Override public void vlozHranu(K od, K doVrcholu, H data) {
        Objects.requireNonNull(data, "Zadejte data hrany.");
        Hvezda prvni = vyzaduj(od);
        Hvezda druha = vyzaduj(doVrcholu);
        if (od.compareTo(doVrcholu) == 0) throw new IllegalArgumentException("Smycka neni povolena.");
        if (prvni.sousede.najdi(doVrcholu) != null) {
            throw new IllegalArgumentException("Mezi vrcholy jiz existuje komunikace.");
        }
        Hrana<K, H> hrana = new Hrana<>(prvni.vrchol.klic(), druha.vrchol.klic(), data);
        prvni.sousede.vloz(druha.vrchol.klic(), hrana);
        druha.sousede.vloz(prvni.vrchol.klic(), hrana);
        verze++;
    }

    @Override public H najdiHranu(K od, K doVrcholu) {
        Hvezda prvni = vyzaduj(od);
        vyzaduj(doVrcholu);
        Hrana<K, H> hrana = prvni.sousede.najdi(doVrcholu);
        return hrana == null ? null : hrana.data();
    }

    @Override public H odeberHranu(K od, K doVrcholu) {
        Hvezda prvni = vyzaduj(od);
        Hvezda druha = vyzaduj(doVrcholu);
        Hrana<K, H> hrana = prvni.sousede.odeber(doVrcholu);
        if (hrana == null) return null;
        druha.sousede.odeber(od);
        verze++;
        return hrana.data();
    }

    @Override public List<Vrchol<K, V>> vrcholy() {
        List<Vrchol<K, V>> vysledek = new ArrayList<>();
        tabulka.vytvorInOrderIterator().forEachRemaining(h -> vysledek.add(h.vrchol));
        return List.copyOf(vysledek);
    }

    @Override public List<Hrana<K, H>> hrany() {
        List<Hrana<K, H>> vysledek = new ArrayList<>();
        var iterator = tabulka.vytvorInOrderIterator();
        while (iterator.hasNext()) {
            Hvezda h = iterator.next();
            for (var polozka : h.sousede) {
                Hrana<K, H> hrana = polozka.data();
                if (h.vrchol.klic().compareTo(hrana.od()) == 0) vysledek.add(hrana);
            }
        }
        return List.copyOf(vysledek);
    }

    @Override public void setridSousednosti(K klic) {
        vyzaduj(klic).sousede.setrid();
        verze++;
    }

    @Override public boolean jeSousednostSetridena(K klic) {
        return vyzaduj(klic).sousede.jeSetridena();
    }

    public List<K> sousede(K klic) {
        List<K> vysledek = new ArrayList<>();
        for (var polozka : vyzaduj(klic).sousede) vysledek.add(polozka.klic());
        return List.copyOf(vysledek);
    }

    @Override public Iterator<Vrchol<K, V>> vrcholovaProhlidka(TypProhlidky typ) {
        return new Prohlidka(vrcholy(), typ);
    }

    @Override public Iterator<Vrchol<K, V>> vrcholovaProhlidka(K start, TypProhlidky typ) {
        return new Prohlidka(List.of(vyzaduj(start).vrchol), typ);
    }

    private class Prohlidka implements Iterator<Vrchol<K, V>> {
        private final TypProhlidky typ;
        private final int puvodniVerze = verze;
        private final Iterator<Vrchol<K, V>> koreny;
        private final Set<K> navstivene = new TreeSet<>();
        private final AbstrFIFO<K> fronta = new AbstrFIFO<>();
        private final AbstrLIFO<K> zasobnik = new AbstrLIFO<>();
        private Vrchol<K, V> dalsi;

        Prohlidka(List<Vrchol<K, V>> koreny, TypProhlidky typ) {
            this.typ = Objects.requireNonNull(typ, "Vyberte typ prohlidky.");
            this.koreny = koreny.iterator();
        }

        private boolean prazdne() {
            return typ == TypProhlidky.DO_SIRKY ? fronta.jePrazdny() : zasobnik.jePrazdny();
        }

        private void pridej(K klic) {
            if (typ == TypProhlidky.DO_SIRKY) fronta.vloz(klic);
            else zasobnik.vloz(klic);
        }

        @Override public boolean hasNext() {
            if (verze != puvodniVerze) throw new ConcurrentModificationException("Graf byl behem prohlidky zmenen.");
            if (dalsi != null) return true;
            while (true) {
                while (prazdne() && koreny.hasNext()) {
                    K klic = koreny.next().klic();
                    if (!navstivene.contains(klic)) pridej(klic);
                }
                if (prazdne()) return false;
                K klic = typ == TypProhlidky.DO_SIRKY ? fronta.odeber() : zasobnik.odeber();
                if (!navstivene.add(klic)) continue;
                List<K> sousedni = sousede(klic);
                if (typ == TypProhlidky.DO_SIRKY) {
                    for (K soused : sousedni) if (!navstivene.contains(soused)) pridej(soused);
                } else {
                    for (int i = sousedni.size() - 1; i >= 0; i--) {
                        if (!navstivene.contains(sousedni.get(i))) pridej(sousedni.get(i));
                    }
                }
                dalsi = vyzaduj(klic).vrchol;
                return true;
            }
        }

        @Override public Vrchol<K, V> next() {
            if (!hasNext()) throw new NoSuchElementException();
            Vrchol<K, V> vysledek = dalsi;
            dalsi = null;
            return vysledek;
        }
    }
}
