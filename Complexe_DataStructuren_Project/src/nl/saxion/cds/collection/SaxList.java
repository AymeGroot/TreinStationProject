package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.ElementNotFoundException;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class SaxList<T> implements SaxIndexedCollection<T> {
    private int size;
    private SaxListNode<T> head;
    private SaxListNode<T> tail;


    public SaxList() {
        size = 0;
        head = null;
        tail = null;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public void clear() {
        // Clear all references, so the GC can clean the memory
        SaxListNode<T> next = null;
        for (SaxListNode<T> node = head; node != null; node = next) {
            next = node.next;
            node.next = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        StringBuilder builder = new StringBuilder();
        builder.append("digraph ").append(name).append(" {\n");
        builder.append("  rankdir=LR;\n"); // left to right

        SaxListNode<T> current = head;
        int index = 0;

        // Maak nodes voor elk element
        while (current != null) {
            String label = (current.getData() == null ? "NULL" : current.getData().toString());
            builder.append(String.format("  node%d [label=\"%s\"];\n", index, label));
            current = current.getNext();
            index++;
        }

        // Verbind de nodes met next en prev pointers
        for (int i = 0; i < index - 1; i++) {
            builder.append(String.format("  node%d -> node%d;\n", i, i + 1));       // next pointer
            builder.append(String.format("  node%d -> node%d [dir=back];\n", i + 1, i)); // prev pointer
        }

        builder.append("}\n");
        return builder.toString();
    }

    @Override
    public String toString() {
        return defaultToString();
    }

    /**
     * Add an element to the end of a list
     *
     * @param element the element to add to this collection.
     */
    @Override
    public void addElement(T element) {
        SaxListNode<T> newNode = new SaxListNode<>(element);
        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.setNext(newNode);
            newNode.setPrev(tail);
            tail = newNode;
        }
        size++;
    }

    /**
     * Add (insert) an element at the given index
     *
     * @param element the element to add to this collection.
     * @param index   where the element is inserted.
     * @throws IndexOutOfBoundsException when the index references an invalid position
     */
    @Override
    public void addElementAt(T element, int index) throws IndexOutOfBoundsException {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException(index);

        if (index == size) {
            addElement(element);
            return;
        }
        SaxListNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }

        SaxListNode<T> newNode = new SaxListNode<>(element);
        newNode.setNext(current);
        newNode.setPrev(current.getPrev());

        if (current.getPrev() != null) {
            current.getPrev().setNext(newNode);
        } else {
            head = newNode;
        }
        current.setPrev(newNode);

        size++;
    }

    @Override
    public void setElementAt(T element, int index) throws IndexOutOfBoundsException {
        // Done!
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
        SaxListNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        current.setData(element);
    }

    @Override
    public T getElementAt(int index) throws IndexOutOfBoundsException {
        // Done!
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);

        SaxListNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current.getData();
    }

    @Override
    public T getLastElement() throws IndexOutOfBoundsException {
        // Done!
        if(size == 0) throw new IndexOutOfBoundsException();
        return tail.getData();
    }

    @Override
    public T removeElementAt(int index) throws IndexOutOfBoundsException {
        // Done!
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
        SaxListNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }

        T data = current.getData();
        if(current.getPrev() != null) {
            current.getPrev().setNext(current.getNext());
        }else{
            head = current.getNext();
        }

        if(current.getNext() != null) {
            current.getNext().setPrev(current.getPrev());
        } else{
            tail = current.getPrev();
        }
        size--;
        return data;

    }

    @Override
    public boolean isSorted() {
        //Done!
        if(size < 2) return true;
        SaxListNode<T> current = head;
        while(current.getNext() != null){
            Comparable<T> comparable = (Comparable<T>) current.getData();
            if(comparable.compareTo(current.getNext().getData()) > 0) return false;
            current = current.getNext();
        }
        return true;
    }

    /**
     * Sort the collection in place in ascending order,
     * using a simple O(N2) sorting algorithm: selection sort
     *
     * @param comparator sorting comparator
     */
    @Override
    public void sort(Comparator<T> comparator) {
        // Done!
        if (size < 2) return;
        for (SaxListNode<T> i = head; i != null; i = i.getNext()) {
            SaxListNode<T> min = i;
            for (SaxListNode<T> j = i.getNext(); j != null; j = j.getNext()) {
                if (comparator.compare(j.getData(), min.getData()) < 0) {
                    min = j;
                }
            }
            if (min != i) {
                T tmp = i.getData();
                i.setData(min.getData());
                min.setData(tmp);
            }
        }
    }

    @Override
    public int getIndexOfElement(T element) throws ElementNotFoundException {
        // Done!
        SaxListNode<T> current = head;
        int idx = 0;
        while (current != null) {
            if (element == null ? current.getData() == null : element.equals(current.getData())) {
                return idx;
            }
            current = current.getNext();
            idx++;
        }
        throw new ElementNotFoundException(String.valueOf(element));
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private SaxListNode<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) throw new NoSuchElementException();
                T value = current.getData();
                current = current.getNext();
                return value;
            }
        };
    }
}
