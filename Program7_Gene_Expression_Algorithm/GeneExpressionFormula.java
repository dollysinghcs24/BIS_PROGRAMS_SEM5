import java.util.*;

public class GeneExpressionFormula {
    // thermometer readings: Celsius and the matching Fahrenheit
    static double[] C = {-10, 0, 10, 25, 37, 100};
    static double[] F = {14, 32, 50, 77, 98.6, 212};
    static int popSize = 40, genes = 7, generations = 200;
    static double crossRate = 0.8, mutRate = 0.15;
    static Random r = new Random(42);

    // Gene expression: 7 digits (genotype) -> formula F = a*C (+|-) b (phenotype)
    // a = d0.d1d2, b = d3d4.d5, sign = d6 (even: +, odd: -)
    static double a(int[] g) {
        return g[0] + g[1] / 10.0 + g[2] / 100.0;
    }

    static double b(int[] g) {
        double value = g[3] * 10 + g[4] + g[5] / 10.0;
        return g[6] % 2 == 0 ? value : -value;
    }

    static String express(int[] g) {
        String sign = b(g) >= 0 ? "+" : "-";
        return String.format("F = %.2f*C %s %.1f", a(g), sign, Math.abs(b(g)));
    }

    // fitness = 1 / (1 + mean squared error); 1.0 means a perfect formula
    static double fitness(int[] g) {
        double err = 0;
        for (int i = 0; i < C.length; i++) {
            double e = a(g) * C[i] + b(g) - F[i];
            err += e * e;
        }
        return 1 / (1 + err / C.length);
    }

    static int[] tournament(int[][] pop) {
        int[] x = pop[r.nextInt(popSize)];
        int[] y = pop[r.nextInt(popSize)];
        return fitness(x) > fitness(y) ? x : y;
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");
        System.out.println("Gene Expression Algorithm: "
                           + "discover the Celsius to Fahrenheit formula");
        int[][] pop = new int[popSize][genes];
        for (int[] g : pop)
            for (int k = 0; k < genes; k++) g[k] = r.nextInt(10);
        int[] best = pop[0].clone();

        for (int gen = 1; gen <= generations; gen++) {
            for (int[] g : pop) if (fitness(g) > fitness(best)) best = g.clone();
            int[][] next = new int[popSize][];
            next[0] = best.clone();       // elitism: keep the best chromosome
            for (int i = 1; i < popSize; i++) {
                int[] p1 = tournament(pop);
                int[] p2 = tournament(pop);
                int[] child = p1.clone();
                if (r.nextDouble() < crossRate) {    // one-point crossover
                    int cut = 1 + r.nextInt(genes - 1);
                    for (int k = cut; k < genes; k++) child[k] = p2[k];
                }
                for (int k = 0; k < genes; k++)      // mutation: replace a digit
                    if (r.nextDouble() < mutRate) child[k] = r.nextInt(10);
                next[i] = child;
            }
            pop = next;
            if (gen == 1 || gen % 40 == 0)
                System.out.printf("Generation %3d: %-22s fitness = %.4f%n",
                                  gen, express(best), fitness(best));
        }
        System.out.println("Best chromosome : " + Arrays.toString(best));
        System.out.println("Expressed as    : " + express(best));
        System.out.printf("Check: 37 C -> %.1f F (expected 98.6 F)%n",
                          a(best) * 37 + b(best));
    }
}
