import java.util.*;

public class GeneticAlgorithmLipstick {
    static Random rand = new Random(42);
    static int[] target = {190, 65, 95};   // customer's preferred shade (R, G, B)
    static int popSize = 20;
    static int generations = 100;
    static double mutationRate = 0.1;

    // Fitness = 1 / (1 + distance to the target colour)
    static double fitness(int[] shade) {
        double sum = 0;
        for (int i = 0; i < 3; i++) {
            sum += Math.pow(shade[i] - target[i], 2);
        }
        return 1.0 / (1 + Math.sqrt(sum));
    }

    // Tournament selection: the fittest of three random shades
    static int[] select(int[][] population) {
        int[] best = population[rand.nextInt(popSize)];
        for (int i = 0; i < 2; i++) {
            int[] candidate = population[rand.nextInt(popSize)];
            if (fitness(candidate) > fitness(best)) {
                best = candidate;
            }
        }
        return best;
    }

    // One-point crossover on the three colour genes
    static int[] crossover(int[] p1, int[] p2) {
        int point = rand.nextInt(2) + 1;
        int[] child = new int[3];
        for (int i = 0; i < 3; i++) {
            child[i] = (i < point) ? p1[i] : p2[i];
        }
        return child;
    }

    // Mutation: nudge a gene by up to +/-10, kept inside 0-255
    static void mutate(int[] child) {
        for (int i = 0; i < 3; i++) {
            if (rand.nextDouble() < mutationRate) {
                child[i] = Math.max(0, Math.min(255, child[i] + rand.nextInt(21) - 10));
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Dolly Singh - 1BF24CS106");

        int[][] population = new int[popSize][3];
        for (int[] shade : population) {
            for (int i = 0; i < 3; i++) shade[i] = rand.nextInt(256);
        }

        int[] best = population[0];
        for (int g = 0; g < generations; g++) {
            for (int[] shade : population) {
                if (fitness(shade) > fitness(best)) best = shade.clone();
            }
            int[][] next = new int[popSize][];
            next[0] = best.clone();                   // keep the best shade (elitism)
            for (int i = 1; i < popSize; i++) {
                int[] child = crossover(select(population), select(population));
                mutate(child);
                next[i] = child;
            }
            population = next;
        }
        for (int[] shade : population) {
            if (fitness(shade) > fitness(best)) best = shade;
        }

        System.out.println("Optimal Lipstick Shade");
        System.out.println("Red     : " + best[0]);
        System.out.println("Green   : " + best[1]);
        System.out.println("Blue    : " + best[2]);
        System.out.printf("Fitness : %.5f%n", fitness(best));
    }
}
