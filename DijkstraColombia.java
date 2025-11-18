import java.util.*;

public class DijkstraColombia {

    // ------------ Clase Edge (arista) ------------
    static class Edge {
        int destino;
        double peso;
        Edge(int d, double p) { destino = d; peso = p; }
    }

    // ------------ Clase Grafo con listas de adyacencia ------------
    static class Grafo {
        ArrayList<LinkedList<Edge>> ady;
        int n;

        Grafo(int n) {
            this.n = n;
            ady = new ArrayList<>();
            for (int i = 0; i < n; i++) ady.add(new LinkedList<>());
        }

        void addEdge(int a, int b, double peso) {
            ady.get(a).add(new Edge(b, peso));
            ady.get(b).add(new Edge(a, peso)); 
        }
    }

    // ------------ Resultado de Dijkstra ------------
    static class DijkstraResult {
        double[] dist;
        int[] prev;
        DijkstraResult(int n) {
            dist = new double[n];
            prev = new int[n];
            Arrays.fill(dist, Double.POSITIVE_INFINITY);
            Arrays.fill(prev, -1);
        }
    }

    // ------------ Implementación del algoritmo de Dijkstra ------------
    public static DijkstraResult dijkstra(Grafo g, int src) {
        int n = g.n;
        DijkstraResult r = new DijkstraResult(n);
        r.dist[src] = 0;

        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        pq.add(new double[]{0, src});

        boolean[] visitado = new boolean[n];

        while (!pq.isEmpty()) {
            double[] act = pq.poll();
            int u = (int) act[1];
            if (visitado[u]) continue;
            visitado[u] = true;

            for (Edge e : g.ady.get(u)) {
                if (r.dist[e.destino] > r.dist[u] + e.peso) {
                    r.dist[e.destino] = r.dist[u] + e.peso;
                    r.prev[e.destino] = u;
                    pq.add(new double[]{r.dist[e.destino], e.destino});
                }
            }
        }
        return r;
    }

    // ------------ Reconstrucción del camino ------------
    public static List<Integer> getPath(int destino, int[] prev) {
        LinkedList<Integer> path = new LinkedList<>();
        while (destino != -1) {
            path.addFirst(destino);
            destino = prev[destino];
        }
        return path;
    }

    // ------------ Creación del grafo de Colombia ------------
    public static Map<String,Object> crearGrafoColombia() {

        String[] ciudades = {
            "Cali", "Palmira", "Buga", "Tuluá", "Cartago",
            "Pereira", "Armenia", "Ibagué", "Medellín",
            "Montería", "Sincelejo", "Barranquilla", "Cartagena"
        };

        int n = ciudades.length;

        Map<String,Integer> id = new HashMap<>();
        for (int i = 0; i < n; i++) id.put(ciudades[i], i);

        Grafo g = new Grafo(n);

        // ---- Conexiones reales de las vías principales ----
        g.addEdge(id.get("Cali"), id.get("Palmira"), 28);
        g.addEdge(id.get("Palmira"), id.get("Buga"), 50);
        g.addEdge(id.get("Buga"), id.get("Tuluá"), 23);
        g.addEdge(id.get("Tuluá"), id.get("Cartago"), 35);
        g.addEdge(id.get("Cartago"), id.get("Pereira"), 21);
        g.addEdge(id.get("Pereira"), id.get("Armenia"), 49);
        g.addEdge(id.get("Armenia"), id.get("Ibagué"), 92);
        g.addEdge(id.get("Ibagué"), id.get("Medellín"), 215);
        g.addEdge(id.get("Medellín"), id.get("Montería"), 242);
        g.addEdge(id.get("Montería"), id.get("Sincelejo"), 65);
        g.addEdge(id.get("Sincelejo"), id.get("Barranquilla"), 110);
        g.addEdge(id.get("Barranquilla"), id.get("Cartagena"), 120);

        Map<String,Object> result = new HashMap<>();
        result.put("grafo", g);
        result.put("ids", id);
        result.put("ciudades", ciudades);
        return result;
    }

    // ------------ Main ------------
    public static void main(String[] args) {

        Map<String,Object> mapa = crearGrafoColombia();
        Grafo g = (Grafo) mapa.get("grafo");
        Map<String,Integer> id = (Map<String,Integer>) mapa.get("ids");
        String[] ciudades = (String[]) mapa.get("ciudades");

        int inicio = id.get("Cali");
        int fin = id.get("Cartagena");

        DijkstraResult r = dijkstra(g, inicio);

        // Mostrar camino mínimo
        List<Integer> camino = getPath(fin, r.prev);
        System.out.println("Camino mínimo Cali → Cartagena:\n");

        for (int c : camino) {
            System.out.print(ciudades[c] + " -> ");
        }

        System.out.println("\n\nDistancia total: " + r.dist[fin] + " km\n");

        // ----- ORDENAMIENTO de los recorridos -----
        List<Double> distancias = new ArrayList<>();
        for (double d : r.dist) if (d < Double.POSITIVE_INFINITY) distancias.add(d);

        Collections.sort(distancias); // método de ordenamiento
        System.out.println("Distancias ordenadas desde Cali:");
        distancias.forEach(System.out::println);
    }
}
