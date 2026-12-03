import java.util.*;

public class ParticleSwarmTSP {
    static int n;
    static final int PARTICLES = 30;
    static final int ITERATIONS = 500;
    static final double W = 0.7, C1 = 1.5, C2 = 1.5;

    static double[][] distance;
    static double[][] position = new double[PARTICLES][20];
    static double[][] velocity = new double[PARTICLES][20];
    static double[][] pbest = new double[PARTICLES][20];
    static double[] gbest = new double[20];
    static double[] pbestCost = new double[PARTICLES];
    static double gbestCost = Double.MAX_VALUE;
    static Random random = new Random(7);

    // Each particle is a list of random keys; sorting the keys gives the city order
    static int[] decode(double[] pos) {
        Integer[] cities = new Integer[n];
        for (int i = 0; i < n; i++) cities[i] = i;
        Arrays.sort(cities, (a, b) -> Double.compare(pos[a], pos[b]));
        int[] route = new int[n];
        for (int i = 0; i < n; i++) route[i] = cities[i];
        return route;
    }

    static double fitness(double[] pos) {
        int[] route = decode(pos);
        double total = 0;
        for (int i = 0; i < n - 1; i++) total += distance[route[i]][route[i + 1]];
        total += distance[route[n - 1]][route[0]];
        return total;
    }

    static void initialize() {
        for (int i = 0; i < PARTICLES; i++) {
            for (int j = 0; j < n; j++) {
                position[i][j] = random.nextDouble();
                velocity[i][j] = (random.nextDouble() - 0.5) * 0.2;
                pbest[i][j] = position[i][j];
            }
            pbestCost[i] = fitness(position[i]);
            if (pbestCost[i] < gbestCost) {
                gbestCost = pbestCost[i];
                for (int j = 0; j < n; j++) gbest[j] = position[i][j];
            }
        }
    }

    static void pso() {
        for (int iter = 0; iter < ITERATIONS; iter++) {
            for (int i = 0; i < PARTICLES; i++) {
                for (int j = 0; j < n; j++) {
                    double r1 = random.nextDouble();
                    double r2 = random.nextDouble();
                    velocity[i][j] = W * velocity[i][j]
                            + C1 * r1 * (pbest[i][j] - position[i][j])
                            + C2 * r2 * (gbest[j] - position[i][j]);
                    velocity[i][j] = Math.max(-0.2, Math.min(0.2, velocity[i][j]));
                    position[i][j] += velocity[i][j];
                }
                double cost = fitness(position[i]);
                if (cost < pbestCost[i]) {
                    pbestCost[i] = cost;
                    for (int j = 0; j < n; j++) pbest[i][j] = position[i][j];
                }
                if (cost < gbestCost) {
                    gbestCost = cost;
                    for (int j = 0; j < n; j++) gbest[j] = position[i][j];
                }
            }
        }
    }

    static void display() {
        int[] route = decode(gbest);
        System.out.print("\nBest Route: ");
        for (int i = 0; i < n; i++) System.out.print((route[i] + 1) + " -> ");
        System.out.println(route[0] + 1);
        System.out.printf("Minimum Distance: %.2f%n", gbestCost);
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of cities (2-20): ");
        n = sc.nextInt();
        if (n < 2 || n > 20) {
            System.out.println("Invalid number of cities!");
            sc.close();
            return;
        }
        double[] x = new double[n];
        double[] y = new double[n];
        System.out.println("Enter city coordinates (x y):");
        for (int i = 0; i < n; i++) {
            System.out.print("City " + (i + 1) + ": ");
            x[i] = sc.nextDouble();
            y[i] = sc.nextDouble();
        }
        distance = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                double dx = x[i] - x[j], dy = y[i] - y[j];
                distance[i][j] = Math.sqrt(dx * dx + dy * dy);
            }
        initialize();
        pso();
        display();
        sc.close();
    }
}
