import java.util.Random;

public class CellularWifiRouter {
    // hostel floor 20 m x 12 m: centres of the rooms and the study hall (east side)
    static double[][] rooms = {{2, 2}, {6, 2}, {10, 2}, {14, 2}, {18, 2},
                               {14, 10}, {18, 10}, {17, 6}, {19, 6}};
    static int G = 4, iters = 40;      // 4 x 4 grid of cells = 16 candidate solutions
    static Random r = new Random(42);

    // average signal quality (%) over all rooms; the signal fades with distance
    static double coverage(double[] p) {
        double s = 0;
        for (double[] room : rooms) {
            double d = Math.hypot(p[0] - room[0], p[1] - room[1]);
            s += 100 / (1 + (d / 6) * (d / 6));
        }
        return s / rooms.length;
    }

    static double[] fittest(double[][][] cell, double[] best) {
        for (double[][] row : cell)
            for (double[] c : row)
                if (coverage(c) > coverage(best)) best = c.clone();
        return best;
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");
        System.out.println("Parallel Cellular Algorithm: "
                           + "Wi-Fi router position on a hostel floor");
        double[][][] cell = new double[G][G][2];
        for (int i = 0; i < G; i++) {
            for (int j = 0; j < G; j++) {
                cell[i][j][0] = r.nextDouble() * 20;
                cell[i][j][1] = r.nextDouble() * 12;
            }
        }
        double[] best = fittest(cell, cell[0][0].clone());
        System.out.printf("Initial best coverage   = %.2f %%%n", coverage(best));
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int it = 1; it <= iters; it++) {
            double[][][] next = new double[G][G][2];   // all cells update together
            for (int i = 0; i < G; i++) {
                for (int j = 0; j < G; j++) {
                    double[] me = cell[i][j], nb = me;
                    // best of the 4 neighbours (the grid wraps around)
                    for (int[] d : dirs) {
                        double[] o = cell[(i + d[0] + G) % G][(j + d[1] + G) % G];
                        if (coverage(o) > coverage(nb)) nb = o;
                    }
                    // move halfway towards it, with a small random step
                    double[] cand = new double[2];
                    double x = me[0] + 0.5 * (nb[0] - me[0]) + r.nextGaussian() * 0.3;
                    double y = me[1] + 0.5 * (nb[1] - me[1]) + r.nextGaussian() * 0.3;
                    cand[0] = Math.max(0, Math.min(20, x));
                    cand[1] = Math.max(0, Math.min(12, y));
                    // keep the new state only if it is better
                    next[i][j] = coverage(cand) > coverage(me) ? cand : me.clone();
                }
            }
            cell = next;
            best = fittest(cell, best);
            if (it == 1 || it % 10 == 0)
                System.out.printf("Iteration %2d: best coverage = %.2f %%%n",
                                  it, coverage(best));
        }
        System.out.printf("Place the router at (%.2f m, %.2f m)%n", best[0], best[1]);
        System.out.printf("Average signal quality: %.2f %%%n", coverage(best));
    }
}
