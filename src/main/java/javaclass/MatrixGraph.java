package javaclass;

public interface MatrixGraph<T> extends Graph<T> {
    double[][] matrix();
    DynamicArray<T>  vertexList();
    HashTable<T, Integer> indexMap();
    HashSet<T> neighbors(T vertex);
}
