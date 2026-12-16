package home.semd.abstrdoublelist;

import java.util.NoSuchElementException;

import java.util.Iterator;

public class AbstrDoubleList<T> implements IAbstrDoubleList<T> {

    private class Element {
        T data;
        Element next;
        Element previous;
        
        private Element(T data){
            this.data = data;
            
        }
        
    }
    
    Element first;
    Element last;
    Element current;
    
    @Override
    public boolean jePrazdny(){
        return first == null;
    }
    
    @Override
    public void zrus(){
        first = null;
        last = null;
        current = null;
    }
    
    @Override
    public void vlozPrvni(T data){
        if (data == null) {
            throw new NullPointerException("Data nesmí být null.");
        }
        
        Element newElement = new Element(data);
        
        if (first == null){
            first = newElement;
            last = newElement;
        }else{
            newElement.next = first;
            first.previous = newElement;
            first = newElement;
        }
    }
    
    @Override
    public void vlozPosledni(T data){
        if (data == null) {
            throw new NullPointerException("Data nesmí být null.");
        }
        
        Element newElement = new Element(data);
        
        if (first == null){
            first = newElement;
            last = newElement;
        }else{
            newElement.previous = last;
            last.next = newElement;
            last = newElement;
        }
        
    }
    
    @Override
    public void vlozNaslednika(T data){
        Element newElement = new Element(data);
        
        if (current == null){
            throw new IllegalStateException("Aktuální prvek není nastaven.");
        }else if (current.next == null){
            newElement.previous = current;
            current.next = newElement;
            last = newElement;
        }else{
            newElement.next = current.next;
            newElement.previous = current;
        
            current.next.previous = newElement;
            current.next = newElement;
        }
        
        
    }
    
    @Override
    public void vlozPredchudce(T data){
        Element newElement = new Element(data);
        
        if (current == null){
            throw new IllegalStateException("Aktuální prvek není nastaven.");
        }else if (current.previous == null){
            current.previous = newElement;
            newElement.next = current;
            first = newElement;
        }else{
            newElement.next = current;
            newElement.previous = current.previous;
            
            current.previous.next = newElement;
            current.previous = newElement;
        }
    }
    
    @Override
    public T zpristupniAktualni(){
        if (current == null){
           throw new IllegalStateException("Seznam je prázdný.");
        }
        return current.data;
    }
    
    @Override
    public T zpristupniPrvni(){
        if (first == null){
            throw new IllegalStateException("Seznam je prázdný.");
        }
        
        current = first;
        return current.data;
    }
    
    @Override
    public T zpristupniPosledni(){
        if (last == null){
            throw new IllegalStateException("Seznam je prázdný.");
        }
        
        current = last;
        return current.data;
    }
    
    @Override
    public T zpristupniNaslednika(){
        if (current == null){
            throw new IllegalStateException("Seznam je prázdný.");
        }else if (current.next == null){
            throw new IllegalStateException("Následník neexistuje.");
        }
        
        current = current.next;
        return current.data;
    }
    
    @Override
    public T zpristupniPredchudce(){
        if (current == null){
            throw new IllegalStateException("Seznam je prázdný.");
        }else if (current.previous == null){
            throw new IllegalStateException("Předchůdce neexistuje.");
        }
        
        current = current.previous;
        return current.data;
    }
    
    @Override
    public T odeberPrvni() {
        if (first == null) {
            throw new IllegalStateException("Seznam je prázdný.");
        }

        T data = first.data;
        boolean bylAktualni = current == first;

        if (first == last) {
            first = null;
            last = null;
            current = null;
        } else {
            first = first.next;
            first.previous = null;

            if (bylAktualni) {
                current = first;
            }
        }

        return data;
    }
    
    @Override
    public T odeberPosledni() {
        if (first == null) {
            throw new IllegalStateException("Seznam je prázdný.");
        }

        T data = last.data;
        boolean bylAktualni = current == last;

        if (first == last) {
            first = null;
            last = null;
            current = null;
        } else {
            last = last.previous;
            last.next = null;

            if (bylAktualni) {
                current = first;
            }
        }

        return data;
    }
    
    @Override
    public T odeberAktualni(){
        if (first == null){
            throw new IllegalStateException("Seznam je prázdný.");
        }else if (current == null){
            throw new IllegalStateException("Aktuální prvek není nastaven.");
        }
        
        T data = current.data;
        
        if (first == last){
            last = null;
            first = null;
        }else if (current == first){
            first = first.next;
            first.previous = null;
        }else if (current == last){
            last = last.previous;
            last.next = null;
        }else{
            current.previous.next = current.next;
            current.next.previous = current.previous;
        }
        
        current = first;
        return data;
    }
    
    @Override
    public T odeberNaslednika() {
    if (first == null) {
        throw new IllegalStateException("Seznam je prázdný.");
    } else if (current == null) {
        throw new IllegalStateException("Aktuální prvek není nastaven.");
    } else if (current.next == null) {
        throw new IllegalStateException("Následník neexistuje.");
    }

    T data = current.next.data;

    if (current.next == last) {
        last = current;
        current.next = null;
    } else {
        current.next = current.next.next;
        current.next.previous = current;
    }

    return data;
    }
    
    @Override
    public T odeberPredchudce() {
    if (first == null) {
        throw new IllegalStateException("Seznam je prázdný.");
    } else if (current == null) {
        throw new IllegalStateException("Aktuální prvek není nastaven.");
    } else if (current.previous == null) {
        throw new IllegalStateException("Předchůdce neexistuje.");
    }

    T data = current.previous.data;

    if (current.previous == first) {
        first = current;
        current.previous = null;
    } else {
        current.previous = current.previous.previous;
        current.previous.next = current;
    }

    return data;
    }
    
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {

            private Element currentIterator = first;

            @Override
            public boolean hasNext() {
                return currentIterator != null;
            }

            @Override
            public T next() {
                
                if (currentIterator == null) {
                    throw new NoSuchElementException();
                }
                
                T data = currentIterator.data;
                currentIterator = currentIterator.next;
                return data;
            }
        };
    }
    
    public boolean maNaslednika() {
        return current != null && current.next != null;
    }
    
}

