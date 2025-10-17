package collection;

import nl.saxion.cds.collection.SaxBinarySearchTree;
import nl.saxion.cds.collection.SaxBinarySearchTree.*;
import nl.saxion.cds.collection.exceptions.ElementNotFoundException;
import nl.saxion.cds.collection.exceptions.NullNotAllowedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxTree {
    private SaxBinarySearchTree<Character> testTree;

    @BeforeEach
    void createSampleTree() {
        // Create sheet 17 example 1
        testTree = new SaxBinarySearchTree<>(Character::compareTo);
        testTree.add('D');
        testTree.add('B');
        testTree.add('F');
        testTree.add('A');
        testTree.add('C');
        testTree.add('E');
        testTree.add('G');
    }

    @Test
    public void GivenSampleTree_ConfirmCorrectInOrderSequence() {
        assertEquals("[A, B, C, D, E, F, G]", testTree.toString());
    }

    @Test
    public void visualizeListWithGraphViz() {
        String graph = testTree.graphViz("ListGraph");
        System.out.println(graph);
    }

    @Test
    public void GivenTreeWith7Elements_WhenGetSize_ThenReturn7() {
        assertEquals(7, testTree.getSize());
    }

    @Test
    public void GivenTreeWithElements_whenContainsCalled_ThenFindsExistingAndNotNonExisting() {
        assertTrue(testTree.contains('A'));
        assertTrue(testTree.contains('D'));
        assertTrue(testTree.contains('G'));
        assertFalse(testTree.contains('Z'));
    }

    @Test
    public void GivenTreeWithElements_whenRemoveALead_ThenLeafIsRemovesAndSizeIsMin() {
        testTree.remove('A');
        assertFalse(testTree.contains('A'));
        assertEquals(6, testTree.getSize());
    }

    @Test
    public void GivenThreeWithNodeHavingOneChild_WhenRemoveNode_ThenChildRemains() {
        testTree.add('H'); //Maak van G -> H
        testTree.remove('G');
        assertFalse(testTree.contains('G'));
        assertTrue(testTree.contains('H'));
    }

    @Test
    public void GivenTreeWithNodeHavingTwoChildren_WhenRemoveNode_ThenItWillReplaced() {
        testTree.remove('F'); // F heeft kinderen E en G
        assertFalse(testTree.contains('F'));
        assertTrue(testTree.contains('E'));
        assertTrue(testTree.contains('G'));
    }

    @Test
    public void GivenTree_whenRemoveNonExistingElement_ThenThrowsElementNotFoundException() {
        assertThrows(ElementNotFoundException.class, () -> testTree.remove('Z'));
    }

    @Test
    public void GivenTree_whenAddNull_ThenThrowsNullNotAllowedException() {
        assertThrows(NullNotAllowedException.class, () -> testTree.add(null));
    }
    @Test
    public void GivenTree_whenRemoveNull_ThenThrowsNullNotAllowedException() {
        assertThrows(NullNotAllowedException.class, () -> testTree.remove(null));
    }

    @Test
    public void GivenTree_whenCleared_ThenSizeIsZeroAndContainsReturnsFalse() {
        testTree.clear();
        assertEquals(0, testTree.getSize());
        assertFalse(testTree.contains('A'));
    }

    @Test
    public void GivenPerfectlyBalancedTree_WhenGetHeight_ThenReturns2() {
        assertEquals(2, testTree.getHeight());
    }

    @Test
    public void GivenPerfectlyBalancedTree_WhenCheckIsBalanced_ThenReturnsTrue() {
        assertTrue(testTree.isBalanced());
    }

    @Test
    public void GivenUnbalancedTree_WhenCheckIsBalanced_ThenReturnsFalse() throws NullNotAllowedException {
        SaxBinarySearchTree<Integer> unbalanced = new SaxBinarySearchTree<>(Integer::compareTo);
        unbalanced.add(1);
        unbalanced.add(2);
        unbalanced.add(3); // rechte ketting
        assertFalse(unbalanced.isBalanced());
    }

    @Test
    public void GivenTreeWithElements_WhenIteratedInOrder_ThenReturnsSortedValues() {
        Iterator<Character> it = testTree.iterator();
        StringBuilder sb = new StringBuilder();
        while (it.hasNext()) {
            sb.append(it.next());
        }
        assertEquals("ABCDEFG", sb.toString());
    }

    @Test
    public void GivenTreeWithUnbalancedLeftSubtree_WhenCheckIsBalanced_ThenReturnsFalse() throws NullNotAllowedException {
        SaxBinarySearchTree<Integer> tree = new SaxBinarySearchTree<>(Integer::compareTo);
        tree.add(10);
        tree.add(5);
        tree.add(2);
        tree.add(1);
        assertFalse(tree.isBalanced());
    }

    @Test
    public void GivenTreeWithUnbalancedRightSubtree_WhenCheckIsBalanced_ThenReturnsFalse() throws NullNotAllowedException {
        SaxBinarySearchTree<Integer> tree = new SaxBinarySearchTree<>(Integer::compareTo);
        tree.add(10);
        tree.add(20);
        tree.add(30);
        tree.add(40);
        assertFalse(tree.isBalanced());
    }

    @Test
    public void GivenEmptyTree_WhenGetHeight_ThenReturnsMinusOne() {
        SaxBinarySearchTree<Integer> empty = new SaxBinarySearchTree<>(Integer::compareTo);
        assertEquals(-1, empty.getHeight());
    }

    @Test
    public void GivenEmptyTree_WhenCheckIsBalanced_ThenReturnsTrue() {
        SaxBinarySearchTree<Integer> empty = new SaxBinarySearchTree<>(Integer::compareTo);
        assertTrue(empty.isBalanced());
    }

    @Test
    public void GivenNodeWithOnlyLeftChild_WhenRemoveNode_ThenLeftChildReplaces() {
        SaxBinarySearchTree<Integer> tree = new SaxBinarySearchTree<>(Integer::compareTo);
        tree.add(5);
        tree.add(3); // alleen linker kind
        tree.remove(5);
        assertTrue(tree.contains(3));
        assertFalse(tree.contains(5));
    }

    @Test
    public void GivenRightSubtreeWithDeeperLeftBranch_WhenRemoveRoot_ThenFindMinTraversesMultipleSteps() {
        SaxBinarySearchTree<Integer> tree = new SaxBinarySearchTree<>(Integer::compareTo);
        tree.add(10);
        tree.add(20);
        tree.add(15);
        tree.add(12);

        tree.remove(10);

        assertFalse(tree.contains(10));
        assertTrue(tree.contains(12));
    }

}
