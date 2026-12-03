import java.util.*;

public class AntColonyAmbulance {
    static String[] names = {"Base", "Gandhi Bazaar", "Jayanagar",
                             "Lalbagh", "KR Road", "Hospital"};

    // road length in km between junctions, 0 = no direct road
    static double[][] d = {
        {0, 2.0, 3.5, 0, 0, 0},
        {2.0, 0, 1.5, 2.5, 3.0, 0},
        {3.5, 1.5, 0, 1.8, 0, 4.0},
        {0, 2.5, 1.8, 0, 1.2, 2.2},
        {0, 3.0, 0, 1.2, 0, 2.6},
        {0, 0, 4.0, 2.2, 2.6, 0}
    };
    static int n = 6, ants = 10, iters = 30, start = 0, goal = 5;
    static double alpha = 1, beta = 2, rho = 0.3, Q = 10;
    static double[][] tau = new double[n][n];   // pheromone on each road
    static Random r = new Random(42);

    // One ant walks from Base to Hospital, choosing roads by pheromone and distance
    static List<Integer> walk() {
        List<Integer> path = new ArrayList<>(List.of(start));
        boolean[] seen = new boolean[n];
        seen[start] = true;
        int cur = start;
        while (cur != goal) {
            double[] p = new double[n];
            double sum = 0;
            for (int j = 0; j < n; j++) {
                if (d[cur][j] > 0 && !seen[j]) {
                    p[j] = Math.pow(tau[cur][j], alpha) * Math.pow(1 / d[cur][j], beta);
                    sum += p[j];
                }
            }
            if (sum == 0) return null;          // dead end
            double x = r.nextDouble() * sum;    // roulette-wheel choice
            int next = -1;
            for (int j = 0; j < n; j++) {
                if (p[j] > 0) {
                    x -= p[j];
                    next = j;
                    if (x <= 0) break;
                }
            }
            path.add(next);
            seen[next] = true;
            cur = next;
        }
        return path;
    }

    static double length(List<Integer> p) {
        double s = 0;
        for (int i = 0; i + 1 < p.size(); i++) s += d[p.get(i)][p.get(i + 1)];
        return s;
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");
        System.out.println("ACO: fastest ambulance route from Base to Hospital");
        for (double[] row : tau) Arrays.fill(row, 1.0);
        List<Integer> best = null;
        double bestLen = Double.MAX_VALUE;

        for (int it = 1; it <= iters; it++) {
            List<List<Integer>> paths = new ArrayList<>();
            for (int k = 0; k < ants; k++) {
                List<Integer> p = walk();
                if (p != null) paths.add(p);
            }
            // evaporation
            for (double[] row : tau)
                for (int j = 0; j < n; j++) row[j] *= (1 - rho);
            // remember the best route found so far
            for (List<Integer> p : paths) {
                double L = length(p);
                if (L < bestLen) {
                    bestLen = L;
                    best = p;
                }
            }
            // elitist deposit on the best route
            for (int i = 0; i + 1 < best.size(); i++) {
                tau[best.get(i)][best.get(i + 1)] += Q / bestLen;
                tau[best.get(i + 1)][best.get(i)] += Q / bestLen;
            }
            if (it == 1 || it % 10 == 0)
                System.out.printf("Iteration %2d: best distance = %.1f km%n",
                                  it, bestLen);
        }

        StringBuilder sb = new StringBuilder();
        for (int c : best) sb.append(names[c]).append(c == goal ? "" : " -> ");
        System.out.println("Best route: " + sb);
        System.out.printf("Shortest distance: %.1f km%n", bestLen);
    }
}
