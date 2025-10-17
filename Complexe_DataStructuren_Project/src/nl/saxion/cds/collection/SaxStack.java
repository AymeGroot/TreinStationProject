package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.EmptyCollectionException;

import java.util.Iterator;

public class SaxStack<T> implements SaxOrderedCollection<T> {
    private final SaxList<T> list = new SaxList<>();
    int top = -1;

    @Override
    public void push(T value) {
        list.addElement(value);
        top++;
    }

    @Override
    public T pop() throws EmptyCollectionException {
            if(top == -1) {
                throw new EmptyCollectionException();
            }
            T value = list.getElementAt(top);
            list.removeElementAt(top);
            top--;
            return value;
    }

    @Override
    public T peek() throws EmptyCollectionException {
        if(top == -1) {
            throw new EmptyCollectionException();
        }
        return list.getElementAt(top);
    }

    @Override
    public int getSize() {
        return top + 1;
    }

    @Override
    public void clear() {
        list.clear();
        top = -1;
    }

    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(name).append(" {\n");
        sb.append("  rankdir=LR;\n");

        for (int i = top; i >= 0; i--) {
            sb.append("  node").append(i)
                    .append(" [label=\"").append(list.getElementAt(i)).append("\"];\n");
        }

        // Verbind de nodes met pijlen
        for (int i = top; i > 0; i--) {
            sb.append("  node").append(i).append(" -> node").append(i - 1).append(";\n");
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
