package collection;

import nl.saxion.cds.collection.SaxHashMap;
import nl.saxion.cds.collection.SaxList;
import nl.saxion.cds.collection.exceptions.DuplicateKeyException;
import nl.saxion.cds.collection.exceptions.KeyNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxHashMap {
    private SaxHashMap<Integer, String> testMap;

    @BeforeEach
    void createTestHashMap() {
        testMap = new SaxHashMap<>(11);
        testMap.put(44, "forty-four");
        testMap.put(15, "fifteen");
        testMap.put(28, "twenty-eight");
        testMap.put(41, "forty-one");
        testMap.put(19, "nineteen");
        testMap.put(32, "thirty-two");
        testMap.put(54, "fifty-four");
    }

    @Test
    void GivenNewMap_WhenCreated_thenSizeIsZero() {
        SaxHashMap<Integer, String> map = new SaxHashMap<>(10);
        assertEquals(0, map.getSize());
    }

    @Test
    void GivenNonEmptyMap_WhenGetSize_thenCorrectSize() {
        assertEquals(7, testMap.getSize());
    }

    @Test
    void GivenKeyInMap_WhenGet_thenCorrectValue() {
        assertEquals("forty-four", testMap.get(44));
        assertEquals("fifteen", testMap.get(15));
        assertEquals("thirty-two", testMap.get(32));
    }

    @Test
    void givenKeyNotInMap_whenGet_thenThrowsKeyNotFoundException() {
        assertThrows(KeyNotFoundException.class, () -> testMap.get(99));
    }

    @Test
    void givenKeyNotInMap_whenContainsKey_thenReturnsFalse() {
        assertFalse(testMap.containsKey(99));
    }

    @Test
    void GivenKeyInMap_whenContainsKey_thenReturnsTrue() {
        assertTrue(testMap.containsKey(15));
        assertTrue(testMap.containsKey(32));
    }

    @Test
    void GivenDuplicateKey_whenPut_thenThrowsDuplicateKeyException() {
        assertThrows(DuplicateKeyException.class, () -> testMap.put(44, "duplicate"));
    }

    @Test
    void GivenKeyInMap_whenRemove_thenReturnsValueAndRemoves() {
        String removed = testMap.remove(41);
        assertEquals("forty-one", removed);
        assertFalse(testMap.containsKey(41));
        assertEquals(6, testMap.getSize());
    }

    @Test
    void GivenKeyNotInMap_whenRemove_thenThrowsKeyNotFoundException() {
        assertThrows(KeyNotFoundException.class, () -> testMap.remove(999));
    }

    @Test
    void GivenMapWithElements_whenGetKeys_thenReturnsAllKeys() {
        SaxList<Integer> keys = testMap.getKeys();
        assertEquals(testMap.getSize(), keys.getSize());
        assertTrue(keys.contains(15));
        assertTrue(keys.contains(44));
    }

    @Test
    void GivenMapWithElements_whenIterate_thenReturnsAllValues() {
        int count = 0;
        for (String value : testMap) {
            assertNotNull(value);
            count++;
        }
        assertEquals(testMap.getSize(), count);
    }

    @Test
    void GivenNonEmptyMap_whenClear_thenSizeZeroAndNoKeys() {
        testMap.clear();
        assertEquals(0, testMap.getSize());
        SaxList<Integer> keys = testMap.getKeys();
        assertEquals(0, keys.getSize());
    }

    @Test
    void GivenEmptyMap_whenGet_thenThrows() {
        SaxHashMap<Integer, String> empty = new SaxHashMap<>(5);
        assertThrows(KeyNotFoundException.class, () -> empty.get(1));
    }

    @Test
    void GivenMap_whenPutDuplicateKey_thenThrows() {
        assertThrows(DuplicateKeyException.class, () -> testMap.put(44, "new"));
    }

    @Test
    void GivenMap_whenRemoveNonExistentKey_thenThrows() {
        assertThrows(KeyNotFoundException.class, () -> testMap.remove(999));
    }

    @Test
    void GivenMap_whenRemoveHeadAndMiddleOfChain_thenCorrect() {
        testMap.put(55, "fifty-five");
        assertEquals("forty-four", testMap.remove(44));
        assertEquals("fifty-five", testMap.get(55));
    }

    @Test
    void GivenMapWithChain_whenIterate_thenVisitsAll() {
        testMap.put(66, "sixty-six");
        int count = 0;
        for (String v : testMap) count++;
        assertEquals(testMap.getSize(), count);
    }

    @Test
    void GivenEmptyMap_whenIterate_thenNoElements() {
        SaxHashMap<Integer, String> map = new SaxHashMap<>(5);
        int count = 0;
        for (String s : map) count++;
        assertEquals(0, count);
    }

    @Test
    void GivenNegativeKey_whenPutAndGet_thenCorrectlyStored() throws DuplicateKeyException, KeyNotFoundException {
        SaxHashMap<Integer, String> map = new SaxHashMap<>(11);
        int key = -11;
        String value = "test";
        map.put(key, value);
        String retrieved = map.get(key);
        assertEquals(value, retrieved);
        assertTrue(map.getKeys().contains(key));
    }

    @Test
    void GivenRemoveHeadTailMiddle_whenCorrectChainHandling() {
        SaxHashMap<Integer, String> map = new SaxHashMap<>(2);
        map.put(2, "two");
        map.put(4, "four");
        map.put(6, "six");

        assertEquals("six", map.remove(6));
        assertEquals("two", map.remove(2));
        assertEquals("four", map.remove(4));
        assertEquals(0, map.getSize());
    }

    @Test
    void GivenEmptyMap_whenGetKeys_thenEmpty() {
        SaxHashMap<Integer, String> map = new SaxHashMap<>(5);
        assertEquals(0, map.getKeys().getSize());
    }

    @Test
    void GivenNewMap_whenPut_thenSizeIncreases() {
        SaxHashMap<Integer, String> map = new SaxHashMap<>(11);
        map.put(1, "one");
        assertEquals(1, map.getSize());
        map.put(12, "twelve");
        assertEquals(2, map.getSize());
    }

    @Test
    void visualizeMapWithGraphViz() throws DuplicateKeyException {
        String graph = testMap.graphViz("MyMap");
        System.out.println(graph);
    }






}