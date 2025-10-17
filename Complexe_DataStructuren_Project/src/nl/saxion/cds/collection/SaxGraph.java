package nl.saxion.cds.collection;

import nl.saxion.cds.collection.exceptions.*;

import java.util.Iterator;

/**
 * A directed, weighted graph data structure with nodes and edges. The graph CAN be disconnected.
 *
 * @param <V> type of the nodes in the graph
 */
public class SaxGraph<V> implements SaxCollection<V> {
    // Ik gebruik een hashmap omdat ik in een hashmap een node kan opslaan en in een
    // Arraylist kan je alleen een index opslaan. Dus dan is hashmap 0^1 en Arraylist Olog(n)
    private final SaxHashMap<V, SaxList<DirectedEdge>> adjacencyList = new SaxHashMap<>();

    @Override
    public String toString() {
        return defaultToString(); // Of wil je meer info, zoals verbonden vertices en gewichten?
    }

    /**
     * Determines the number of nodes
     *
     * @return number of nodes
     */
    @Override
    public int getSize() {
        return adjacencyList.getKeys().getSize();
    }

    @Override
    public void clear() {
        adjacencyList.clear();
    }

    @IgnoreCoverage
    @Override
    public String graphViz(String name) {
        StringBuilder sb = new StringBuilder();
        sb.append(name);
        sb.append("{\n");
        for (V node : this) {
            sb.append(String.format("%d [label=\"%s\"];\n", node.hashCode(), node));
            for (var edge : getEdges(node)) {
                sb.append(String.format("%d -> %d [label=\"%.1f\"];\n", node.hashCode(), edge.to.hashCode(), edge.weight()));
            }
        }
        sb.append("}\n");
        return sb.toString();
    }

    /**
     * Gets a list of edges from the given node.
     *
     * @param element the element of the node the edges originate from
     * @return a list of edges which originate from the node with the given element
     */
    public SaxList<DirectedEdge> getEdges(V element) {
        if (element == null) throw new NullNotAllowedException();
        if (!adjacencyList.containsKey(element)) return new SaxList<>();
        return adjacencyList.get(element);
    }

    @Override
    public Iterator<V> iterator() {
        return adjacencyList.getKeys().iterator();
    }

    /**
     * Add two edges (see addEdge()), effectively connecting from and to in both directions.
     *
     * @param fromValue originating node element
     * @param toValue   connected node element
     * @param weight    weight of the edge
     * @throws IllegalArgumentException if fromValue or toValue is null
     */
    public void addEdgeBidirectional(V fromValue, V toValue, double weight) throws IllegalArgumentException {
        addEdge(fromValue, toValue, weight);
        addEdge(toValue, fromValue, weight);
    }

    /**
     * Add an edge between two nodes (with given elements) with the given weight.
     * If a node based on fromValue or toValue does not exist, it is automatically added to the graph.
     * <br/><i>Edges are always directed (and always have a weight) i.e. are NOT bidirectional</i>,
     * so adding an edge means that there will only be an edge between from to node, NOT vice versa.
     *
     * @param fromValue originating node element
     * @param toValue   connected node element
     * @param weight    weight of the edge
     * @throws IllegalArgumentException if fromValue or toValue is null
     */
    public void addEdge(V fromValue, V toValue, double weight) throws IllegalArgumentException {
        if (fromValue == null || toValue == null)
            throw new IllegalArgumentException("fromValue and toValue cannot be null");

        ensureNodeExists(fromValue);
        ensureNodeExists(toValue);
        adjacencyList.get(fromValue).addElement(new DirectedEdge(fromValue, toValue, weight));
    }

    // Hulpmethode voegt node toe als hij nog niet bestaat
    private void ensureNodeExists(V node) {
        if (!adjacencyList.containsKey(node)) {
            try {
                adjacencyList.put(node, new SaxList<>());
            } catch (DuplicateKeyException ignored) {
                System.out.println("Ik kan geen dubbele nodes toevoegen");
            }
        }
    }

    /**
     * @return the total weight of (ALL) edges of the graph
     */
    public double getTotalWeight() {
        double sum = 0.0;
        SaxList<V> keys = adjacencyList.getKeys();
        for (int i = 0; i < keys.getSize(); i++) {
            SaxList<DirectedEdge> edges = adjacencyList.get(keys.getElementAt(i));
            for (int j = 0; j < edges.getSize(); j++)
                sum += edges.getElementAt(j).weight();
        }
        return sum;
    }

    /**
     * Execute the Dijkstra algorithm; determine the shortest paths from the start node to all other nodes.
     * Results in a graph where all paths from every node lead to the start node.
     * Edges are NOT bidirectional.
     *
     * @param startNode the node to start searching from
     * @return a new graph which only contains the edges which comprise all shortest paths to the start node
     * @throws IllegalArgumentException if startNode is null or not part of the graph
     */
    public SaxGraph<V> shortestPathsDijkstra(V startNode) throws IllegalArgumentException {
        if (startNode == null) throw new NullNotAllowedException();
        if (!adjacencyList.containsKey(startNode))
            throw new ElementNotFoundException("Start node is not part of the graph");

        SaxGraph<V> resultGraph = new SaxGraph<>();

        SaxHashMap<V, Double> costScore = new SaxHashMap<>();
        SaxHashMap<V, DirectedEdge> whereFrom = new SaxHashMap<>();
        SaxHashMap<V, Object> visited = new SaxHashMap<>();

        // Priority queue die nodes sorteert op basis van hun cost in costScore
        SaxHeap<V> priorityQueue = new SaxHeap<>((n1, n2) -> {
            double cost1 = costScore.get(n1);
            double cost2 = costScore.get(n2);
            return Double.compare(cost1, cost2);
        });

        costScore.put(startNode, 0.0);
        priorityQueue.push(startNode);

        ensureNodeInGraph(resultGraph, startNode);

        while (priorityQueue.getSize() > 0) {
            V current;
            try {
                current = priorityQueue.pop();
            } catch (EmptyCollectionException e) {
                break;
            }

            // Skip als deze node al verwerkt is
            if (visited.containsKey(current)) {
                continue;
            }
            visited.put(current, null);

            // Alle edges/neighbors van current aflopen
            SaxList<DirectedEdge> neighbors = adjacencyList.get(current);
            for (int i = 0; i < neighbors.getSize(); i++) {
                DirectedEdge edge = neighbors.getElementAt(i);
                V neighbor = edge.to();

                // Skip als neighbor al verwerkt is
                if (visited.containsKey(neighbor)) {
                    continue;
                }

                double tentativeCost = costScore.get(current) + edge.weight();

                if (!costScore.containsKey(neighbor) || tentativeCost < costScore.get(neighbor)) {
                    whereFrom.put(neighbor, edge);
                    costScore.put(neighbor, tentativeCost);

                    ensureNodeInGraph(resultGraph, neighbor);
                    ensureNodeInGraph(resultGraph, current);
                    resultGraph.addEdge(neighbor, current, edge.weight());

                    // Voeg neighbor toe aan priority queue
                    priorityQueue.push(neighbor);
                }
            }
        }
        return resultGraph;
    }

    // Hulpmethode om node toe te voegen aan een graph
    private void ensureNodeInGraph(SaxGraph<V> graph, V node) {
        graph.ensureNodeExists(node);
    }

    /**
     * Do a depth first traversal though the graph.
     * dw
     *
     * @param startNode node to start searching
     * @return the list of edges
     * @throws IllegalArgumentException if startNode is null
     */
    public SaxList<DirectedEdge> depthFirstTraversal(V startNode) throws IllegalArgumentException {
        if (startNode == null)
            throw new IllegalArgumentException("Start node cannot be null");
        if (!adjacencyList.containsKey(startNode))
            throw new IllegalArgumentException("Start node is not part of the graph");

        SaxList<DirectedEdge> result = new SaxList<>();
        SaxStack<DirectedEdge> stack = new SaxStack<>();
        SaxHashMap<V, Object> visited = new SaxHashMap<>();

        // Voeg alle edges van startNode toe aan de stack
        SaxList<DirectedEdge> startEdges = adjacencyList.get(startNode);
        for (int i = 0; i < startEdges.getSize(); i++) {
            stack.push(startEdges.getElementAt(i));
        }
        visited.put(startNode, null); //Start node is bezocht

        while (stack.getSize() > 0) {
            DirectedEdge edge;
            try {
                edge = stack.pop();
            } catch (EmptyCollectionException e) {
                break;
            }

            V neighbor = edge.to();
            // Als neighbor nog niet bezocht is
            // Voeg je de neighbor toe aan vissited en voeg je de edge toe aan result
            if (!visited.containsKey(neighbor)) {
                visited.put(neighbor, null);
                result.addElement(edge);

                // voeg alle uitgaande edges van neighbor toe aan stack
                SaxList<DirectedEdge> neighborEdges = adjacencyList.get(neighbor);
                for (int i = 0; i < neighborEdges.getSize(); i++) {
                    DirectedEdge e = neighborEdges.getElementAt(i);
                    if (!visited.containsKey(e.to())) {
                        stack.push(e);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Do a depth first search though the graph.
     *
     * @param startNode node to start searching
     * @param endNode   node to stop searching or null if all nodes must be returned
     * @return the list of edges
     * @throws IllegalArgumentException if startNode is null or startNode or endNode are not part of this graph
     */
    public SaxList<DirectedEdge> depthFirstSearch(V startNode, V endNode) throws IllegalArgumentException {
        if (startNode == null)
            throw new IllegalArgumentException("Start node cannot be null");
        if (!adjacencyList.containsKey(startNode))
            throw new IllegalArgumentException("Start node is not part of the graph");
        if (endNode == null)
            return depthFirstTraversal(startNode);
        if (!adjacencyList.containsKey(endNode))
            throw new IllegalArgumentException("End node is not part of the graph");

        SaxStack<DirectedEdge> stack = new SaxStack<>();
        SaxHashMap<V, Object> visited = new SaxHashMap<>();
        SaxList<DirectedEdge> result = new SaxList<>();

        // Voeg alle edges van startNode toe aan de stack
        SaxList<DirectedEdge> startEdges = adjacencyList.get(startNode);
        for (int i = 0; i < startEdges.getSize(); i++) {
            stack.push(startEdges.getElementAt(i));
        }
        visited.put(startNode, null); //Start node is bezocht

        while (stack.getSize() > 0) {
            DirectedEdge edge;
            try {
                edge = stack.pop();
            } catch (EmptyCollectionException e) {
                break;
            }

            V neighbor = edge.to();

            if (!visited.containsKey(neighbor)) {
                visited.put(neighbor, null);
                result.addElement(edge);

                if (neighbor.equals(endNode)) {
                    return result;
                }

                SaxList<DirectedEdge> neighborEdges = adjacencyList.get(neighbor);
                for (int i = 0; i < neighborEdges.getSize(); i++) {
                    DirectedEdge e = neighborEdges.getElementAt(i);
                    if (!visited.containsKey(e.to())) {
                        stack.push(e);
                    }
                }
            }
        }
        return result;
    }


    /**
     * Return a list of all edges.
     *
     * @return all edges in this graph
     */
    public SaxList<DirectedEdge> getEdges() {
        SaxList<DirectedEdge> edges = new SaxList<>();
        SaxList<V> keys = adjacencyList.getKeys();
        for (int i = 0; i < keys.getSize(); i++) {
            SaxList<DirectedEdge> outs = adjacencyList.get(keys.getElementAt(i));
            for (int j = 0; j < outs.getSize(); j++) {
                edges.addElement(outs.getElementAt(j));
            }
        }
        return edges;
    }

    /**
     * Determine the minimal cost (total weight) of edges which are necessary to connect all nodes.
     * het hoeft maar bij 1 node te beginnen. en maar 1 graph te maken niet rekening te maken met
     * sybgraphh, visited met een hasmap bijhouden
     * queue voor de edges die je gaat bezoeken
     * priority queue voor de edges die je gaat bezoeken, moet met een heap, als die alle node heeft gehad
     * hoeft die niet meer verder te zoeken, en kan die alles uit de priority queue verwijderen.
     * @return the MCST graph (a copy)
     */
    public SaxGraph<V> minimumCostSpanningTree() {
        if (getSize() == 0) {
            return new SaxGraph<>();
        }
        SaxGraph<V> minimumCostSpanningTree = new SaxGraph<>();
        SaxHashMap<V, Object> visited = new SaxHashMap<>();

        // sorteren hier want hoef je niet zelf meer te doen
        SaxHeap<DirectedEdge> priorityQueue = new SaxHeap<>((e1, e2) -> e1.compare(e2));

        V startNode = adjacencyList.getKeys().getElementAt(0);
        visited.put(startNode, null);
        minimumCostSpanningTree.ensureNodeExists(startNode);

        SaxList<DirectedEdge> startEdges = adjacencyList.get(startNode);
        for (int i = 0; i < startEdges.getSize(); i++) {
            priorityQueue.push(startEdges.getElementAt(i));
        }

        while (visited.getSize() < getSize() && priorityQueue.getSize() > 0) {
            DirectedEdge edge;
            try {
                edge = priorityQueue.pop();
            } catch (EmptyCollectionException e) {
                break;
            }
            V toNode = edge.to();
            if (visited.containsKey(toNode)) {
                continue;
            }
            visited.put(toNode, null);
            minimumCostSpanningTree.ensureNodeExists(edge.from());
            minimumCostSpanningTree.ensureNodeExists(toNode);
            // Gebruik addEdge in plaats van addEdgeBidirectional om dubbel tellen te voorkomen
            minimumCostSpanningTree.addEdge(edge.from(), toNode, edge.weight());

            // Als we alle nodes hebben bezocht, hoeven we niet verder te zoeken
            if (visited.getSize() == getSize()) {
                break;
            }

            SaxList<DirectedEdge> toNodeEdges = adjacencyList.get(toNode);
            for (int i = 0; i < toNodeEdges.getSize(); i++) {
                DirectedEdge nodeEdge = toNodeEdges.getElementAt(i);
                if (!visited.containsKey(nodeEdge.to())) {
                    priorityQueue.push(nodeEdge);
                }
            }
        }
        return minimumCostSpanningTree;
    }

    /**
     * Determine the minimal trip length of a tour of all nodes.
     *
     * @param nodes nodes to visit
     * @return a list of routes (a list of all edges which comprise a single route) which form the whole trip
     */
    public SaxQueue<SaxList<DirectedEdge>> roundTrip(SaxList<V> nodes) {
        if (nodes == null || nodes.getSize() == 0) {
            throw new NullNotAllowedException();
        }

        SaxQueue<SaxList<DirectedEdge>> routes = new SaxQueue<>();
        V startNode = nodes.getElementAt(0);
        V current = startNode;

        for (int i = 0; i < nodes.getSize(); i++) {
            V next = nodes.getElementAt(i);


            SaxList<DirectedEdge> route = shortestPathAStar(current, next, (a, b) -> 0.0);
            routes.push(route);

            current = next;
        }

        SaxList<DirectedEdge> returnRoute = shortestPathAStar(current, startNode, (a, b) -> 0.0);
        routes.push(returnRoute);

        return routes;
    }

    /**
     * Execute the A* algorithm to determine the shortest path from startNode to endNode.
     *
     * @param startNode the node to start searching
     * @param endNode   the target node
     * @param estimator a (handler) function to estimate the distance (weight) between two nodes or null if no estimator
     * @return a list of edges (from start to end) which comprise the shortest path from startNode to endNode. An empty list will be returned if no path can be found
     * @throws IllegalArgumentException if any parameter is null
     */
    public SaxList<DirectedEdge> shortestPathAStar(V startNode, V endNode, Estimator<V> estimator) {
        if (startNode == null || endNode == null || estimator == null)
            throw new NullNotAllowedException();

        SaxList<V> openNodes = new SaxList<>();
        SaxHashMap<V, Double> costScore = new SaxHashMap<>();
        SaxHashMap<V, DirectedEdge> whereFrom = new SaxHashMap<>(); // Om de route te reconstrueren

        costScore.put(startNode, 0.0);
        openNodes.addElement(startNode);

        while (openNodes.getSize() > 0) {
            V current = openNodes.getElementAt(0);
            double currentScore = costScore.get(current) + estimator.estimate(current, endNode);
            int currentIndex = 0;
            for (int i = 1; i < openNodes.getSize(); i++) {
                V node = openNodes.getElementAt(i);
                double score = costScore.get(node) + estimator.estimate(node, endNode);
                if (score < currentScore) {
                    current = node;
                    currentScore = score;
                    currentIndex = i;
                }
            }
            //Verwijder current uit openNodes
            openNodes.removeElementAt(currentIndex);


            //Bij de endnode zijn we klaar
            //Alleen no de route maken, dus de terugloop naar de startNode waar die vandaan komt where from
            if (current.equals(endNode)) {
                SaxList<DirectedEdge> path = new SaxList<>();
                V node = endNode;
                while (!node.equals(startNode)) {
                    DirectedEdge edge = whereFrom.get(node);
                    path.addElement(edge);
                    node = edge.from();
                }

                // Pad moet nog omgekeerd worden dus van start naar einn i.p.v. van eind naar start
                SaxList<DirectedEdge> correctPath = new SaxList<>();
                for (int i = path.getSize() - 1; i >= 0; i--) {
                    correctPath.addElement(path.getElementAt(i));
                }
                return correctPath;
            }

            //alle edges/neighbors van current aflopen
            SaxList<DirectedEdge> neighbors = adjacencyList.get(current);
            for (int i = 0; i < neighbors.getSize(); i++) {
                DirectedEdge edge = neighbors.getElementAt(i);
                V neighbor = edge.to();

                //De verwachte kosten met uit de klassse Coordinate te berekenen leraar in klas laten zien Kijk Coordinate klasse
                double tentativeCost = costScore.get(current) + edge.weight();

                if (!costScore.containsKey(neighbor) || tentativeCost < costScore.get(neighbor)) {
                    whereFrom.put(neighbor, edge);
                    costScore.put(neighbor, tentativeCost);

                    // Voeg neighbor toe op juiste plek in openNodes prioriteit queue
                    if (!openNodes.contains(neighbor)) {
                        int insertIndex = 0;
                        double neighborScore = costScore.get(neighbor) + estimator.estimate(neighbor, endNode);
                        while (insertIndex < openNodes.getSize()) {
                            V node = openNodes.getElementAt(insertIndex);
                            double score = costScore.get(node) + estimator.estimate(node, endNode);
                            if (neighborScore < score) {
                                break;
                            }
                            insertIndex++;
                        }
                        openNodes.addElementAt(neighbor, insertIndex);
                    }
                }
            }
        }
        return new SaxList<>(); // Geen route gevonden
    }

    @FunctionalInterface
    public interface Estimator<T> {
        double estimate(T current, T target);
    }

    /**
     * A directed edge in the graph.
     */
    public final class DirectedEdge {
        private final V from;
        private final V to;
        private final double weight;

        /**
         * @param from   from node
         * @param to     to node
         * @param weight weight
         */
        DirectedEdge(V from, V to, double weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        public int compare(DirectedEdge o2) {
            return Double.compare(this.weight, o2.weight);
        }

        public V from() {
            return from;
        }

        public V to() {
            return to;
        }

        public double weight() {
            return weight;
        }

        @Override
        public String toString() {
            return from + " -> " + to + " (" + weight + ")";
        }
    }
}
