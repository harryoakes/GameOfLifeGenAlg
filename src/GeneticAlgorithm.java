import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class GeneticAlgorithm {
    private Population population;

    public GeneticAlgorithm(int populationSize, int chromosomeWidth, int chromosomeHeight) {
        population = new Population(populationSize, chromosomeWidth, chromosomeHeight);
    }

    public Chromosome runParallel(int iterations, int steps) {
        for (int i = 0; i < iterations; i++) {
            ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
            for (Chromosome c : population.getChromosomes()) {
                executor.submit(() -> evaluateFitnessSimple(c, steps));
            }
            executor.shutdown();
            try {
                executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            Chromosome[] selected = selectionTournament(5, population.getChromosomes().length / 2);
            Chromosome[] newGeneration = new Chromosome[population.getChromosomes().length];
            for (int j = 0; j < newGeneration.length; j++) {
                Chromosome parent1 = selected[(int) (Math.random() * selected.length)];
                Chromosome parent2 = selected[(int) (Math.random() * selected.length)];
                Chromosome offspring = crossover(parent1, parent2);
                mutate(offspring, 0.01);
                newGeneration[j] = offspring;
            }
            population = new Population(newGeneration);
        }

        Chromosome best = population.getChromosomes()[0];
        for (Chromosome c : population.getChromosomes()) {
            if (c.getFitness() > best.getFitness()) {
                best = c;
            }
        }
        return best;
    }

    public Chromosome runSequential(int iterations, int steps) {
        for (int i = 0; i < iterations; i++) {
            for (Chromosome c : population.getChromosomes()) {
                evaluateFitnessSimple(c, steps);
            }
            Chromosome[] selected = selectionTournament(5, population.getChromosomes().length / 2);
            Chromosome[] newGeneration = new Chromosome[population.getChromosomes().length];
            for (int j = 0; j < newGeneration.length; j++) {
                Chromosome parent1 = selected[(int) (Math.random() * selected.length)];
                Chromosome parent2 = selected[(int) (Math.random() * selected.length)];
                Chromosome offspring = crossover(parent1, parent2);
                mutate(offspring, 0.01);
                newGeneration[j] = offspring;
            }
            population = new Population(newGeneration);
        }

        Chromosome best = population.getChromosomes()[0];
        for (Chromosome c : population.getChromosomes()) {
            if (c.getFitness() > best.getFitness()) {
                best = c;
            }
        }
        return best;
    }

    /**
     * Evalutates the fitness of a chromomsome by simulating the chromosome in a world and seeing how far it strays from
     * its initial number of alive cells. Uses the fitness to set the fitness of the chromosome
     * @param c The chromosome to evaluate/set the fitness of
     * @param steps The number of steps to simulate the world for
     */
    private void evaluateFitnessSimple(Chromosome c, int steps) {
        World world = new World(50, 50);
        world.initialiseWorld(c.getGenes());
        int[] numAlive = new int[steps + 1];
        numAlive[0] = world.countAliveCells();
        for (int i = 1; i < steps + 1; i++) {
            world.timeStep();
            numAlive[i] = world.countAliveCells();
        }
        HashMap<Integer, Integer> frequencyMap = new HashMap<>();
        double sum = 0;
        int mode  = numAlive[0];
        int maxFrequency = 0;
        for (int num : numAlive) {
            sum += num;
            frequencyMap.put(num, frequencyMap.getOrDefault(num, 0) + 1);

            if (frequencyMap.get(num) > maxFrequency) {
                maxFrequency = frequencyMap.get(num);
                mode = num;
            }
        }
        double meanAverageAlive = sum/numAlive.length;
        double fitness = (Math.pow(meanAverageAlive - numAlive[0], 2) + Math.pow(mode - numAlive[0], 2)) / 2;
        c.setFitness(fitness);
    }

    /**
     * Selects the best chromosomes from the population using tournament selection
     * @param tournamentSize The number of chromosomes that compete in each tournament
     * @param numWinners The number of winners returned from the overall tournament
     * @return An array of the best chromosomes from the population
     */
    private Chromosome[] selectionTournament(int tournamentSize, int numWinners) {
        Chromosome[] winners = new Chromosome[numWinners];
        for (int i = 0; i < numWinners; i++) {
            Chromosome[] tournament = new Chromosome[tournamentSize];
            for (int j = 0; j < tournamentSize; j++) {
                int randomIndex = (int) (Math.random() * population.getChromosomes().length);
                tournament[j] = population.getChromosomes()[randomIndex];
            }
            Chromosome best = tournament[0];
            for (int j = 1; j < tournamentSize; j++) {
                if (tournament[j].getFitness() > best.getFitness()) {
                    best = tournament[j];
                }
            }
            winners[i] = best;
        }
        return winners;
    }

    /**
     * Crosses over two chromosomes to create a new chromosome using single point crossover
     * @param parent1 The first parent chromosome
     * @param parent2 The second parent chromosome
     * @return A new chromosome created from the crossover of the two parents
     */
    private Chromosome crossover(Chromosome parent1, Chromosome parent2) {
        boolean[][] genes1 = parent1.getGenes();
        boolean[][] genes2 = parent2.getGenes();
        boolean[][] newGenes = new boolean[genes1.length][genes1[0].length];
        int midpoint = genes1.length / 2;

        for (int i = 0; i < midpoint; i++) {
            System.arraycopy(genes1[i], 0, newGenes[i], 0, genes1[i].length);
        }
        for (int i = midpoint; i < genes2.length; i++) {
            System.arraycopy(genes2[i], 0, newGenes[i], 0, genes2[i].length);
        }

        return new Chromosome(newGenes);
    }

    private void mutate(Chromosome chromosome, double mutationRate) {
        boolean[][] genes = chromosome.getGenes();
        for (int i = 0; i < genes.length; i++) {
            for (int j = 0; j < genes[i].length; j++) {
                if (Math.random() < mutationRate) {
                    genes[i][j] = !genes[i][j];
                }
            }
        }
    }
}
