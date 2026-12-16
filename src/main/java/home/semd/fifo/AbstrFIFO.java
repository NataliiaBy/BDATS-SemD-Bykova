package home.semd.fifo;

import home.semd.abstrdoublelist.AbstrDoubleList;

public class AbstrFIFO<T> {
    private AbstrDoubleList<T> list = new AbstrDoubleList<>();
    
    public void vloz (T data){
        list.vlozPosledni(data);
    }
    
    public T odeber(){
        return list.odeberPrvni();
    }
    
    public boolean jePrazdny() {
        return list.jePrazdny();
    }
    
    public void zrus() {
        list.zrus();
    }
}
