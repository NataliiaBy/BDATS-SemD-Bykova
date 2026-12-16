package home.semd.graf;

import java.util.Iterator;
import java.util.List;

public interface IAbstrGraf<K extends Comparable<K>, V, H> {
    void vlozVrchol(K klic, V data);
    V najdiVrchol(K klic);
    V odeberVrchol(K klic);
    void vlozHranu(K od, K doVrcholu, H data);
    H najdiHranu(K od, K doVrcholu);
    H odeberHranu(K od, K doVrcholu);
    Iterator<ABSTGRAF.Vrchol<K, V>> vrcholovaProhlidka(TypProhlidky typ);
    Iterator<ABSTGRAF.Vrchol<K, V>> vrcholovaProhlidka(K start, TypProhlidky typ);
    List<ABSTGRAF.Vrchol<K, V>> vrcholy();
    List<ABSTGRAF.Hrana<K, H>> hrany();
    void setridSousednosti(K klic);
    boolean jeSousednostSetridena(K klic);
}
