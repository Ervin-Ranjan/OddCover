package com.comb.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.comb.data.AbstractBiclique;
import com.comb.data.AbstractBicliqueCollection;

@Service
public class OddCoverService {
    private Logger logger = Logger.getLogger(OddCoverService.class.getName());

    public boolean isOddCover(AbstractBicliqueCollection bicliqueCollection) {
        Set<Integer> vertices = new HashSet<>();
        for (AbstractBiclique biclique : bicliqueCollection.getBicliqueCollection()) {
            biclique.getLeftPartition().forEach(v -> vertices.add(v));
            biclique.getRightPartition().forEach(v -> vertices.add(v));
        }
        Map<List<Integer>, Integer> edgeCount = new HashMap<>();
        for (AbstractBiclique biclique : bicliqueCollection.getBicliqueCollection()) {
            for (Integer u : biclique.getLeftPartition()) {
                for (Integer v : biclique.getRightPartition()) {
                    List<Integer> edge = List.of(Math.min(u, v), Math.max(u, v));
                    edgeCount.put(edge, edgeCount.getOrDefault(edge, 0) + 1);
                }
            }
        }
        for (Integer u : vertices) {
            for (Integer v : vertices) {
                if (u != v) {
                    int a = Math.min(u, v);
                    int b = Math.max(u, v);
                    int count = edgeCount.getOrDefault(List.of(a, b), 0);
                    if (count != 1 && count != 3) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private int getNextVertex(AbstractBicliqueCollection bicliqueCollection) {
        int nextVertex = 0;
        for (AbstractBiclique biclique : bicliqueCollection.getBicliqueCollection()) {
            nextVertex = Math.max(nextVertex, biclique.getLeftPartition().stream().max(Integer::compare).orElse(0) + 1);
            nextVertex = Math.max(nextVertex,
                    biclique.getRightPartition().stream().max(Integer::compare).orElse(0) + 1);
        }
        return nextVertex;
    }

    private Set<AbstractBicliqueCollection> extendOddCover(AbstractBicliqueCollection bicliqueCollection) {
        int nextVertex = getNextVertex(bicliqueCollection);
        Set<AbstractBicliqueCollection> results = new HashSet<>();
        extendOddCoverHelper(bicliqueCollection, nextVertex, results);
        results.remove(bicliqueCollection);
        return results;
    }

    public Set<AbstractBicliqueCollection> extendOddCoverWithDepth(List<AbstractBicliqueCollection> bicliqueCollections,
            int depth) {
        Set<AbstractBicliqueCollection> currentLevel = new HashSet<>(bicliqueCollections);
        for (int i = 0; i < depth; i++) {
            logger.info("Extending odd covers at depth " + (i + 1) + ", current level size: " + currentLevel.size());
            logger.info("Current level odd covers:");
            for (AbstractBicliqueCollection cover : currentLevel) {
                logger.info(cover.toString());
            }
            Set<AbstractBicliqueCollection> nextLevel = new HashSet<>();
            for (AbstractBicliqueCollection bicliqueCollection : currentLevel) {
                nextLevel.addAll(extendOddCover(bicliqueCollection));
            }
            nextLevel = nextLevel.stream().filter(this::isOddCover).collect(Collectors.toSet());
            currentLevel = nextLevel;
        }
        logger.info("Finished extending odd covers to depth " + depth + ", final level size: " + currentLevel.size());
        logger.info("Current level odd covers:");
        for (AbstractBicliqueCollection cover : currentLevel) {
            logger.info(cover.toString());
        }
        return currentLevel;
    }

    // backtracking helper function to extend the odd cover
    private void extendOddCoverHelper(AbstractBicliqueCollection bicliqueCollection, int nextVertex,
            Set<AbstractBicliqueCollection> results) {
        results.add(bicliqueCollection.copy());
        for (AbstractBiclique biclique : bicliqueCollection.getBicliqueCollection()) {
            if (biclique.canAddVertex(nextVertex)) {
                biclique.addVertexLeft(nextVertex);
                extendOddCoverHelper(bicliqueCollection, nextVertex, results);
                biclique.removeVertexLeft(nextVertex);
            }
            if (biclique.canAddVertex(nextVertex)) {
                biclique.addVertexRight(nextVertex);
                extendOddCoverHelper(bicliqueCollection, nextVertex, results);
                biclique.removeVertexRight(nextVertex);
            }
        }
    }
}