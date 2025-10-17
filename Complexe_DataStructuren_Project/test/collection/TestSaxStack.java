package collection;
import nl.saxion.cds.collection.SaxBinarySearchTree;
import nl.saxion.cds.collection.SaxQueue;
import nl.saxion.cds.collection.SaxStack;
import nl.saxion.cds.collection.exceptions.ElementNotFoundException;
import nl.saxion.cds.collection.exceptions.EmptyCollectionException;
import nl.saxion.cds.collection.exceptions.NullNotAllowedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxStack {
    private SaxStack<Integer> stack;

    @BeforeEach
    void givenEmtyStack() {
        stack = new SaxStack<>();
    }



    @Test
    void GivenEmptyStack_whenPush_thenSizeIncreases() {
        stack.push(10);
        assertEquals(1, stack.getSize());
        stack.push(20);
        assertEquals(2, stack.getSize());
    }

    @Test
    void GivenStackWithElements_whenPop_thenReturnsTopElement() throws EmptyCollectionException {
        stack.push(1);
        stack.push(2);
        stack.push(3);

        int top = stack.pop();
        assertEquals(3, top);
        assertEquals(2, stack.getSize());

        top = stack.pop();
        assertEquals(2, top);
        assertEquals(1, stack.getSize());
    }

    @Test
    void GivenStackWithElements_whenPeek_thenReturnsTopWithoutRemoving() throws EmptyCollectionException {
        stack.push(5);
        stack.push(10);

        int top = stack.peek();
        assertEquals(10, top);
        assertEquals(2, stack.getSize());
    }

    @Test
    void GivenEmptyStack_whenPop_thenThrowsEmptyCollectionException() {
        assertThrows(EmptyCollectionException.class, stack::pop);
    }

    @Test
    void GivenEmptyStack_whenPeek_thenThrowsEmptyCollectionException() {
        assertThrows(EmptyCollectionException.class, stack::peek);
    }

    @Test
    void GivenStackWithElements_whenClear_thenSizeZero() throws EmptyCollectionException {
        stack.push(1);
        stack.push(2);
        stack.clear();
        assertEquals(0, stack.getSize());
        assertThrows(EmptyCollectionException.class, stack::peek);
    }

    @Test
    void GivenStackWithElements_whenIterated_thenIteratesFromTopToBottom() {
        stack.push(1);
        stack.push(2);
        stack.push(3);

        Iterator<Integer> it = stack.iterator();
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertEquals(3, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void GivenStackWithElements_whenToString_thenContainsElements() {
        SaxStack<String> stack = new SaxStack<>();
        stack.push("A");

        String s = stack.toString();
        assertNotNull(s);
        assertTrue(s.contains("A"));
    }

    @Test
    void visualizeStackGraphViz() {
        SaxStack<String> stack = new SaxStack<>();
        stack.push("A");
        stack.push("B");
        stack.push("C");
        stack.push("D");


        String gv = stack.graphViz("Stack");
        System.out.println(gv); // kopieer naar Graphviz Online
    }

}
