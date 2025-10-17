package collection;

import nl.saxion.cds.collection.SaxArrayList;
import nl.saxion.cds.collection.SaxList;
import nl.saxion.cds.collection.exceptions.ElementNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxList {
    private SaxList<String> list;

    @BeforeEach
    void createExampleList() {
        // Example from the Linear Data Structures and Hashing sheets
        list = new SaxList<>();
        list.addElement("2");
        list.addElement("23");
        list.addElement("a");
        list.addElement("dd");
        list.addElement("7a");
    }

    @Test
    void GivenListWith5Items_whenGetSize_Except5() {
        assertEquals(5, list.getSize());
    }

    @Test
    void GivenListWithElements_WhenGetElementAtValidIndex_ExceptCorrectElement() {
        assertEquals("2", list.getElementAt(0));
        assertEquals("dd", list.getElementAt(3));
    }

    @Test
    void GivenListWithElements_WhenGetElementAtInvalidIndex_ExceptException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.getElementAt(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.getElementAt(100));
    }

    @Test
    void GivenListWithElements_WhenSetElementAtValidIndex_ExceptElementReplaced() {
        list.setElementAt("aa", 2);
        assertEquals("aa", list.getElementAt(2));
    }

    @Test
    void GivenListWithElements_WhenSetElementAtInvalidIndex_ExceptException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.setElementAt("aa", -1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.setElementAt("aa", 100));
    }

    @Test
    void GivenListWithElements_WhenAddElementAtValidIndex_ExceptElementInserted() {
        list.addElementAt("new", 2);
        assertEquals("new", list.getElementAt(2));
        assertEquals(6, list.getSize());
    }

    @Test
    void GivenListWithElements_WhenAddElementAtInvalidIndex_ExceptException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.addElementAt("fail", -1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.addElementAt("fail", 99));
    }

    @Test
    void GivenListWithElements_WhenRemoveElementAtValidIndex_ExceptElementRemoved() {
        String removed = list.removeElementAt(1);
        assertEquals("23", removed);
        assertEquals(4, list.getSize());
        assertEquals("a", list.getElementAt(1));
    }

    @Test
    void GivenListWithElements_WhenRemoveElementAtInvalidIndex_ExceptException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.removeElementAt(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.removeElementAt(99));
    }

    @Test
    void GivenListWithElements_WhenGetLastElement_ExceptLastElement() {
        assertEquals("7a", list.getLastElement());
    }

    @Test
    void GivenEmptyList_WhenGetLastElement_ExceptException() {
        SaxList<String> emptyList = new SaxList<>();
        assertThrows(IndexOutOfBoundsException.class, emptyList::getLastElement);
    }

    @Test
    void GivenListWithElements_WhenClear_ExceptListEmpty() {
        list.clear();
        assertEquals(0, list.getSize());
        assertThrows(IndexOutOfBoundsException.class, () -> list.getElementAt(0));
    }

    @Test
    void GivenSortedAndUnsortedList_WhenCheckIsSorted_ExpectCorrectResult() {
        SaxList<Integer> sorted = new SaxList<>();
        sorted.addElement(1);
        sorted.addElement(2);
        sorted.addElement(3);
        assertTrue(sorted.isSorted());

        SaxList<Integer> unsorted = new SaxList<>();
        unsorted.addElement(3);
        unsorted.addElement(1);
        unsorted.addElement(2);
        assertFalse(unsorted.isSorted());
    }

    @Test
    void GivenListWithElements_WhenIterating_ExceptAllElementsReturned() {
        Iterator<String> iter = list.iterator();
        assertTrue(iter.hasNext());
        assertEquals("2", iter.next());
        assertEquals("23", iter.next());
        assertTrue(iter.hasNext());
    }

    @Test
    void GivenIteratorAtEnd_WhenNextCalled_ExpectException() {
        Iterator<String> it = list.iterator();
        for (int i = 0; i < list.getSize(); i++) {
            it.next();
        }
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void GivenListWithElements_WhenGetIndexOfElementCalled_ExpectException() {
        assertThrows(ElementNotFoundException.class, () -> list.getIndexOfElement("x"));
    }

    @Test
    void GivenListWithElements_WhenToStringCalled_ExpectNonNullString() {
        assertNotNull(list.toString());
    }

    @Test
    void GivenListWithElements_WhenSortedCalled_ExceptedSorted() {
        list.addElement("aa");
        list.addElement("bb");
        list.sort(String::compareTo);

        assertEquals("2", list.getElementAt(0));
        assertEquals("23", list.getElementAt(1));
        assertEquals("7a", list.getElementAt(2));
        assertEquals("a", list.getElementAt(3));
        assertEquals("aa", list.getElementAt(4));
        assertEquals("bb", list.getElementAt(5));
        assertEquals("dd", list.getElementAt(6));
    }

    @Test
    void GivenListWithElements_WhenGetIndexOfElementCalled_ExpectCorrectIndex() throws ElementNotFoundException {
        assertEquals(0, list.getIndexOfElement("2"));
        assertEquals(3, list.getIndexOfElement("dd"));
    }

    @Test
    void GivenSingleElementList_WhenRemoveElementAt_ExpectListEmpty() {
        SaxList<String> single = new SaxList<>();
        single.addElement("only");
        String removed = single.removeElementAt(0);
        assertEquals("only", removed);
        assertEquals(0, single.getSize());
    }

    @Test
    void GivenTwoElementList_WhenRemoveFirstElement_ExpectHeadUpdated() {
        SaxList<String> list2 = new SaxList<>();
        list2.addElement("first");
        list2.addElement("second");
        String removed = list2.removeElementAt(0);
        assertEquals("first", removed);
        assertEquals("second", list2.getElementAt(0));
        assertEquals(1, list2.getSize());
    }

    @Test
    void GivenTwoElementList_WhenRemoveLastElement_ExpectTailUpdated() {
        SaxList<String> list2 = new SaxList<>();
        list2.addElement("first");
        list2.addElement("last");
        String removed = list2.removeElementAt(1);
        assertEquals("last", removed);
        assertEquals("first", list2.getLastElement());
        assertEquals(1, list2.getSize());
    }

    @Test
    void GivenEmptyOrSingleElementList_WhenSortCalled_ExpectNoException() {
        SaxList<Integer> empty = new SaxList<>();
        empty.sort(Integer::compareTo);

        SaxList<Integer> single = new SaxList<>();
        single.addElement(1);
        single.sort(Integer::compareTo);
        assertEquals(1, single.getElementAt(0));
    }

    @Test
    void GivenEmptyOrSingleElementList_WhenCheckIsSorted_ExpectTrue() {
        SaxList<Integer> empty = new SaxList<>();
        assertTrue(empty.isSorted());

        SaxList<Integer> single = new SaxList<>();
        single.addElement(1);
        assertTrue(single.isSorted());
    }


    @Test
    void visualizeListWithGraphViz() {
        String graph = list.graphViz("ListGraph");
        System.out.println(graph);
    }
}
