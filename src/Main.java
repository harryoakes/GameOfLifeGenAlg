public class Main {

    public static void main(String[] args) {
        GeneticAlgorithm ga = new GeneticAlgorithm(100, 5, 5);
        long startParallel = System.nanoTime();
        Chromosome bestParallel = ga.runParallel(100, 200);
        long endParallel = System.nanoTime();
        System.out.println("Execution Time: " + (endParallel - startParallel) / 1e6 + " ms");

        System.out.println("Best Chromosome: " + bestParallel);
    }
}
