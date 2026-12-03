import java.util.Random;

public class CuckooSolarPanel {
    // energy (kWh per m2 per day) collected by a rooftop panel in Bengaluru
    // (latitude about 13 deg N)
    static double energy(double tilt, double azimuth) {
        double t = Math.toRadians(tilt - 13);
        double a = Math.toRadians(azimuth - 180);
        return 5.6 * Math.cos(t) * (0.75 + 0.25 * Math.cos(a));
    }

    static double[] lo = {0, 90};     // tilt 0 deg, azimuth 90 deg (east)
    static double[] hi = {90, 270};   // tilt 90 deg, azimuth 270 deg (west)
    static int nests = 15, iters = 100;
    static double pa = 0.25, alpha = 1.0;
    static double sigma = 0.6966;     // Mantegna sigma for Levy exponent 1.5
    static Random r = new Random(42);

    static double clamp(double v, int k) {
        return Math.max(lo[k], Math.min(hi[k], v));
    }

    static double levy() {
        return r.nextGaussian() * sigma / Math.pow(Math.abs(r.nextGaussian()), 1 / 1.5);
    }

    static double fit(double[] x) {
        return energy(x[0], x[1]);
    }

    static void randomNest(double[] x) {
        for (int k = 0; k < 2; k++) x[k] = lo[k] + r.nextDouble() * (hi[k] - lo[k]);
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");
        System.out.println("Cuckoo Search: "
                           + "best tilt and direction for a rooftop solar panel");
        double[][] nest = new double[nests][2];
        for (double[] x : nest) randomNest(x);
        double[] best = nest[0].clone();
        for (double[] x : nest) if (fit(x) > fit(best)) best = x.clone();

        for (int it = 1; it <= iters; it++) {
            // each cuckoo lays a new egg by a Levy flight
            for (int i = 0; i < nests; i++) {
                double[] egg = new double[2];
                for (int k = 0; k < 2; k++) {
                    double step = alpha * levy() * (nest[i][k] - best[k]) * 0.1;
                    egg[k] = clamp(nest[i][k] + step + levy(), k);
                }
                int j = r.nextInt(nests);          // compare with a random nest
                if (fit(egg) > fit(nest[j])) nest[j] = egg;
            }
            // host birds find a fraction pa of the eggs and build new nests
            for (int i = 0; i < nests; i++) {
                if (r.nextDouble() < pa && fit(nest[i]) < fit(best))
                    randomNest(nest[i]);
            }
            for (double[] x : nest) if (fit(x) > fit(best)) best = x.clone();
            if (it == 1 || it % 25 == 0)
                System.out.printf("Iteration %3d: energy = %.4f kWh/m2/day%n",
                                  it, fit(best));
        }
        System.out.printf("Best tilt angle : %.1f deg%n", best[0]);
        System.out.printf("Best azimuth    : %.1f deg (180 = facing south)%n", best[1]);
        System.out.printf("Energy collected: %.4f kWh/m2/day%n", fit(best));
    }
}
