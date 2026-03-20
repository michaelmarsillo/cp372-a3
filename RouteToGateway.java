import java.util.*;

public class RouteToGateway {

    static final long INF = Long.MAX_VALUE / 2;

    // Standard Dijkstra, but gateways can't be used as intermediate hops (only destinations).
    // Tracks all predecessors so we can handle ties for the bonus.
    static long[] dijkstra(long[][] adj, int src, int n,
                            Set<Integer> gatewaySet, List<List<Integer>> pred) {
        long[] dist = new long[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        for (List<Integer> p : pred) p.clear();

        PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
        pq.offer(new long[]{0, src});
        boolean[] settled = new boolean[n];

        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            long d = top[0];
            int u = (int) top[1];
            if (settled[u]) continue;
            settled[u] = true;

            // don't route through gateways, they're exit points only
            if (gatewaySet.contains(u) && u != src) continue;

            for (int v = 0; v < n; v++) {
                if (v == u) continue;         // skip diagonal (self)
                if (adj[u][v] <= 0) continue; // -1 = no edge, 0 = diagonal
                long nd = d + adj[u][v];
                if (nd < dist[v]) {
                    dist[v] = nd;
                    pred.get(v).clear();
                    pred.get(v).add(u);
                    pq.offer(new long[]{nd, v});
                } else if (nd == dist[v]) {
                    if (!pred.get(v).contains(u)) pred.get(v).add(u);
                }
            }
        }
        return dist;
    }

    // flip all edge directions
    static long[][] transpose(long[][] adj, int n) {
        long[][] t = new long[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                t[j][i] = adj[i][j];
        return t;
    }

    // traces back through the predecessor tree from dest to src,
    // collecting the first node(s) after src on each shortest path
    static Set<Integer> nextHops(int src, int dest, List<List<Integer>> pred, int n) {
        Set<Integer> result = new TreeSet<>();
        boolean[] visited = new boolean[n];
        dfs(dest, src, pred, visited, result, -1);
        return result;
    }

    static boolean dfs(int cur, int target, List<List<Integer>> pred,
                        boolean[] visited, Set<Integer> result, int child) {
        if (cur == target) {
            if (child != -1) result.add(child);
            return true;
        }
        if (visited[cur] || pred.get(cur).isEmpty()) return false;
        visited[cur] = true;
        boolean found = false;
        for (int p : pred.get(cur)) {
            if (dfs(p, target, pred, visited, result, cur)) found = true;
        }
        visited[cur] = false;
        return found;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();

        long[][] adj = new long[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                adj[i][j] = sc.nextLong();

        sc.nextLine(); // consume rest of last matrix line
        String gwLine = sc.nextLine().trim();
        String[] gwTokens = gwLine.split("\\s+");

        Set<Integer> gatewaySet = new LinkedHashSet<>();
        List<Integer> gateways = new ArrayList<>();
        for (String t : gwTokens) {
            int g = Integer.parseInt(t) - 1; // convert to 0-indexed
            gatewaySet.add(g);
            gateways.add(g);
        }
        Collections.sort(gateways);

        int sa = sc.nextInt() - 1; // convert to 0-indexed

        // The idea: split each path into two legs: src -> SA, then SA -> gw.
        // Total cost = cost(src -> SA) + cost(SA -> gw).
        //
        // Run A on the original graph from SA gives cost(SA -> gw).
        // Run B on the transposed graph from SA gives cost(src -> SA) for all src,
        // and predB[src] tells us the next hop from src toward SA in the original graph
        // (since reversing the edge direction flips predecessor/successor).

        long[][] adjT = transpose(adj, n);

        List<List<Integer>> predA = new ArrayList<>();
        List<List<Integer>> predB = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            predA.add(new ArrayList<>());
            predB.add(new ArrayList<>());
        }

        long[] distA = dijkstra(adj,  sa, n, gatewaySet, predA); // SA -> all nodes
        long[] distB = dijkstra(adjT, sa, n, gatewaySet, predB); // all nodes -> SA

        StringBuilder sb = new StringBuilder();

        for (int src = 0; src < n; src++) {
            if (gatewaySet.contains(src)) continue; // gateways don't need forwarding tables

            sb.append("Forwarding Table for ").append(src + 1).append("\n");
            sb.append("To Cost Next Hop\n");

            for (int gw : gateways) {
                long costToSA = distB[src]; // src -> SA
                long costToGW = distA[gw];  // SA -> gw

                if (costToSA == INF || costToGW == INF) {
                    sb.append(gw + 1).append(" -1 -1\n");
                    continue;
                }

                long totalCost = costToSA + costToGW;

                Set<Integer> nhSet;
                if (src == sa) {
                    // SA goes straight toward the gateway
                    nhSet = nextHops(sa, gw, predA, n);
                } else {
                    // predB[src] = predecessor of src in the transpose tree
                    // = the node src should forward to in the original graph toward SA
                    nhSet = new TreeSet<>(predB.get(src));
                }

                if (nhSet.isEmpty()) {
                    sb.append(gw + 1).append(" -1 -1\n");
                } else {
                    StringBuilder nhSB = new StringBuilder();
                    boolean first = true;
                    for (int nh : nhSet) {
                        if (!first) nhSB.append(",");
                        nhSB.append(nh + 1); // back to 1-indexed
                        first = false;
                    }
                    sb.append(gw + 1).append(" ").append(totalCost).append(" ").append(nhSB).append("\n");
                }
            }
        }

        System.out.print(sb);
    }
}
