package ArrayListttt;
import java.util.Arrays;

public class MyArrayList<E> {

    private Object[] data;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;

    // Constructor
    public MyArrayList() {
        data = new Object[DEFAULT_CAPACITY];
    }

    // Add element at end
    public void add(E element) {
        ensureCapacity();
        data[size++] = element;
    }

    // Add element at specific index
    public void add(int index, E element) {
        checkPositionIndex(index);
        ensureCapacity();

        // Shift elements right
        for (int i = size; i > index; i--) {
            data[i] = data[i - 1];
        }

        data[index] = element;
        size++;
    }

    // Get element
    public E get(int index) {
        checkElementIndex(index);
        return (E) data[index];
    }

    // Set element
    public E set(int index, E element) {
        checkElementIndex(index);
        E oldValue = (E) data[index];
        data[index] = element;
        return oldValue;
    }

    // Remove element
    public E remove(int index) {
        checkElementIndex(index);

        E removed = (E) data[index];

        // Shift left
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }

        data[--size] = null; // avoid memory leak
        return removed;
    }

    // Return size
    public int size() {
        return size;
    }

    // Check empty
    public boolean isEmpty() {
        return size == 0;
    }

    // Clear list
    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    // Ensure capacity (1.5x growth)
    private void ensureCapacity() {
        if (size == data.length) {
            resize();
        }
    }

    // Resize using bit shifting (n + n/2)
    private void resize() {
        int newCapacity = data.length + (data.length >> 1);
        data = Arrays.copyOf(data, newCapacity);
        System.out.println("Resized to: " + newCapacity);
    }

    // Index validations
    private void checkElementIndex(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
    }

    private void checkPositionIndex(int index) {
        if (index < 0 || index > size)
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
    }

    // toString method
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(data[i]);
            if (i != size - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    // Main method to test
    public static void main(String[] args) {

        MyArrayList<Integer> list = new MyArrayList<>();

        // Add elements
        for (int i = 1; i <= 15; i++) {
            list.add(i);
        }

        System.out.println("List: " + list);
        System.out.println("Size: " + list.size());

        // Add at index
        list.add(2, 99);
        System.out.println("After inserting 99 at index 2: " + list);

        // Get element
        System.out.println("Element at index 3: " + list.get(3));

        // Set element
        list.set(3, 77);
        System.out.println("After setting index 3 to 77: " + list);

        // Remove element
        list.remove(4);
        System.out.println("After removing index 4: " + list);

        // Clear
        list.clear();
        System.out.println("After clear: " + list);
        System.out.println("Is empty: " + list.isEmpty());
    }
}
