package com.comb.data;

import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

public abstract class AbstractBiclique implements Comparable<AbstractBiclique> {
    public abstract boolean canAddVertex(int v);

    public abstract void addVertexLeft(int v);

    public abstract void addVertexRight(int v);

    public abstract void removeVertexLeft(int v);

    public abstract void removeVertexRight(int v);

    public abstract TreeSet<Integer> getLeftPartition();

    public abstract TreeSet<Integer> getRightPartition();

    public abstract TreeSet<Integer> getPartition(boolean left);

    public abstract void addVertex(int v, boolean addToLeft);

    public abstract void removeVertex(int v, boolean removeFromLeft);

    public abstract AbstractBiclique getOrderedBiclique();

    public abstract AbstractBiclique copy();

    @Override
    public int hashCode() {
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
        left.add(0, left.size());
        right.add(0, right.size());
        left.addAll(right);
        return left.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        AbstractBiclique curr = this.getOrderedBiclique();
        AbstractBiclique other = ((AbstractBiclique) obj).getOrderedBiclique();
        return curr.getLeftPartition().equals(other.getLeftPartition())
                && curr.getRightPartition().equals(other.getRightPartition());
    }

    public int compareTo(AbstractBiclique other) {
        AbstractBiclique currOrdered = this.getOrderedBiclique();
        AbstractBiclique otherOrdered = other.getOrderedBiclique();
        List<Integer> currLeftList = currOrdered.getLeftPartition().stream().collect(Collectors.toList());
        List<Integer> otherLeftList = otherOrdered.getLeftPartition().stream().collect(Collectors.toList());
        for (int i = 0; i < Math.min(currLeftList.size(), otherLeftList.size()); i++) {
            int compare = Integer.compare(currLeftList.get(i), otherLeftList.get(i));
            if (compare != 0) {
                return compare;
            }
        }
        if (currLeftList.size() != otherLeftList.size()) {
            return Integer.compare(currLeftList.size(), otherLeftList.size());
        }
        List<Integer> currRightList = currOrdered.getRightPartition().stream().collect(Collectors.toList());
        List<Integer> otherRightList = otherOrdered.getRightPartition().stream().collect(Collectors.toList());
        for (int i = 0; i < Math.min(currRightList.size(), otherRightList.size()); i++) {
            int compare = Integer.compare(currRightList.get(i), otherRightList.get(i));
            if (compare != 0) {
                return compare;
            }
        }
        if (currRightList.size() != otherRightList.size()) {
            return Integer.compare(currRightList.size(), otherRightList.size());
        }
        return 0;
    }

    @Override
    public String toString() {
        AbstractBiclique ordered = getOrderedBiclique();
        return "Left: " + ordered.getLeftPartition() + ", Right: " + ordered.getRightPartition();
    }
}
