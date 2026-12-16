package home.semd.table;

public interface IAbstrArrayTable<K extends Comparable<K>, V> extends Iterable<AbstrArrayTable.Polozka<K, V>> {
    V najdi(K klic);
    void vloz(K klic, V data);
    V odeber(K klic);
    void setrid();
    boolean jeSetridena();
    boolean jePrazdna();
    int velikost();
    void zrus();
}
