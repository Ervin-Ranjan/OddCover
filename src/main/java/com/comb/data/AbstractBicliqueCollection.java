package com.comb.data;

import java.util.List;

public abstract class AbstractBicliqueCollection {
    private List<AbstractBiclique> bicliqueCollection;

    public List<AbstractBiclique> getBicliqueCollection() {
        return bicliqueCollection;
    }

    public void setBicliqueCollection(List<AbstractBiclique> bicliqueCollection) {
        this.bicliqueCollection = bicliqueCollection;
    }

    public void addBiclique(AbstractBiclique biclique) {
        this.bicliqueCollection.add(biclique);
    }

    public abstract AbstractBicliqueCollection copy();

    public abstract AbstractBicliqueCollection getOrderedBicliqueCollection();

    @Override
    public int hashCode() {
        return getOrderedBicliqueCollection().getBicliqueCollection().stream()
                .mapToInt(AbstractBiclique::hashCode)
                .hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        AbstractBicliqueCollection curr = this.getOrderedBicliqueCollection();
        AbstractBicliqueCollection other = ((AbstractBicliqueCollection) obj).getOrderedBicliqueCollection();
        return curr.getBicliqueCollection().equals(other.getBicliqueCollection());
    }

    @Override
    public String toString() {
        return "BicliqueCollection: " + getBicliqueCollection();
    }
}
