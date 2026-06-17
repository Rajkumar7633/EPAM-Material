package org.example.LinkedHashmapInternal;

public class MyLinkedHashMap<K,V> {

    static class Node<K, V>{
        K key;
        V value;

        Node<K, V> next;
        Node<K,V> before;
        Node<K, V> after;

        Node(K key, V value){
            this.key = key;
            this.value = value;
        }
    }

    private Node<K,V>[] table;

    private Node<K,V> head;
    private  Node<K,V> tail;

    @SuppressWarnings("unchecked")
    public MyLinkedHashMap(){
       table = new Node[16];
    }

    public int index(K key){
        return Math.abs(key.hashCode()) % table.length;
    }
    public void put(K key, V value){
        int idx = index(key);
        Node<K, V> node = new Node<>(key, value);
        node.next = table[idx];
        table[idx] = node;
        linkLast(node);
    }


    private void linkLast(Node<K,V> node){
        if(head == null){
            head = tail = node;
            return;
        }
        tail.after = node;
        node.before = tail;
        tail = node;
    }

    public void printOrder(){
        Node<K, V> curr = head;
        while(curr != null){
            System.out.println(curr.key + "=" + curr.value);

            curr = curr.after;
        }
    }

    static void main() {
        MyLinkedHashMap<Integer, String > map = new MyLinkedHashMap<>();

        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        map.printOrder();
    }
}
