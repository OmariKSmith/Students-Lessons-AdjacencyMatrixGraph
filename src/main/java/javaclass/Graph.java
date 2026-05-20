package javaclass;

/**
 * Generic interface for an undirected weighted adjacency-list graph.
 *
 * @param <T> vertex value type
 */
public interface Graph<T> {

    boolean addVertex(T value);
    boolean removeVertex(T value);
    boolean containsVertex(T value);
    int vertexCount();

    boolean addEdge(T from, T to);
    boolean addEdge(T from, T to, double weight);
    boolean removeEdge(T from, T to);
    boolean hasEdge(T from, T to);
    double getEdgeWeight(T from, T to);
    int edgeCount();

    int degree(T vertex);
    DynamicArray<T> bfs(T start);
    DynamicArray<T> dfs(T start);
    boolean isEmpty();
    void clear();



}