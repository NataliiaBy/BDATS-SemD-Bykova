package home.semd.lifo;

import home.semd.abstrdoublelist.AbstrDoubleList;
import home.semd.abstrdoublelist.AbstrDoubleList;

public class AbstrLIFO<T> {
    private AbstrDoubleList<T> list = new AbstrDoubleList<>();
    
    public void vloz(T data){
        list.vlozPosledni(data);
    }
    
    public T odeber(){
        return list.odeberPosledni();
    }
    
    public boolean jePrazdny(){
        return list.jePrazdny();
    }
    
    public boolean hasNext(){
        return !list.jePrazdny();
    }
    
    public void zrus() {
        list.zrus();
    }
}
