import java.util.Random;

public class GreyWolfEVStation {
    // residential areas (x, y in km) and the number of EVs in each
    static String[] area = {"Basavanagudi", "Jayanagar", "JP Nagar",
                            "Banashankari", "Hanumanthanagar", "Girinagar"};
    static double[][] pos = {{2, 6}, {5, 4}, {6, 1}, {2, 2}, {1, 4}, {0, 1}};
    static int[] evs = {40, 55, 30, 45, 20, 25};
    static int wolves = 12, iters = 60;
    static Random r = new Random(42);

    static double dist(double[] s, int i) {
        return Math.hypot(s[0] - pos[i][0], s[1] - pos[i][1]);
    }

    // total EV-km: every EV drives from its area to the station
    static double cost(double[] s) {
        double total = 0;
        for (int i = 0; i < pos.length; i++) total += evs[i] * dist(s, i);
        return total;
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");
        System.out.println("Grey Wolf Optimizer: "
                           + "location of a new EV charging station");
        double[][] w = new double[wolves][2];
        for (double[] x : w) {
            x[0] = r.nextDouble() * 6;
            x[1] = r.nextDouble() * 6;
        }
        double[] alpha = null, beta = null, delta = null;

        for (int it = 0; it < iters; it++) {
            // rank the pack: alpha, beta, delta = the three best wolves
            for (double[] x : w) {
                double c = cost(x);
                if (alpha == null || c < cost(alpha)) {
                    delta = beta;
                    beta = alpha;
                    alpha = x.clone();
                } else if (beta == null || c < cost(beta)) {
                    delta = beta;
                    beta = x.clone();
                } else if (delta == null || c < cost(delta)) {
                    delta = x.clone();
                }
            }
            double a = 2 - 2.0 * it / iters;    // a decreases linearly from 2 to 0
            for (double[] x : w) {
                for (int d = 0; d < 2; d++) {
                    double sum = 0;
                    for (double[] lead : new double[][]{alpha, beta, delta}) {
                        double A = 2 * a * r.nextDouble() - a;
                        double C = 2 * r.nextDouble();
                        double D = Math.abs(C * lead[d] - x[d]);
                        sum += lead[d] - A * D;     // X1, X2, X3
                    }
                    // X = (X1 + X2 + X3) / 3, kept inside the 6 km x 6 km map
                    x[d] = Math.max(0, Math.min(6, sum / 3));
                }
            }
            if (it == 0 || (it + 1) % 15 == 0)
                System.out.printf("Iteration %2d: total distance = %.2f EV-km%n",
                                  it + 1, cost(alpha));
        }

        System.out.printf("Best station location: (%.2f km, %.2f km)%n",
                          alpha[0], alpha[1]);
        for (int i = 0; i < pos.length; i++)
            System.out.printf("  %-16s %.2f km away%n", area[i], dist(alpha, i));
        System.out.printf("Total distance for all %d EVs: %.2f EV-km%n",
                          215, cost(alpha));
    }
}
