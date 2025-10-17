package collection;
import nl.saxion.cds.collection.SaxBinarySearchTree;
import nl.saxion.cds.collection.SaxQueue;
import nl.saxion.cds.collection.exceptions.ElementNotFoundException;
import nl.saxion.cds.collection.exceptions.EmptyCollectionException;
import nl.saxion.cds.collection.exceptions.NullNotAllowedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxQueue {
    private SaxQueue<Integer> queue;

    @BeforeEach
    void givenEmptyQueue() {
        queue = new SaxQueue<>();
    }

    @Test
    void GivenEmptyQueue_whenPush_thenSizeIncreases() {
        queue.push(10);
        assertEquals(1, queue.getSize());
        queue.push(20);
        assertEquals(2, queue.getSize());
    }

    @Test
    void GivenQueueWithElements_whenPop_thenReturnsFrontElement() throws EmptyCollectionException {
        queue.push(1);
        queue.push(2);
        queue.push(3);

        int front = queue.pop();
        assertEquals(1, front);
        assertEquals(2, queue.getSize());

        front = queue.pop();
        assertEquals(2, front);
        assertEquals(1, queue.getSize());
    }

    @Test
    void GivenQueueWithElements_whenPeek_thenReturnsFrontWithoutRemoving() throws EmptyCollectionException {
        queue.push(5);
        queue.push(10);

        int front = queue.peek();
        assertEquals(5, front);
        assertEquals(2, queue.getSize());
    }

    @Test
    void GivenEmptyQueue_whenPop_thenThrowsEmptyCollectionException() {
        assertThrows(EmptyCollectionException.class, queue::pop);
    }

    @Test
    void GivenEmptyQueue_whenPeek_thenThrowsEmptyCollectionException() {
        assertThrows(EmptyCollectionException.class, queue::peek);
    }

    @Test
    void GivenQueueWithElements_whenClear_thenSizeZero() throws EmptyCollectionException {
        queue.push(1);
        queue.push(2);
        queue.clear();
        assertEquals(0, queue.getSize());
        assertThrows(EmptyCollectionException.class, queue::peek);
    }

    @Test
    void GivenQueueWithElements_whenIterated_thenIteratesFromFrontToRear() {
        queue.push(1);
        queue.push(2);
        queue.push(3);

        Iterator<Integer> it = queue.iterator();
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertEquals(3, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }
    @Test
    void GivenQueueWithElements_whenToString_thenContainsElements() {
        SaxQueue<String> queue = new SaxQueue<>();
        queue.push("A");

        String s = queue.toString();
        assertNotNull(s);
        assertTrue(s.contains("A"));
    }


    @Test
    void visualizeQueueWithGraphViz(){
        queue.push(1);
        queue.push(2);
        queue.push(3);
        queue.push(4);
        queue.push(5);

        String graph = queue.graphViz("myqueue");
        System.out.println(graph);
    }
}
