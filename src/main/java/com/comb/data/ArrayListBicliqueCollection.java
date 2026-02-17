package com.comb.data;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ArrayListBicliqueCollection extends AbstractBicliqueCollection {
    public ArrayListBicliqueCollection() {
        setBicliqueCollection(new ArrayList<>());
    }

    public AbstractBicliqueCollection copy() {
        List<AbstractBiclique> aBicliqueList = this.getBicliqueCollection().stream()
                .map(AbstractBiclique::copy)
                .collect(Collectors.toList());
        ArrayListBicliqueCollection cpy = new ArrayListBicliqueCollection();
        aBicliqueList.forEach(cpy::addBiclique);
        return cpy;
    }

    public ArrayListBicliqueCollection getOrderedBicliqueCollection() {
        ArrayListBicliqueCollection orderedCollection = new ArrayListBicliqueCollection();
        for (AbstractBiclique biclique : getBicliqueCollection()) {
            orderedCollection.addBiclique(((TreeSetBiclique) biclique).getOrderedBiclique());
        }
        orderedCollection.getBicliqueCollection().sort((b1, b2) -> b1.compareTo(b2));
        return orderedCollection;
    }
}
