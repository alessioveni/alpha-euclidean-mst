/*
 * EMST con algoritmo di Prim e Priority Queue.
 * 
 * Ho implementato l'algoritmo di Prim usando una MinPQ che permette
 * di aggiornare le chiavi in O(logn). Questo dà O(nlogn) operazioni sulla coda.
 * 
 * Con 100000 punti e a = 40 ci mette 1 minuto e 7 secondi.
 * Ho valutato tecniche come spatial grid (circa 10 sec) ma ho preferito seguire
 * l'algoritmo descritto nel testo del progetto.
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class EMST {

    static class MinPQ {

        private List<Entry> heap;
        
        static class Entry {
            double distanza; // peso corrente
            int puntoIndex; // indice
            int heapIndex; // posizione heap
            
            Entry(double distanza, int puntoIndex) {
                this.distanza = distanza;
                this.puntoIndex = puntoIndex;
                this.heapIndex = -1;
            }
        }
        
        // costruttore
        public MinPQ() {
            this.heap = new ArrayList<>();
        }

        public boolean isEmpty() {
            return heap.isEmpty();
        }
        
        public int size() {
            return heap.size();
        }
        
        // inserisce un nuovo elemento
        public Entry insert(double distanza, int puntoIndex) {
            Entry entry = new Entry(distanza, puntoIndex);
            heap.add(entry);
            int i = heap.size() - 1;
            entry.heapIndex = i;
            upHeap(i);
            return entry;
        }

        // aggiorna la distanza di un elemento
        public void updateKey(Entry entry, double nuovaDistanza) {
            double vecchia = entry.distanza;
            entry.distanza = nuovaDistanza;
            int i = entry.heapIndex;
            if (i >= 0 && i < heap.size()) {
                if (nuovaDistanza < vecchia) {
                    upHeap(i);
                } else {
                    downHeap(i);
                }
            }
        }
        
        // restituisce l'elemento con distanza minima senza rimuoverlo
        public Entry min() {
            if (isEmpty()) return null;
            return heap.get(0);
        }
        
        // rimuove e restituisce l'elemento con distanza minima
        public Entry removeMin() {
            if (isEmpty()) return null;
            Entry result = heap.get(0);
            int last = heap.size() - 1;
            swap(0, last);
            heap.remove(last);
            if (!isEmpty()) {
                downHeap(0);
            }
            result.heapIndex = -1;
            return result;
        }

        // ---- metodi ausiliari per mantenere la proprietà di heap ----
        private void downHeap(int i) {
            while (true) {
                int left = 2 * i + 1;
                if (left >= heap.size()) break;
                
                int smallest = left;
                int right = left + 1;
                if (right < heap.size() && 
                    heap.get(right).distanza < heap.get(left).distanza) {
                    smallest = right;
                }
                
                if (heap.get(i).distanza <= heap.get(smallest).distanza) {
                    break;
                }
                
                swap(i, smallest);
                i = smallest;
            }
        }
        
        private void upHeap(int i) {
            while (i > 0) {
                int parent = (i - 1) / 2;
                if (heap.get(i).distanza >= heap.get(parent).distanza) {
                    break;
                }
                swap(i, parent);
                i = parent;
            }
        }
        
        // scambia due elementi nell'heap
        private void swap(int i, int j) {
            Entry temp = heap.get(i);
            heap.set(i, heap.get(j));
            heap.set(j, temp);
            heap.get(i).heapIndex = i;
            heap.get(j).heapIndex = j;
        }
    }
    
    // Classe per rappresentare un arco
    static class Arco {
        Point p1, p2;
        double peso;
        
        Arco(Point p1, Point p2) {
            this.p1 = p1;
            this.p2 = p2;
            this.peso = p1.distanza(p2);
        }
    }

    // Classe per rappresentare un punto
    static class Point {
        int x, y;
        int index;
        
        Point(int x, int y, int index) {
            this.x = x;
            this.y = y;
            this.index = index;
        }
        
        double distanza(Point altro) {
            double dx = this.x - altro.x;
            double dy = this.y - altro.y;
            double sqrt = Math.sqrt(dx * dx + dy * dy);
            return sqrt;
        }
    }
    
    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Commando errato, riprova.");
            return;
        }
        
        String file = args[0];
        double alpha = Double.parseDouble(args[1]);
        
        try {
            List<Point> punti = read(file);
            List<Arco> mst = calcolaEMST(punti, alpha);
            
            if (mst == null) { // se null, significa che non è stato possibile costruire l'MST (FAIL)
                System.out.println("FAIL");
            } else { // stampiamo il risultato
                print(punti.size(), mst);
            }
            
        } catch (IOException e) {
            System.err.println("Errore nella lettura del file: " + e.getMessage());
        }
    }
    
    // legge i punti dal file di input
    static List<Point> read(String file) throws IOException {
        List<Point> punti = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        int count = 0;
        String linea;
        
        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty()) continue;
            
            linea = linea.replace("(", "").replace(")", "");
            String[] parti = linea.split(",");
            int x = Integer.parseInt(parti[0].trim());
            int y = Integer.parseInt(parti[1].trim());
            
            punti.add(new Point(x, y, count));
            count++;
        }
        
        br.close();
        return punti;
    }
    
    // calcola l'EMST con vincolo alpha usando l'algoritmo di Prim
    static List<Arco> calcolaEMST(List<Point> punti, double alpha) {
        int n = punti.size();
        if (n == 0) return new ArrayList<>();
        if (n == 1) return new ArrayList<>(); 
    
        boolean[] visited = new boolean[n]; // inclusi nell'MST
        double[] dist = new double[n];
        int[] parent = new int[n]; 
        MinPQ.Entry[] entries = new MinPQ.Entry[n];
        
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        
        MinPQ pq = new MinPQ();
        List<Arco> edges = new ArrayList<>();
        
        visited[0] = true; 
        
        // inizializza distanze e PQ
        for (int i = 1; i < n; i++) {
            double d = punti.get(0).distanza(punti.get(i));
            dist[i] = d;
            parent[i] = 0;
            entries[i] = pq.insert(d, i);
        }
        
        // costruisce l'MST
        while (!pq.isEmpty()) {
            MinPQ.Entry minEntry = pq.removeMin();
            int u = minEntry.puntoIndex;
            double minDist = minEntry.distanza;
            
            if (minDist > alpha) {
                return null; // FAIL
            }
            
            visited[u] = true;
            edges.add(new Arco(punti.get(parent[u]), punti.get(u)));
            
            // aggiorna distanze dei punti adiacenti
            for (int v = 0; v < n; v++) {
                if (!visited[v]) {
                    double d = punti.get(u).distanza(punti.get(v));
                    if (d < dist[v]) {
                        dist[v] = d;
                        parent[v] = u;
                        pq.updateKey(entries[v], d); // aggiorna la distanza nella PQ
                    }
                }
            }
        }
        
        return edges;

    }
    
    // stampa il risultato
    static void print(int n, List<Arco> archi) {

        double pesoTot = 0.0;
        for (Arco a : archi) {
            pesoTot += a.peso;
        }
        System.out.println(pesoTot);
        
        // stampa gli archi solo se n <= 10
        if (n <= 10) {
            for (Arco a : archi) {
                System.out.println("(" + a.p1.x + "," + a.p1.y + ")" + "(" + a.p2.x + "," + a.p2.y + ")");
            }
        }

    }
}