import java.io.*;
import java.util.*;

public class treewidth {
    static class Node {
        
        List<Integer> bag;
        List<Node> children = new ArrayList<>();

        Map<Integer, Integer> score = new HashMap<>();

        Node(Set<Integer> bag) {
            this.bag =  new ArrayList<>(bag);
        }
    }
    static List<Set<Integer>> subsets(Set<Integer> bag) {
        List<Set<Integer>> result = new ArrayList<>();
        result.add(new HashSet<>());
        
        for (int v : bag) {
            int size = result.size();

            for (int i = 0; i < size; i++) {
                Set<Integer> copy = new HashSet<>(result.get(i));
                copy.add(v);
                result.add(copy);
            }
        }

        return result;
    }

    static boolean independent(int mask, Node node, Map<Integer, Set<Integer>> graph) {
        for (int i = 0; i < node.bag.size(); i++) {
            if ((mask & (1 << i)) != 0) {
                int v = node.bag.get(i);
                for (int j = i + 1; j < node.bag.size(); j++) {
                    if ((mask & (1 << j)) != 0) {
                        int u = node.bag.get(j);

                        if (graph.get(v).contains(u)) {
                            return false;
                        }
                    }
                }
            }
        }
    return true;
    }

    static List<Integer> intersection(Node node, Node child) {
        List<Integer> result = new ArrayList<>();
        for (int v : node.bag) 
            if (child.bag.contains(v)) 
                result.add(v);
       
        return result;
    }

   
    

   
   static void solve(Node node, Map<Integer, Set<Integer>> graph) {
        for (Node child : node.children) {
            solve(child, graph);
        }
        int totalMasks = 1 << node.bag.size();

        for (int mask = 0; mask < totalMasks; mask++) {
            if (independent(mask,node, graph)) {
                int value = Integer.bitCount(mask);
                boolean possible = true;

                for (Node child : node.children) {
                    int best = -1;


                    List<Integer> common = intersection(node, child);
                     for (int childMask : child.score.keySet()) { //each subset 
                        int commonCount = 0;
                        boolean sameResult = true;

                        for (int v : common) {
                            int i = node.bag.indexOf(v);
                            int j = child.bag.indexOf(v);

                            boolean selected = (mask & (1 << i)) != 0;
                            boolean childSelected = (childMask & (1 << j)) != 0;

                            if (selected != childSelected) {
                                sameResult = false;
                                break;
                            }

                            if (selected) {
                                commonCount++;
                            }
                        }
                        if (sameResult) {
                            int candidate = child.score.get(childMask) - commonCount;
                            best = Math.max(best, candidate);
                        }
                    }
                    if (best == -1) {
                        possible = false;
                        break;
                    }
                    value += best;
                }
                if (possible) {
                node.score.put(mask, value);
                }
            }
        }

        for (Node child : node.children) {
            child.score.clear();
        }
    }
    static Node buildTree(int current,int parent, Map<Integer, Node> nodes,Map<Integer, List<Integer>> edges) {
       Node node = nodes.get(current);
       for (int neighbor : edges.get(current)) {
           if (neighbor == parent) {
               continue;
           }
           Node child = buildTree(neighbor, current, nodes, edges);
           node.children.add(child);
       }
       return node;
    }
    public static void main(String[] args) throws IOException{
        Map<Integer, Set<Integer>> graph = new HashMap<>();
        BufferedReader reader = new BufferedReader(new FileReader("data/" + args[0] + ".gr"));
        int n = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("c")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts[0].equals("p")) {
                n = Integer.parseInt(parts[2]);
                for (int i = 1; i <= n; i++) {
                graph.put(i, new HashSet<>());
                }
            } else {
                int u = Integer.parseInt(parts[0]);
                int v = Integer.parseInt(parts[1]);
                
                graph.get(u).add(v);
                graph.get(v).add(u);
            }
        }
        
        reader.close();
        Map<Integer, Node> nodes = new HashMap<>();
        Map<Integer, List<Integer>> edges = new HashMap<>();
        reader = new BufferedReader(new FileReader("data/" + args[0] +".td"));
        int maxBagSize = 0;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("c") || line.startsWith("s")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts[0].equals("b")) {
                int id = Integer.parseInt(parts[1]);
                Set<Integer> bag = new HashSet<>();

                for (int i = 2; i < parts.length; i++) {
                    bag.add(Integer.parseInt(parts[i]));
                }
                nodes.put(id, new Node(bag));
                edges.put(id, new ArrayList<>());
                maxBagSize = Math.max(maxBagSize, bag.size());
            
            } else {
                int u = Integer.parseInt(parts[0]);
                int v = Integer.parseInt(parts[1]);
            
                edges.get(u).add(v);
                edges.get(v).add(u);
            }
        }
        reader.close();
        Node root = buildTree(1, -1, nodes, edges);
        long time = System.currentTimeMillis();
        solve(root, graph);
        time = System.currentTimeMillis() - time;
       
        int answer = Collections.max(root.score.values());
        int w = maxBagSize - 1;
        System.out.println(" & $" + n + "$ & $" + w + "$ & $" + answer + "$ \\\\ % time = " + time + "ms");
        
    }
}