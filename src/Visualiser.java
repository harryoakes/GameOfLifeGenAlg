public class Visualiser {

    public static void visualise(Chromosome chromosome, int steps) {
        World world = new World(chromosome.getGenes().length * 3, chromosome.getGenes()[0].length * 3);
        world.initialiseWorld(chromosome.getGenes());
        for (int i = 0; i < steps; i++) {
            world.timeStep();
            world.printWorld();
        }
    }
}
