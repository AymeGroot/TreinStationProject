package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.DuplicateKeyException;
import nl.saxion.cds.collection.exceptions.KeyNotFoundException;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class SaxHashMap<K, T> implements SaxCollection<T> {

    private static final int DEFAULT_CAPACITY = 31;

    private final SaxArrayList<SaxList<Entry>> buckets;
    private int size = 0;
    private final int capacity;

    public SaxHashMap() {
        this(DEFAULT_CAPACITY);
    }

    public SaxHashMap(int capacity) {
        this.capacity = capacity;
        buckets = new SaxArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            buckets.addElement(null);
        }
    }

    private class Entry {
        K key;
        T value;

       public Entry(K key, T value) {
            this.key = key;
            this.value = value;
        }
    }

    private int getBucketIndex(K key) {
        return key.hashCode() % capacity;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.getSize(); i++) {
            SaxList<Entry> bucket = buckets.getElementAt(i);
            if (bucket != null) {
                bucket.clear();
            }
        }
        size = 0;
    }



    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(name).append(" {\n");
        sb.append("    rankdir=LR;\n");

        // Buckets als knopen
        for (int i = 0; i < buckets.getSize(); i++) {
            sb.append("    bucket").append(i)
                    .append(" [label=\"bucket ").append(i).append("\"];\n");
        }

        // Entries in elke bucket
        for (int i = 0; i < buckets.getSize(); i++) {
            SaxList<Entry> bucket = buckets.getElementAt(i);
            if (bucket == null) continue;
            String prevNode = "bucket" + i;

            for (int j = 0; j < bucket.getSize(); j++) {
                Entry entry = bucket.getElementAt(j);
                String entryNode = "entry" + i + "_" + j;

                sb.append("    ").append(entryNode)
                        .append(" [label=\"").append(entry.key)
                        .append(" : ").append(entry.value).append("\"];\n");

                sb.append("    ").append(prevNode)
                        .append(" -> ").append(entryNode).append(";\n");

                prevNode = entryNode;
            }
        }

        sb.append("}\n");
        return sb.toString();
    }

    private Entry getEntry(K key) {
        int index = getBucketIndex(key);
        SaxList<Entry> bucket = buckets.getElementAt(index);
        if (bucket == null) return null;
        for (Entry entry : bucket) {
            if (entry.key.equals(key)) return entry;
        }
        return null;
    }


    public boolean containsKey(K key) {
        return getEntry(key) != null;
    }

    public T get(K key) {
        Entry entry = getEntry(key);
        if (entry != null) return entry.value;
        throw new KeyNotFoundException(key.toString());
    }

    public void put(K key, T value) throws DuplicateKeyException {
        int index = getBucketIndex(key);
        SaxList<Entry> bucket = buckets.getElementAt(index);

        if (bucket == null) {
            bucket = new SaxList<>();
            buckets.setElementAt(bucket, index);
        }

        for (Entry entry : bucket) {
            if (entry.key.equals(key)) throw new DuplicateKeyException(key.toString());
        }
        bucket.addElement(new Entry(key, value));
        size++;
    }

    public T remove(K key) throws KeyNotFoundException {
        int index = getBucketIndex(key);
        SaxList<Entry> bucket = buckets.getElementAt(index);
        if (bucket == null) throw new KeyNotFoundException(key.toString());

        for (int i = 0; i < bucket.getSize(); i++) {
            Entry entry = bucket.getElementAt(i);
            if (entry.key.equals(key)) {
                bucket.removeElementAt(i);
                size--;
                return entry.value;
            }
        }
        throw new KeyNotFoundException(key.toString());
    }


    public SaxList<K> getKeys() {
        SaxList<K> keys = new SaxList<>();
        for (int i = 0; i < buckets.getSize(); i++) {
            SaxList<Entry> bucket = buckets.getElementAt(i);
            if (bucket == null) continue;
            for (Entry entry : bucket) {
                keys.addElement(entry.key);
            }
        }
        return keys;
    }


    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            int bucketIndex = 0;
            int entryIndex = 0;

            @Override
            public boolean hasNext() {
                while (bucketIndex < buckets.getSize()) {
                    SaxList<Entry> bucket = buckets.getElementAt(bucketIndex);
                    if (bucket != null && entryIndex < bucket.getSize()) return true;
                    bucketIndex++;
                    entryIndex = 0;
                }
                return false;
            }

            @Override
            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                return buckets.getElementAt(bucketIndex).getElementAt(entryIndex++).value;
            }
        };
    }

}
