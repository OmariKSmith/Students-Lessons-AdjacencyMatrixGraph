package javaclass;



/**
 * Adjacency-matrix implementation of an undirected weighted {@link Graph}.
 *
 * <p>matrix[i][j] holds the edge weight between vertex i and vertex j,
 * or Double.NaN when no edge exists. The matrix is always symmetric.
 *
 * <pre>
 * Complexity
 *   Space         O(V²)
 *   addVertex     O(V)    matrix must be resized
 *   removeVertex  O(V²)   matrix must be compacted
 *   addEdge       O(1)
 *   removeEdge    O(1)
 *   hasEdge       O(1)
 *   getEdgeWeight O(1)
 *   neighbors     O(V)
 *   degree        O(V)
 *   bfs / dfs     O(V²)
 * </pre>
 *
 * @param <T> vertex value type
 */
public class AdjacencyMatrixGraph<T> implements MatrixGraph<T> {

    private static final double NO_EDGE = Double.NaN;
    private final DynamicArray<T> vertexList = new DynamicArray<>();
    private final HashTable<T, Integer> indexMap = new HashTable<>(12);

    /** matrix[i][j] = weight, or NO_EDGE when absent. Always symmetric. */
    private double[][] matrix = new double[0][0];
    private int edgeCount = 0;

    //  Vertex operations

    @Override
    public boolean addVertex(T value) {

        if (indexMap.get(value) != null) return false;

        // capture indexes
        int oldSize = vertexList.size();
        int newSize = oldSize + 1;

        // initialize temp matrix [newSize][newSize]
        double[][] grown = new double[newSize][newSize];

        //walker loop: value found in matrix? add value to grown : add NaN
        for (int i = 0; i < newSize; i++)
            for (int j = 0; j < newSize; j++)
                grown[i][j] = (i < oldSize && j < oldSize) ? matrix[i][j] : NO_EDGE;

        matrix = grown;

        // update bridge
        indexMap.put(value, oldSize);

        vertexList.add(value);
        return true;
    }

    @Override
    public boolean removeVertex(T value) {
        if (indexMap.get(value)==null) return false;

        int removeIdx = indexMap.get(value);
        int oldSize = vertexList.size();
        int newSize = oldSize - 1;

        for (int j = 0; j < oldSize; j++)
            if (hasRawEdge(removeIdx, j)) edgeCount--;

        double[][] shrunk = new double[newSize][newSize];
        int ni = 0;
        for (int i = 0; i < oldSize; i++) {
            if (i == removeIdx) continue;
            int nj = 0;
            for (int j = 0; j < oldSize; j++) {
                if (j == removeIdx) continue;
                shrunk[ni][nj++] = matrix[i][j];
            }
            ni++;
        }
        matrix = shrunk;

        vertexList.remove(removeIdx);
        // remove the deleted vertex's key from the map
        indexMap.remove(value);
        // re-index all vertices that shifted left after the removed index
        for (int i = removeIdx; i < vertexList.size(); i++) {
            indexMap.put(vertexList.get(i), i);
        }

        return true;
    }

    @Override public boolean containsVertex(T value) {
        return indexMap.get(value) != null;
    }

    public HashTable<T,Integer>  vertices() {
        return indexMap;
    }

    @Override public int     vertexCount() {
        return vertexList.size();
    }



    //  Edge operations

    // default weighted version of add edge
    @Override
    public boolean addEdge(T from, T to) {
        return addEdge(from, to, 1.0);
    }

    @Override
    public boolean addEdge(T from, T to, double weight) {
        requireVertex(from);
        requireVertex(to);
        int i = indexMap.get(from);
        int j = indexMap.get(to);
        if (hasRawEdge(i, j)) return false;
        matrix[i][j] = weight;
        matrix[j][i] = weight;
        edgeCount++;
        return true;
    }

    @Override
    public boolean removeEdge(T from, T to) {
        if (!containsVertex(from) || !containsVertex(to)) return false;
        int i = indexMap.get(from);
        int j = indexMap.get(to);
        if (!hasRawEdge(i, j)) return false;
        matrix[i][j] = NO_EDGE;
        matrix[j][i] = NO_EDGE;
        edgeCount--;
        return true;
    }

    @Override
    public boolean hasEdge(T from, T to) {
        if (!containsVertex(from) || !containsVertex(to)) return false;
        return hasRawEdge(indexMap.get(from), indexMap.get(to));
    }

    @Override public boolean isEmpty() { return vertexList.isEmpty(); }
    @Override public int edgeCount() { return edgeCount; }

    @Override
    public double getEdgeWeight(T from, T to) {
        requireVertex(from);
        requireVertex(to);
        double w = matrix[indexMap.get(from)][indexMap.get(to)];
        if (Double.isNaN(w))
            throw new IllegalArgumentException("No edge between " + from + " and " + to);
        return w;
    }

    //  Adjacency
    @Override
    public HashSet<T> neighbors(T vertex) {
        requireVertex(vertex);
        int i = indexMap.get(vertex);
        HashSet<T> result = new HashSet<>();
        for (int j = 0; j < vertexList.size(); j++)
            if (hasRawEdge(i, j)) result.add(vertexList.get(j));
        return result;
    }


    @Override
    public int degree(T vertex) {
        requireVertex(vertex);
        int i = indexMap.get(vertex);
        int count = 0;
        for (int j = 0; j < vertexList.size(); j++)
            if (hasRawEdge(i, j)) count++;
        return count;
    }

    // ------------------------------------------------------------------ //
    //  Traversal
    // ------------------------------------------------------------------ //


    @Override
    public DynamicArray<T> bfs(T start) {
        requireVertex(start);
        int n = vertexList.size();
        boolean[] visited = new boolean[n];
        DynamicArray<T> result = new DynamicArray<>();
        PriorityQueue<Integer> queue = new PriorityQueue<>();

        int startIdx = indexMap.get(start);
        visited[startIdx] = true;
        queue.add(startIdx);

        while (queue.size() > 0) {
            int cur = queue.remove();
            result.add(vertexList.get(cur));
            for (int j = 0; j < n; j++)
                if (!visited[j] && hasRawEdge(cur, j)) { visited[j] = true; queue.add(j); }
        }
        return result;
    }


    @Override
    public DynamicArray<T> dfs(T start) {
        requireVertex(start);
        int n = vertexList.size();
        boolean[] visited = new boolean[n];
        DynamicArray<T>   result  = new DynamicArray<>();
        dfsRecurse(indexMap.get(start), visited, result);
        return result;
    }

    private void dfsRecurse(int idx, boolean[] visited, DynamicArray<T> result) {
        visited[idx] = true;
        result.add(vertexList.get(idx));
        for (int j = 0; j < vertexList.size(); j++)
            if (!visited[j] && hasRawEdge(idx, j)) dfsRecurse(j, visited, result);
    }

    @Override
    public void clear() {
        vertexList.clear();
        indexMap.rehash(1);
        matrix = new double[0][0];
        edgeCount = 0;
    }


    public void printMatrix() {
        int n = vertexList.size();
        for (int i = 0; i < n; i++) {
            System.out.printf("%15s [", vertexList.get(i));
            for (int j = 0; j < n; j++)
                if (hasRawEdge(i, j)) System.out.printf("%6.2f", matrix[i][j]);
                else                  System.out.print("     -");
            System.out.println(" ]");
        }
    }

    @Override
    public String toString() {
        return "UndirectedAdjacencyMatrixGraph (V=" + vertexCount() + ", E=" + edgeCount + ")";
    }

    /** Returns the raw weight matrix — read-only use only. */
    public double[][] matrix() { return matrix; }

    /** Returns the vertex list — read-only use only. */
    public DynamicArray<T> vertexList() { return vertexList; }

    /** Returns the index map — read-only use only. */
    public HashTable<T, Integer> indexMap() { return indexMap; }


    private boolean hasRawEdge(int i, int j) { return !Double.isNaN(matrix[i][j]); }

    private void requireVertex(T value) {
        if (indexMap.get(value)== null)
            throw new IllegalArgumentException("Vertex not found: " + value);
    }
}