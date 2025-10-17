package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.EmptyCollectionException;

import java.util.Comparator;
import java.util.Iterator;

public class SaxHeap<T> implements SaxOrderedCollection<T> {
    //implementeren min heap
    private final Comparator<T> comparator;
    private final SaxArrayList<T> arrayList = new SaxArrayList<>();

    public SaxHeap(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    @Override
    public int getSize() {
        return arrayList.getSize();
    }

    @Override
    public void clear() {
        arrayList.clear();

    }

    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        return arrayList.graphViz(name);
    }

    @Override
    public String toString() {
        return arrayList.toString();
    }

    private int leftChild(int i) {
        return i * 2 + 1;
    }

    private int rightChild(int i) {
        return i * 2 + 2;
    }

    private int parent(int i) {
        return (i - 1) / 2;
    }

    private int lastParent() {
        return arrayList.getSize() / 2 - 1;
    }

    @Override
    public void push(T element) {
        arrayList.addElement(element);
        //percolate down
        int index = arrayList.getSize() - 1;
        while (index > 0) {
            int parentIndex = parent(index);
            T parentElement = arrayList.getElementAt(parentIndex);

            if (comparator.compare(parentElement, element) <= 0) { // parent is smaller?
                break;
            }

            //move parent element to current position
            arrayList.setElementAt(parentElement, index);
            index = parentIndex;
        }
        arrayList.setElementAt(element, index);
    }

    /**
     * Removes the root element from this heap.
     *
     * @return the removed element.
     */
    @Override
    public T pop() throws EmptyCollectionException {
        // Controleer of de heap leeg is
        if (arrayList.getSize() == 0) {
            throw new EmptyCollectionException();
        }

        int lastIndex = arrayList.getSize() - 1; // Index van het laatste element
        T rootElement = arrayList.getElementAt(0); // Sla de root op (kleinste element bij min-heap)
        T lastElement = arrayList.getElementAt(lastIndex); // Sla het laatste element op
        arrayList.removeElementAt(lastIndex); // Verwijder laatste element uit de array

        // Als de heap nu leeg is, kunnen we direct de root teruggeven
        if (arrayList.getSize() == 0) {
            return rootElement;
        }

        int index = 0; // Begin bij de root voor percolate down

        // Percolate down: zolang index een ouder is
        while (index <= lastParent()) {
            int leftChild = leftChild(index);
            int rightChild = rightChild(index);

            T leftElement = arrayList.getElementAt(leftChild);
            T rightElement = rightChild < arrayList.getSize() ? arrayList.getElementAt(rightChild) : null;

            // Bepaal kleinste kind (voor min-heap)
            int smallestChildIndex;
            T smallestChildElement;

            if (rightElement == null || comparator.compare(leftElement, rightElement) <= 0) {
                smallestChildIndex = leftChild;
                smallestChildElement = leftElement;
            } else {
                smallestChildIndex = rightChild;
                smallestChildElement = rightElement;
            }

            // Als lastElement groter is dan kleinste kind, swap
            if (comparator.compare(lastElement, smallestChildElement) > 0) {
                arrayList.setElementAt(smallestChildElement, index); // kind omhoog
                index = smallestChildIndex; // ga naar kind-index voor volgende iteratie
            } else {
                break; // lastElement staat op juiste plek
            }
        }

        arrayList.setElementAt(lastElement, index); // Plaats lastElement in de juiste positie

        return rootElement; // Return de originele root (min element)
    }


    @Override
    public T peek() throws EmptyCollectionException {
        if (arrayList.getSize() == 0) {
            throw new EmptyCollectionException();
        }
        return arrayList.getElementAt(0);
    }

    @Override
    public Iterator<T> iterator() {
        return arrayList.iterator();
    }
}
