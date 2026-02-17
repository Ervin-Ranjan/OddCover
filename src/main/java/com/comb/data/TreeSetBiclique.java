package com.comb.data;

import java.util.Collections;
import java.util.TreeSet;
import java.util.List;
import java.util.stream.Collectors;

public class TreeSetBiclique extends AbstractBiclique {
    public TreeSetBiclique() {
        this.setLeft(new TreeSet<>());
        this.setRight(new TreeSet<>());
    }

    private TreeSet<Integer> left;
    private TreeSet<Integer> right;

    public void addVertexLeft(int v) {
        if (!canAddVertex(v))
            throw new IllegalArgumentException("Vertex " + v + " cannot be added to the left partition.");
        left.add(v);
    }

    public void addVertexRight(int v) {
        if (!canAddVertex(v))
            throw new IllegalArgumentException("Vertex " + v + " cannot be added to the right partition.");
        right.add(v);
    }

    public void removeVertexLeft(int v) {
        left.remove(v);
    }

    public void removeVertexRight(int v) {
        right.remove(v);
    }

    public boolean canAddVertex(int v) {
        return !left.contains(v) && !right.contains(v);
    }

    public TreeSet<Integer> getLeftPartition() {
        return left.stream().collect(Collectors.toCollection(TreeSet::new));
    }

    public TreeSet<Integer> getRightPartition() {
        return right.stream().collect(Collectors.toCollection(TreeSet::new));
    }

    public void setLeft(TreeSet<Integer> left) {
        this.left = left;
    }

    public void setRight(TreeSet<Integer> right) {
        this.right = right;
    }

    public AbstractBiclique copy() {
        AbstractBiclique biclique = new TreeSetBiclique();
        for (Integer v : getLeftPartition()) {
            biclique.addVertexLeft(v);
        }
        for (Integer v : getRightPartition()) {
            biclique.addVertexRight(v);
        }
        return biclique;
    }

    public AbstractBiclique getOrderedBiclique() {
        List<Integer> left = getLeftPartition().stream().collect(Collectors.toList());
        List<Integer> right = getRightPartition().stream().collect(Collectors.toList());
        Collections.sort(left);
        Collections.sort(right);
        boolean shouldSwap = left.size() > right.size()
                || (left.size() == right.size() && !left.isEmpty() && !right.isEmpty()
                        && left.get(0) > right.get(0));
        if (shouldSwap) {
            List<Integer> temp = left;
            left = right;
            right = temp;
        }
        TreeSetBiclique orderedBiclique = new TreeSetBiclique();
        orderedBiclique.setLeft(left.stream().collect(Collectors.toCollection(TreeSet::new)));
        orderedBiclique.setRight(right.stream().collect(Collectors.toCollection(TreeSet::new)));
        return orderedBiclique;
    }

    public TreeSet<Integer> getPartition(boolean left) {
        return left ? getLeftPartition() : getRightPartition();
    }

    public void addVertex(int v, boolean addToLeft) {
        if (addToLeft) {
            addVertexLeft(v);
        } else {
            addVertexRight(v);
        }
    }

    public void removeVertex(int v, boolean removeFromLeft) {
        if (removeFromLeft) {
            removeVertexLeft(v);
        } else {
            removeVertexRight(v);
        }
    }
}
