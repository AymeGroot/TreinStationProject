package collection;

import nl.saxion.cds.collection.SaxALVTree;
import nl.saxion.cds.collection.exceptions.NullNotAllowedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestSaxALVTree {

    private SaxALVTree<Integer> tree;

    @BeforeEach
    void setup() {
        tree = new SaxALVTree<>(Integer::compareTo);
    }

    @Test
    public void GivenEmptyTree_WhenAddNull_ThenThrowsNullNotAllowedException() {
        assertThrows(NullNotAllowedException.class, () -> tree.add(null));
    }

    @Test
    public void GivenAscendingSequence_WhenInserted_ThenTreeRemainsBalanced() {
        tree.add(1);
        tree.add(2);
        tree.add(3); // RR-case

        assertTrue(tree.isBalanced());
        assertEquals(1, tree.getHeight());
        assertEquals("[1, 2, 3]", tree.toString());
    }

    @Test
    public void GivenDescendingSequence_WhenInserted_ThenTreeRemainsBalanced() {
        tree.add(3);
        tree.add(2);
        tree.add(1); // LL-case

        assertTrue(tree.isBalanced());
        assertEquals(1, tree.getHeight());
        assertEquals("[1, 2, 3]", tree.toString());
    }

    @Test
    public void GivenZigZagSequence_WhenInserted_ThenTreeRemainsBalanced() {
        tree.add(3);
        tree.add(1);
        tree.add(2); // LR-case

        assertTrue(tree.isBalanced());
        assertEquals(1, tree.getHeight());
        assertEquals("[1, 2, 3]", tree.toString());
    }

    @Test
    public void GivenZagZigSequence_WhenInserted_ThenTreeRemainsBalanced() {
        tree.add(1);
        tree.add(3);
        tree.add(2);

        assertTrue(tree.isBalanced());
        assertEquals(1, tree.getHeight());
        assertEquals("[1, 2, 3]", tree.toString());
    }

    @Test
    public void GivenExtendedZigZagSequence_WhenInserted_ThenTriggersLRCaseBranch() {
        SaxALVTree<Integer> tree = new SaxALVTree<>(Integer::compareTo);
        tree.add(30);
        tree.add(10);
        tree.add(20);
        tree.add(25);

        assertTrue(tree.isBalanced());
        assertEquals("[10, 20, 25, 30]", tree.toString());
    }

    @Test
    public void GivenExtendedZagZigSequence_WhenInserted_ThenTriggersRLCaseBranch() {
        SaxALVTree<Integer> tree = new SaxALVTree<>(Integer::compareTo);
        tree.add(10);
        tree.add(40);
        tree.add(30);
        tree.add(20);

        assertTrue(tree.isBalanced());
        assertEquals("[10, 20, 30, 40]", tree.toString());
    }

    @Test
    public void GivenMoreElements_WhenInserted_ThenTreeRemainsBalanced() {
        for (int i = 1; i <= 15; i++) {
            tree.add(i);
            assertTrue(tree.isBalanced(), "Tree became unbalanced after inserting " + i);
        }
        assertTrue(tree.getHeight() < 15);
    }

    @Test
    public void GivenEmptyTree_WhenBalanceCalled_ThenNoError() {
        SaxALVTree<Integer> tree = new SaxALVTree<>(Integer::compareTo);
        assertTrue(tree.isBalanced());
    }

    @Test
    public void GivenEmptyTree_WhenGetBalanceCalled_ThenReturnsZero() {
        SaxALVTree<Integer> empty = new SaxALVTree<>(Integer::compareTo);
        assertEquals(0, empty.getBalance(null)); // node == null tak
    }
    @Test
    public void GivenEmptyNode_WhenHeightCalled_ThenReturnsZero() {
        SaxALVTree<Integer> tree = new SaxALVTree<>(Integer::compareTo);
        assertEquals(0, tree.height(null));
    }

}
