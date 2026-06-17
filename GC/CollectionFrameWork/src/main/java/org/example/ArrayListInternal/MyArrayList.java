package org.example.ArrayListInternal;

public class MyArrayList<E> {

    // default capacity
    private static final int DEFAULT_CAPACITY = 10;

    // Internal array to store elements
    private Object[] elementData;

    // current number of elements
    private  int size;

    // Constructor
    public MyArrayList(){
        elementData = new Object[DEFAULT_CAPACITY];
        size = 0;
    }
    //Add elements
    public void add(E element){
        if(size == elementData.length){
            grow();
        }
        elementData[size] = element;
        size++;
    }

    // Get Element
    public E get(int index){
        if(index >=size || index < 0){
            throw new IndexOutOfBoundsException();
        }
        return (E) elementData[index];
    }

    //Remove Element
    public E remove(int index){
        if(index >=size || index < 0){
            throw new IndexOutOfBoundsException();
        }

        E removedElement = (E) elementData[index];

        // Shift Element left
        for(int i =index;i < size - 1;i++){
            elementData[i] = elementData[i+1];
        }
        elementData[size-1] = null;
        size--;

        return removedElement;
    }

    // Increase array size
    private void grow(){

        int newCapacity = elementData.length + (elementData.length / 2);
        Object[] newArray = new Object[newCapacity];

        for(int i=0;i<elementData.length;i++){
            newArray[i] = elementData[i];
        }
        elementData = newArray;
    }

    // current size
    public int size(){
        return  size;
    }


}
