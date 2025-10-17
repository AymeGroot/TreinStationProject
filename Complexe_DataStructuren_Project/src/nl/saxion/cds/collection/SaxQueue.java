package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.EmptyCollectionException;

import java.util.Iterator;

public class SaxQueue<T> implements SaxOrderedCollection<T> {
    private final SaxList<T> list = new SaxList<>();


    @Override
    public void push(T value) {
        list.addElement(value);
    }

    @Override
    public T pop() throws EmptyCollectionException {
        if (list.getSize() == 0) {
            throw new EmptyCollectionException();
        }
        T value = list.getElementAt(0);
        list.removeElementAt(0);
        return value;
    }

    @Override
    public T peek() throws EmptyCollectionException {
       if(list.getSize() == 0) {
           throw new EmptyCollectionException();
       }
       return list.getElementAt(0);
    }

    @Override
    public int getSize() {
        return list.getSize();
    }

    @Override
    public void clear() {
        list.clear();
    }

    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(name).append(" {\n");
        sb.append("  rankdir=LR;\n"); // van front naar rear

        // Maak een node voor elk element
        for (int i = 0; i < list.getSize(); i++) {
            sb.append("  node").append(i)
                    .append(" [label=\"").append(list.getElementAt(i)).append("\"];\n");
        }

        // Verbind de nodes van front naar rear
        for (int i = 0; i < list.getSize() - 1; i++) {
            sb.append("  node").append(i).append(" -> node").append(i + 1).append(";\n");
        }

        sb.append("}\n");
        return sb.toString();
    }

    @Override
    public String toString() {
        return defaultToString();
    }

    @Override
    public Iterator<T> iterator() {
        return list.iterator();
    }
}
