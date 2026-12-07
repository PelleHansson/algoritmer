import java.util.*;
import java.io.*;

public class roads {
    static class Intersection {
  
        HashSet<Road> roads = new HashSet<>();
        int id;
        Intersection(int id){
            this.id = id;
        
        }
        void addRoad(Road r){
            roads.add(r);
        }
    }
    static class Road {
 
        Intersection u;
        Intersection v;
        int time;
        double puv;
        Road(Intersection u, Intersection v, int time, double puv){
            this.u = u;
            this.v = v;
            this.time = time;
            this.puv = puv;
          
       }
    }


    static int monteCarlo(Intersection start, Intersection end, Random r) {
        Intersection current = start;
        int totalTime = 0;

        while(current != end){
            double p = r.nextDouble();
            double sum = 0;

            for(Road road : current.roads){
                sum += road.puv;
                if(sum >= p){
                    totalTime += road.time;
                    current = road.v;
                    break;
                }
            }
        }
        return totalTime;

    }


    static boolean reachable(Intersection start, Intersection end, int N) {
        boolean[] visited = new boolean[N];
        Queue<Intersection> queue = new LinkedList<>();
        queue.add(start);
        visited[start.id] = true;
        while (!queue.isEmpty()) {
            Intersection current = queue.poll();
            if (current == end) {
                return true;
            }
            for (Road road : current.roads) {
                Intersection next = road.v;
                if (!visited[next.id]) {
                    visited[next.id] = true;
                    queue.add(next);
                }
            }
        }
        return false;
    }
    static HashMap<Integer, Intersection> reachableSet(Intersection start, Intersection[] intersections) {
        HashMap<Integer, Intersection> visited = new HashMap<>();
        Queue<Intersection> queue = new LinkedList<>();
        queue.add(start);
        visited.put(start.id, start);
        while (!queue.isEmpty()) {
            Intersection current = queue.poll();
            for (Road road : current.roads) {
                Intersection next = road.v;
                if (!visited.containsKey(next.id)) {
                    visited.put(next.id, next);
                    queue.add(next);
                }
            }
        }
        return visited;
    }



    static double[] solve(Intersection[] intersections,int N, int H) {
       int size = N - 1; //last colum is the answers
        double[][] matrix = new double[size][N];

        for (int u = 0; u < N; u++) {
            if (u != H) {
                int row = u < H ? u : u - 1; //adjust for rem0oving H from the equations
            
                matrix[row][row] = 1.0;
            
                for (Road road : intersections[u].roads) {
                    int v = road.v.id;
                
                    matrix[row][size] += road.puv * road.time;
                
                    if (v != H) {
                        int col = v < H ? v : v - 1;
                        matrix[row][col] -= road.puv;
                    }
                }
            }
        }
        gaussianElimination(matrix);
        double[] x = new double[N];
        x[H] = 0;
        for (int i = 0; i < N; i++) {
            if (i != H) {
                int row = i < H ? i : i - 1;
                x[i] = matrix[row][size];
            }
        }
        return x;
    }
    static double[] solve(Map<Integer, Intersection> intersections, int totN, int H) {
       
        int[] idToIndex = new int[totN];
        int size = 0;  
        Arrays.fill(idToIndex, -1);
        for (int id : intersections.keySet()) {
             if (id != H)  idToIndex[id] = size++;
        }
        //int size = N - 1; //last colum is the answers
        double[][] matrix = new double[size][size + 1]; //last colum is the answers

        for (int u : intersections.keySet()) {
            if (u != H) {
                int row = idToIndex[u];
                matrix[row][row] = 1.0; //adjust for rem0oving H from the equations
                for (Road road : intersections.get(u).roads) {
                    int v = road.v.id;
                
                    matrix[row][size] += road.puv * road.time;
                
                    if (v != H) {
                       int col = idToIndex[v];
                        matrix[row][col] -= road.puv;
                    }
                }
            }
        }

        gaussianElimination(matrix);

        double[] x = new double[totN];
        x[H] = 0;
        for (int id : intersections.keySet()) {
            if (id != H) {
                x[id] = matrix[idToIndex[id]][size];
            }
        }
        return x;
    }


    static void gaussianElimination(double[][] a) {
        int size = a.length;
        for (int i = 0; i < size; i++) {
            int maxRow = i;
            for (int j = i + 1; j < size; j++) {
                if (Math.abs(a[j][i]) > Math.abs(a[maxRow][i])) {
                    maxRow = j;
                }
            }
            double[] temp = a[i];
            a[i] = a[maxRow];
            a[maxRow] = temp;
            double pivot = a[i][i];

            if (Math.abs(pivot) < 1e-12) {
                throw new IllegalStateException( "System has no unique solution");
            }
            for (int j = i; j <= size; j++) {
                a[i][j] /= pivot;
            }
            for (int k = 0; k < size; k++) {
                if (k == i) continue;
                double factor = a[k][i];
                for (int j = i; j <= size; j++) {
                    a[k][j] -= factor * a[i][j];
                }
            }
        }
    }








    public static void main(String[] args)throws IOException {
        Scanner in = new Scanner(new File(args[0]));
        in.useLocale(Locale.US);
        int N  = in.nextInt();
        int M = in.nextInt();
        int H = in.nextInt();
        int F = in.nextInt();
        int P = in.nextInt();
        Intersection[] intersections = new Intersection[N];
        for (int i = 0; i < N; i++) {
            intersections[i] = new Intersection(i);
        }
        while (in.hasNext()) {
            int u = in.nextInt();
            int v = in.nextInt();
            int time = in.nextInt();
            double puv = in.nextDouble();
            double pvu = in.nextDouble();
            
            Road ruv = new Road(intersections[u], intersections[v], time, puv);
            Road rvu = new Road(intersections[v], intersections[u], time, pvu);
            intersections[u].addRoad(ruv);
            intersections[v].addRoad(rvu);
        }
        in.close();
         int iterations = Integer.parseInt(args[1]);
        long ftime = 0;
        long ptime = 0;
        double f = 0;
        double p = 0;
        try {
            double[] expectedTimes = solve(intersections,N, H);
            f = expectedTimes[F];
            p = expectedTimes[P];
            // System.out.println("Expected times markov:");
            // System.out.println("Average time for fedup: " + expectedTimes[F]);
            // System.out.println("Average time for postnhl: " + expectedTimes[P]);
            // System.out.println("accuracy: " + (Math.abs(expectedTimes[F] - (ftime / (double)iterations)) / expectedTimes[F] * 100) + "% for fedup");
            // System.out.println("accuracy: " + (Math.abs(expectedTimes[P] - (ptime / (double)iterations)) / expectedTimes[P] * 100) + "% for postnhl");
        } catch (IllegalStateException e) {
            System.out.println("Original Expected times markov:");
            System.out.println("System has no unique solution");
            HashMap<Integer, Intersection> reachableSet = reachableSet(intersections[H], intersections);
            try{

                double[] expectedTimes = solve(reachableSet,N, H);

                System.out.println("Expected times markov:");
                System.out.println("Average time for fedup: " + expectedTimes[F]);
                System.out.println("Average time for postnhl: " + expectedTimes[P]);

            }
            catch(IllegalStateException e2){
             
                System.out.println("System has no unique solution");
            }
        }
        Random random = new Random();

        boolean fedupReachable = reachable(intersections[F], intersections[H], N);
        boolean postnhlReachable = reachable(intersections[P], intersections[H], N);


       
        if (!fedupReachable) {
            System.out.println("Fedup is not reachable from home");
        }
        if (!postnhlReachable) {
            System.out.println("Postnhl is not reachable from home");
        }
        for (int i = 0; i < iterations; i++) {
            
            double ftotal = 0;
            double ptotal = 0;
            double ftemp = Double.MAX_VALUE;
            double ptemp = Double.MAX_VALUE;
            int count = 0;
            long time = System.currentTimeMillis();
            int consecutiveRuns = 0;
            while (consecutiveRuns < 10) {

                ftotal += monteCarlo(intersections[F], intersections[H], random);
                ptotal += monteCarlo(intersections[P], intersections[H], random);

                count++;

                ftemp = ftotal / count;
                ptemp = ptotal / count;
                if(Math.abs(f - ftemp) / Math.abs(f) < 1e-3 &&  Math.abs(p - ptemp) / Math.abs(p) < 1e-3){
                    consecutiveRuns++;
                }
                else{
                    consecutiveRuns = 0;
                }
            }
            time = System.currentTimeMillis() - time;
            System.out.println("Monte Carlo iteration "+ (i + 1) + ":" + count + " runs, time taken: " + time + " ms");
        }


        // System.out.println("Expected times Monte Carlos ("+ iterations + " iterations):");
        // System.out.println("Average time for fedup: " + ftime /  (double)iterations);
        // System.out.println("Average time for postnhl: " + ptime /  (double)iterations);
        // //System.out.println("Time taken: " + time + " ms");
        
        
        // try {
        //     double[] expectedTimes = solve(intersections,N, H);
            
        //     System.out.println("Expected times markov:");
        //     System.out.println("Average time for fedup: " + expectedTimes[F]);
        //     System.out.println("Average time for postnhl: " + expectedTimes[P]);
        //     System.out.println("accuracy: " + (Math.abs(expectedTimes[F] - (ftime / (double)iterations)) / expectedTimes[F] * 100) + "% for fedup");
        //     System.out.println("accuracy: " + (Math.abs(expectedTimes[P] - (ptime / (double)iterations)) / expectedTimes[P] * 100) + "% for postnhl");
        // } catch (IllegalStateException e) {
        //     System.out.println("Original Expected times markov:");
        //     System.out.println("System has no unique solution");
        //     HashMap<Integer, Intersection> reachableSet = reachableSet(intersections[H], intersections);
        //     try{

        //         double[] expectedTimes = solve(reachableSet,N, H);

        //         System.out.println("Expected times markov:");
        //         System.out.println("Average time for fedup: " + expectedTimes[F]);
        //         System.out.println("Average time for postnhl: " + expectedTimes[P]);

        //     }
        //     catch(IllegalStateException e2){
             
        //         System.out.println("System has no unique solution");
        //     }
        // }
    }
}
