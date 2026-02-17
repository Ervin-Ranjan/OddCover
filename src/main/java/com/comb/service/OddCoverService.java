package com.comb.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.comb.data.AbstractBiclique;
import com.comb.data.AbstractBicliqueCollection;

@Service
public class OddCoverService {
    private Logger logger = Logger.getLogger(OddCoverService.class.getName());
    private static final int THRESHOLD = 25; // Adjust based on workload

    @Autowired
    private BicliqueCollectionManager collectionManager;

    public boolean isOddCover(AbstractBicliqueCollection bicliqueCollection) {
        Set<Integer> vertices = new HashSet<>();
        for (AbstractBiclique biclique : bicliqueCollection.getBicliqueCollection()) {
            biclique.getLeftPartition().forEach(v -> vertices.add(v));
            biclique.getRightPartition().forEach(v -> vertices.add(v));
        }
        Map<List<Integer>, Integer> edgeCount = getEdgeCount(bicliqueCollection);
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
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        logger.fine("Available processors: " + availableProcessors);
        ForkJoinPool forkJoinPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors());
        logger.fine("Starting to extend odd covers to depth " + depth + ", initial level size: "
                + bicliqueCollections.size());

        Set<AbstractBicliqueCollection> currentLevel = ConcurrentHashMap.newKeySet();
        currentLevel.addAll(bicliqueCollections);

        try {
            for (int i = 0; i < depth; i++) {
                logger.info(
                        "Extending odd covers at depth " + (i + 1) + ", current level size: " + currentLevel.size());
                logger.fine("Current level odd covers:");
                for (AbstractBicliqueCollection cover : currentLevel) {
                    logger.fine(cover.toString());
                }

                Set<AbstractBicliqueCollection> nextLevel = ConcurrentHashMap.newKeySet();
                List<AbstractBicliqueCollection> currentList = new ArrayList<>(currentLevel);

                // Use ForkJoinPool with RecursiveAction
                forkJoinPool.invoke(new ExtendOddCoverTask(currentList, 0, currentList.size(), nextLevel));

                currentLevel = nextLevel;
            }
        } finally {
            forkJoinPool.shutdown();
        }

        logger.info("Finished extending odd covers to depth " + depth + ", final level size: " + currentLevel.size());
        logger.info("Current level odd covers:");
        for (AbstractBicliqueCollection cover : currentLevel) {
            logger.info(cover.toString());
        }
        return currentLevel;
    }

    /**
     * Extend odd covers using the collection manager.
     * Results are automatically pushed to the manager.
     * 
     * @param depth number of extension iterations
     */
    public void extendAndStoreOddCovers(int depth) {
        List<AbstractBicliqueCollection> initial = new ArrayList<>(collectionManager.getAll());
        if (initial.isEmpty()) {
            logger.warning("No collections in manager to extend");
            return;
        }
        Set<AbstractBicliqueCollection> results = extendOddCoverWithDepth(initial, depth);
        collectionManager.pushAll(results);
        logger.info("Extended and stored " + results.size() + " odd covers");
    }

    /**
     * Push a collection to the manager only if it's a valid odd cover.
     * 
     * @param collection the collection to validate and push
     * @return true if the collection was a valid odd cover and was pushed
     */
    public boolean pushIfOddCover(AbstractBicliqueCollection collection) {
        return collectionManager.pushIf(collection, this::isOddCover);
    }

    /**
     * Get the collection manager for direct access.
     * 
     * @return the BicliqueCollectionManager instance
     */
    public BicliqueCollectionManager getCollectionManager() {
        return collectionManager;
    }

    // RecursiveAction for ForkJoinPool - splits work recursively
    private class ExtendOddCoverTask extends RecursiveAction {
        private final List<AbstractBicliqueCollection> collections;
        private final int start;
        private final int end;
        private final Set<AbstractBicliqueCollection> results;

        ExtendOddCoverTask(List<AbstractBicliqueCollection> collections, int start, int end,
                Set<AbstractBicliqueCollection> results) {
            this.collections = collections;
            this.start = start;
            this.end = end;
            this.results = results;
        }

        @Override
        protected void compute() {
            int size = end - start;

            // If small enough, process directly
            if (size <= THRESHOLD) {
                // First collect all extensions
                Set<AbstractBicliqueCollection> allExtensions = new HashSet<>();
                for (int i = start; i < end; i++) {
                    allExtensions.addAll(extendOddCover(collections.get(i)));
                }

                // Then filter and add valid ones
                for (AbstractBicliqueCollection ext : allExtensions) {
                    if (isOddCover(ext)) {
                        results.add(ext);
                    }
                }
            } else {
                // Split work in half and fork
                int mid = start + size / 2;
                ExtendOddCoverTask leftTask = new ExtendOddCoverTask(collections, start, mid, results);
                ExtendOddCoverTask rightTask = new ExtendOddCoverTask(collections, mid, end, results);

                // Fork both tasks - work-stealing happens here
                invokeAll(leftTask, rightTask);
            }
        }
    }

    private Map<List<Integer>, Integer> getEdgeCount(AbstractBicliqueCollection bicliqueCollection) {
        Map<List<Integer>, Integer> edgeCount = new HashMap<>();
        for (AbstractBiclique biclique : bicliqueCollection.getBicliqueCollection()) {
            for (Integer u : biclique.getLeftPartition()) {
                for (Integer v : biclique.getRightPartition()) {
                    List<Integer> edge = List.of(Math.min(u, v), Math.max(u, v));
                    edgeCount.put(edge, edgeCount.getOrDefault(edge, 0) + 1);
                }
            }
        }
        return edgeCount;
    }

    private boolean canAddVertexToBicliqueCollection(AbstractBicliqueCollection bicliqueCollection, int vertex,
            int index, boolean addToLeft) {
        Map<List<Integer>, Integer> edgeCount = getEdgeCount(bicliqueCollection);
        return canAddVertexToBicliqueCollectionHelper(bicliqueCollection, vertex, index, addToLeft, edgeCount);
    }

    private boolean canAddVertexToBicliqueCollectionHelper(AbstractBicliqueCollection bicliqueCollection, int vertex,
            int index, boolean addToLeft, Map<List<Integer>, Integer> edgeCount) {
        AbstractBiclique biclique = bicliqueCollection.getBicliqueCollection().get(index);

        // return false if vertex already in biclique
        if (!biclique.canAddVertex(vertex)) {
            return false;
        }

        Boolean twoEdgeCount = false;
        for (Integer v : biclique.getPartition(!addToLeft)) {
            List<Integer> edge = List.of(Math.min(vertex, v), Math.max(vertex, v));
            int count = edgeCount.getOrDefault(edge, 0);
            if (count == 3) {
                return false;
            }
            if (count == 1) {
                twoEdgeCount = true;
                break;
            }
        }

        for (Map.Entry<List<Integer>, Integer> entry : edgeCount.entrySet()) {
            List<Integer> edge = entry.getKey();
            int count = entry.getValue();
            if (count == 2) {
                twoEdgeCount = true;
                break;
            }
        }

        if (!twoEdgeCount) {
            return true;
        }

        biclique.addVertex(vertex, addToLeft);
        for (Integer v : biclique.getPartition(!addToLeft)) {
            List<Integer> edge = List.of(Math.min(vertex, v), Math.max(vertex, v));
            edgeCount.put(edge, edgeCount.getOrDefault(edge, 0) + 1);
        }

        boolean canAdd = false;
        for (int i = 0; i < bicliqueCollection.getBicliqueCollection().size(); i++) {
            if (i != index
                    && canAddVertexToBicliqueCollectionHelper(bicliqueCollection, vertex, i, addToLeft, edgeCount)) {
                canAdd = true;
                break;
            }
        }

        biclique.removeVertex(vertex, addToLeft);
        for (Integer v : biclique.getPartition(!addToLeft)) {
            List<Integer> edge = List.of(Math.min(vertex, v), Math.max(vertex, v));
            edgeCount.put(edge, edgeCount.getOrDefault(edge, 0) - 1);
        }

        return canAdd;
    }

    // backtracking helper function to extend the odd cover
    private void extendOddCoverHelper(AbstractBicliqueCollection bicliqueCollection, int nextVertex,
            Set<AbstractBicliqueCollection> results) {
        if (!isOddCover(bicliqueCollection)) {
            return;
        }
        results.add(bicliqueCollection.copy());
        for (int i = 0; i < bicliqueCollection.getBicliqueCollection().size(); i++) {
            List<Boolean> choices = List.of(true, false);
            for (Boolean addToLeft : choices) {
                if (canAddVertexToBicliqueCollection(bicliqueCollection, nextVertex, i, addToLeft)) {
                    bicliqueCollection.getBicliqueCollection().get(i).addVertex(nextVertex, addToLeft);
                    extendOddCoverHelper(bicliqueCollection, nextVertex, results);
                    bicliqueCollection.getBicliqueCollection().get(i).removeVertex(nextVertex, addToLeft);
                }
            }
        }
    }
}