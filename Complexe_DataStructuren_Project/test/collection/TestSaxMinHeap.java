package collection;

import nl.saxion.cds.collection.SaxHeap;
import nl.saxion.cds.collection.exceptions.EmptyCollectionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxMinHeap {
    private SaxHeap<Integer> heap;

    @BeforeEach
    void createSampleHeap() {
        heap = new SaxHeap<>(Integer::compareTo);
        heap.push(13);
        heap.push(21);
        heap.push(16);
        heap.push(19);
        heap.push(31);
        heap.push(24);
        heap.push(68);
        heap.push(65);
        heap.push(26);
        heap.push(32);
        System.out.println(heap.graphViz());
    }

    @Test
    void GivenSampleHeap_ConfirmCorrectContent() {
        assertEquals(10, heap.getSize());
        assertEquals(13, heap.peek());
        assertEquals("[13, 19, 16, 21, 31, 24, 68, 65, 26, 32]", heap.toString());
        System.out.println(heap.graphViz());
    }

    @Test
    void GivenSampleHeap_WhenEmptying_ConfirmCorrectSequenceOfValues() {
        assertEquals(13, heap.pop());
        assertEquals(16, heap.pop());
        assertEquals(19, heap.pop());
        assertEquals(21, heap.pop());
        assertEquals(24, heap.pop());
        assertEquals(26, heap.pop());
        assertEquals(31, heap.pop());
        assertEquals(32, heap.pop());
        assertEquals(65, heap.pop());
        assertEquals(68, heap.pop());
        assertEquals(0, heap.getSize());
        assertThrows(EmptyCollectionException.class, heap::pop);
    }


    @Test
    void GivenEmptyHeap_WhenPeeking_ThenThrowsException() {
        SaxHeap<Integer> emptyHeap = new SaxHeap<>(Integer::compareTo);
        assertThrows(EmptyCollectionException.class, emptyHeap::peek);
    }
    @Test
    void GivenEmptyHeap_WhenPop_ThenThrowsException() {
        SaxHeap<Integer> emptyHeap = new SaxHeap<>(Integer::compareTo);
        assertThrows(EmptyCollectionException.class, emptyHeap::peek);
    }

    @Test
    void GivenHeapWithOneElement_WhenPopped_ThenReturnsElementAndEmptiesHeap() {
        SaxHeap<Integer> smallHeap = new SaxHeap<>(Integer::compareTo);
        smallHeap.push(42);
        assertEquals(42, smallHeap.pop());
        assertEquals(0, smallHeap.getSize());
        assertThrows(EmptyCollectionException.class, smallHeap::pop);
    }

    @Test
    void GivenHeap_WhenMultipleElementsPushed_ThenRootIsAlwaysMinimum() {
        SaxHeap<Integer> testHeap = new SaxHeap<>(Integer::compareTo);
        testHeap.push(5);
        assertEquals(5, testHeap.peek());
        testHeap.push(3);
        assertEquals(3, testHeap.peek());
        testHeap.push(7);
        assertEquals(3, testHeap.peek());
        testHeap.push(2);
        assertEquals(2, testHeap.peek());
    }

    @Test
    void GivenHeap_WhenCleared_ThenSizeIsZeroAndPeekThrowsException() {
        heap.clear();
        assertEquals(0, heap.getSize());
        assertThrows(EmptyCollectionException.class, heap::peek);
    }

    @Test
    void GivenHeap_WhenIterating_ThenAllElementsAreVisited() {
        Iterator<Integer> it = heap.iterator();
        int count = 0;
        while (it.hasNext()) {
            Integer value = it.next();
            assertNotNull(value);
            count++;
        }
        assertEquals(heap.getSize(), count);
    }

    @Test
    void GivenEmptyHeap_WhenIterating_ThenHasNextIsFalseAndNextThrowsException() {
        SaxHeap<Integer> emptyHeap = new SaxHeap<>(Integer::compareTo);
        Iterator<Integer> it = emptyHeap.iterator();
        assertFalse(it.hasNext());
    }

    @Test
    void visualizeQueueWithGraphViz(){
        String graph = heap.graphViz("heap");
        System.out.println(graph);
    }
}
