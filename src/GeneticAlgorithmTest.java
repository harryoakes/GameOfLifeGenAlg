import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GeneticAlgorithmTest {

    @Test
    public void testEvaluateFitnessSimple() {
        GeneticAlgorithm ga = new GeneticAlgorithm(10, 5, 5);
        Chromosome c = new Chromosome(new boolean[5][5]);
        ga.runSequential(1, 10); // Ensure fitness is calculated
        assertNotNull(c.getFitness(), "Fitness should not be null after evaluation");
    }

    @Test
    public void testSelectionTournament() {
        GeneticAlgorithm ga = new GeneticAlgorithm(10, 5, 5);
        Chromosome[] selected = ga.selectionTournament(3, 5);
        assertEquals(5, selected.length, "Selection should return the correct number of winners");
    }

    @Test
    public void testCrossover() {
        GeneticAlgorithm ga = new GeneticAlgorithm(10, 5, 5);
        Chromosome parent1 = new Chromosome(new boolean[5][5]);
        Chromosome parent2 = new Chromosome(new boolean[5][5]);
        Chromosome offspring = ga.crossover(parent1, parent2);
        assertNotNull(offspring, "Offspring should not be null");
    }

    @Test
    public void testMutate() {
        GeneticAlgorithm ga = new GeneticAlgorithm(10, 5, 5);
        Chromosome chromosome = new Chromosome(new boolean[5][5]);
        ga.mutate(chromosome, 0.5);
        assertNotNull(chromosome.getGenes(), "Genes should not be null after mutation");
    }

    @Test
    public void testRunSequentialAndParallelPerformance() {
        GeneticAlgorithm ga = new GeneticAlgorithm(100, 5, 5);

        // Measure sequential execution time
        long startSequential = System.nanoTime();
        ga.runSequential(50, 100);
        long endSequential = System.nanoTime();
        long sequentialTime = endSequential - startSequential;

        // Measure parallel execution time
        long startParallel = System.nanoTime();
        ga.runParallel(50, 100);
        long endParallel = System.nanoTime();
        long parallelTime = endParallel - startParallel;

        System.out.println("Sequential Execution Time: " + sequentialTime / 1e6 + " ms");
        System.out.println("Parallel Execution Time: " + parallelTime / 1e6 + " ms");

        assertTrue(parallelTime < sequentialTime, "Parallel processing should be faster than sequential processing");
    }
}