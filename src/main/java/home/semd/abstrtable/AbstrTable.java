package home.semd.abstrtable;

import home.semd.fifo.AbstrFIFO;
import home.semd.lifo.AbstrLIFO;
import home.semd.abstrtable.eTypProhl;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class AbstrTable <K extends Comparable<K>, V> {
    class Node {
        K key;
        V value;
        Node left;
        Node right;

        public Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
        
    }
    
    Node root;
    
    public void vloz (K key, V value){
        
        if (key == null) {
            throw new IllegalArgumentException("Klic nesmi byt null");
        }
        
        
        if (root == null){
            root = new Node (key, value);
            
            return;
        }
        
        Node current = root;
        
        while (true){ 
            
            if (key.compareTo(current.key) < 0){
                if (current.left == null){
                    current.left = new Node (key, value);
                    
                    break;
                }
                
                else if (current.left != null){
                    current = current.left;
                }
            }
            else if (key.compareTo(current.key) > 0){
                if (current.right == null){
                    current.right = new Node (key, value);
                    break;
                }
                else if (current.right != null){
                    current = current.right;
                }
            }
            else{
                throw new IllegalArgumentException("Klic jiz existuje");
            }
            
            
            
        }
    }
    
    public V najdi (K key){
        
        if (key == null) {
                throw new IllegalArgumentException("Klic nesmi byt null");
            }
        
        Node current = root;
        
        while (current != null){
            
            if (key.compareTo(current.key) < 0) {
                current = current.left;
            }
            else if (key.compareTo(current.key) > 0) {
                current = current.right;
            }
            else {
                return current.value;
            }
            
            
        }
        
        return null;
    }
    
    public boolean jePrazdny() {
        
        if (root == null){
            return true;
        }
        else{
            return false;
        } 
    }
    
    public void zrus(){
        root = null;
    }
    
    public V odeber(K key){
        
        Node parent = null;
        Node current = root;
        
        if (key == null) {
            throw new IllegalArgumentException("Klic nesmi byt null");
        }
        
        while (current != null){
            if (key.compareTo(current.key) < 0){
                parent = current;
                current = current.left;
            }
            else if (key.compareTo(current.key) > 0){
                parent = current;
                current = current.right;
            }
            else {
                break;
            }
        } 
        
        if (current == null){
            return null;
        }
        
        V removedValue = current.value;
        
        if (current.left == null && current.right == null){
            if (parent == null){
                root = null;
            }
            else if (parent.left == current){
                parent.left = null;
            }
            else if (parent.right == current){
                parent.right = null;
            }
        }
        else if (current.left != null && current.right == null){
            if (parent == null){
                root = current.left;
            }
            else if (parent.left == current){
                parent.left = current.left;
            }
            else {
                parent.right = current.left;  
            }
        }
        else if (current.left == null && current.right != null){
            if (parent == null){
                root = current.right;
            }
            else if (parent.left == current){
                parent.left = current.right;
            }
            else {
                parent.right = current.right;
            }
        }
        
        else if (current.left != null && current.right != null) {
            Node successor = current.right;
            Node successorParent = current;

            while (successor.left != null) {
                successorParent = successor;
                successor = successor.left;
            }

            if (successorParent == current) {
                current.right = successor.right;
            } else {
                successorParent.left = successor.right;
            }

            current.key = successor.key;
            current.value = successor.value;
        }
        return removedValue;
    }
    
    private class InOrderIterator implements Iterator<V>{
        private AbstrLIFO<Node> stack = new AbstrLIFO<>();
        
        public InOrderIterator() {
            Node current = root;

            while (current != null) {
                stack.vloz(current);
                current = current.left;
            }
        }
        
        @Override
        public boolean hasNext() {
            return !stack.jePrazdny();
        }
        
        @Override
        public V next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            
            Node current = stack.odeber();
            Node right = current.right;
            
            while (right != null){
                stack.vloz(right);
                right = right.left;
            }
            
            return current.value;
        }
        
    }
    
    public Iterator<V> vytvorInOrderIterator() {
        return new InOrderIterator();
    }
    
    private class LevelOrderIterator implements Iterator<V>{
        
        private AbstrFIFO<Node> queue = new AbstrFIFO<>();
        
        public LevelOrderIterator(){
            if (root != null){
                queue.vloz(root);
            }
        }
            
        @Override
        public boolean hasNext() {
            return !queue.jePrazdny();
        }
        
        @Override
        public V next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            
            Node current = queue.odeber();
            
            if (current.left != null){
                queue.vloz(current.left);
            }
            if (current.right != null){
                queue.vloz(current.right);
            }
            return current.value;
        }
    
    }
    
    public Iterator<V> vytvorLevelOrderIterator() {
        return new LevelOrderIterator();
    }
    
    public Iterator<V> vytvorIterator(eTypProhl typ) {
        if (typ == eTypProhl.IN_ORDER){
            return new InOrderIterator();
        }
        else if (typ == eTypProhl.LEVEL_ORDER){
            return new LevelOrderIterator();
        }
        else {
            throw new IllegalArgumentException("Neznamy typ prohlizeni");
        }
    }
    
    public void najdiVRozsahu(K od, K doKlice, java.util.List<V> vysledek) {
        if (od == null || doKlice == null || vysledek == null) {
            throw new IllegalArgumentException("Argument nesmi byt null");
        }

        if (od.compareTo(doKlice) > 0) {
            throw new IllegalArgumentException("Neplatny rozsah");
        }

        najdiVRozsahu(root, od, doKlice, vysledek);
    }
    
    private void najdiVRozsahu(Node current, K od, K doKlice, java.util.List<V> vysledek) {
        if (current == null) {
            return;
        }    
        if (current.key.compareTo(od) < 0){
            najdiVRozsahu(current.right, od, doKlice, vysledek);
        }
        else if (current.key.compareTo(doKlice) > 0){
            najdiVRozsahu(current.left, od, doKlice, vysledek);
        }
        else{
            najdiVRozsahu(current.left, od, doKlice, vysledek);
            vysledek.add(current.value);
            najdiVRozsahu(current.right, od, doKlice, vysledek);
        }
        
        
        
    }
}

