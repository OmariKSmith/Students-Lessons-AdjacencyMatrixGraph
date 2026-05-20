package javaclass;


public class GraphDemo {

    public static void main(String[] args) {

       // demo(new AdjacencyListGraph<>(false));
      //  System.out.println();

        demo(new AdjacencyMatrixGraph<>());
    }

    static void demo(Graph<String> g) {

        g.addVertex("Seattle");
        g.addVertex("San Francisco");
        g.addEdge("Seattle", "San Francisco",9);
       // g.removeVertex("Seattle");

        g.addVertex("Los Angles");
        g.addVertex("Denver");
        g.addVertex("Kansas City");
        g.addVertex("Chicago");
        g.addVertex("Boston");
        g.addVertex("New York");
        g.addVertex("Atlanta");
        g.addVertex("Miami");
        g.addVertex("Dallas");
        g.addVertex("Houston");


        g.addEdge("Seattle", "Chicago",12);
        g.addEdge("Seattle", "Denver",13);
        g.addEdge("San Francisco", "Seattle",9);
        g.addEdge("San Francisco", "Los Angles",8);
        g.addEdge("San Francisco", "Denver",12);

        g.addEdge("Los Angles", "Dallas",12);
        g.addEdge("Los Angles", "Denver",10);
        g.addEdge("Los Angles", "San Francisco",8);
        g.addEdge("Los Angles", "Kansas City",10);

        g.addEdge("Denver", "Los Angles",10);
        g.addEdge("Denver", "Kansas City",3);
        g.addEdge("Denver", "Chicago",7);
        g.addEdge("Denver", "Seattle",13);
        g.addEdge("Denver", "San Francisco",12);

        g.addEdge("Kansas City", "Denver",3);
        g.addEdge("Kansas City", "Los Angles",10);
        g.addEdge("Kansas City", "New York",12);
        g.addEdge("Kansas City", "Atlanta",12);
        g.addEdge("Kansas City", "Dallas",3);


        g.addEdge("Chicago","Boston",14);
        g.addEdge("Chicago","Denver",7);
        g.addEdge("Chicago","Seattle",12);
        g.addEdge("Chicago","New York",12);
        g.addEdge("Chicago","Kansas City",8);

        g.addEdge("Boston", "Chicago",14);
        g.addEdge("Boston", "New York",2);

        g.addEdge("New York","Atlanta",12);
        g.addEdge("New York","Chicago",12);
        g.addEdge("New York","Kansas City",12);

        g.addEdge("Atlanta", "New York",12);
        g.addEdge("Atlanta", "Kansas City",12);
        g.addEdge("Atlanta", "Houston",12);
        g.addEdge("Atlanta", "Miami",3);

        g.addEdge("Miami", "Houston",12);

        g.addEdge("Dallas","Houston",2);
        g.addEdge("Dallas","Kansas City",3);
        g.addEdge("Dallas","Los Angles",12);


        g.addEdge("Houston","Atlanta",12);
        g.addEdge("Houston","Dallas",2);
        g.addEdge("Houston","Miami",12);

        AdjacencyMatrixGraph<String> ag = (AdjacencyMatrixGraph<String>)g;
        System.out.println(g);
        ag.printMatrix();

        //System.out.println(" bfs from Seattle"+ g.bfs("Seattle"));
        System.out.println("Vertices     : " + g.vertexCount());
        System.out.println("Edge count   : " + g.edgeCount());



    }
}