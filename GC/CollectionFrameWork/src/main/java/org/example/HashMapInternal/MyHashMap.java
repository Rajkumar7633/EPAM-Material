package org.example.HashMapInternal;

public class MyHashMap<K,V> {


    // Node Class

    static class Node<K, V>{
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value){
            this.key =key;
            this.value = value;
        }
    }
    // Constants
    private static final int DEFAULT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;


    // Instance Variable

    private Node<K, V>[] table;
    private  int size;
    private int threshold;

    // Constructor
    @SuppressWarnings("unchecked")
    public MyHashMap(){
        table =new Node[DEFAULT_CAPACITY];
        threshold = (int) (DEFAULT_CAPACITY * LOAD_FACTOR);
        size = 0;
    }

    // PUT
    public void put(K key, V value){
        int index = getIndex(key);
        Node<K, V> head = table[index];

        // Bucket empty
        if (head == null){
            table[index] = new Node<>(key, value);
            size++;
        }
        else{
            Node<K, V> current = head;
            while(true){
                if(current.key.equals(key)){
                    current.value = value;
                    return;
                }

                if(current.next == null){
                    break;
                }
                current = current.next;
            }
            current.next = new Node<>(key, value);
            size++;
        }
        if(size > threshold){
            resize();
        }

    }

    // GET
    public V get(K key){
        int index = getIndex(key);
        Node<K, V> current = table[index];
        while (current != null){
            if(current.key.equals(key)){
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    // REMOVE

    public V remove(K key){
        int index = getIndex(key);
        Node<K,V> current = table[index];
        Node<K,V> previous = null;
        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;

                return current.value;
            }

            previous = current;
            current = current.next;
        }
        return null;
    }

    // RESIZE + REHASH

    @SuppressWarnings("unchecked")
    private void resize(){
        System.out.println("Resizing from "+ table.length + " to " + (table.length * 2));

        Node<K,V>[] oldTable =table;
        int newCapacity = table.length * 2;
        Node<K, V>[] newTable = new Node[newCapacity];

        // Rehash all entries
        for(int i =0;i<oldTable.length;i++){
            Node<K,V> current = oldTable[i];
            while(current != null){
                Node<K, V> next  =current.next;
                int newIndex = Math.abs(current.key.hashCode()) % newCapacity;

                current.next= newTable[newIndex];
                newTable[newIndex] = current;
                current = next;
            }
        }

        table = newTable;
        threshold = (int) (newCapacity * LOAD_FACTOR);

    }

    // // Index Calculation
    private  int getIndex(K key){
        return Math.abs(key.hashCode()) % table.length;
    }

    // Size
    public int size(){
        return size;
    }

    // Print Map
    public void printMap(){
        System.out.println("\nCapacity: "+ table.length);

        System.out.println("Threshold: "+ threshold);

        System.out.println("Size: " + size);

        for(int i =0;i<table.length;i++){
            System.out.println("Bucket: "+ i + " -> ");
            Node<K, V> current = table[i];
            while(current != null){
                System.out.println(
                        "[" + current.key + "=" + current.value + "] -> ");
                current = current.next;
            }
            System.out.println("null");
        }
    }

    static void main(String[]args) {
        MyHashMap<Integer, String> map = new MyHashMap<>();
        map.put(1, "Raj");
        map.put(2, "Amit");
        map.put(3, "Jhon");
        System.out.println(map.get(2));

        map.remove(2);
        // Trigger resize
        for(int i =4;i<=20;i++){
            map.put(i, "User-" + i);
        }
        map.printMap();
    }
}
