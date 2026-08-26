package DuckCompany.world;

import java.util.Random;

public class TerrainGenerator {

    private final Random random = new Random ();



    //lets build the world generator, so for the version 0.1 we will use only grass and impassable terrain. we first build the impassable terrain and after the grass. We gave 10% chance of the building of a impassable cell the rest will be grass
    public void generate (World world) {
        for (int row = 0; row < world.getRows(); row++) {
            for (int column = 0; column < world.getColumns(); column++) {
                if (random.nextDouble() < 0.10) {

                    world.getCell(row,column).setType(CellType.IMPASSABLE);
                }
                else {
                    world.getCell(row,column).setType(CellType.GRASS);
                }
            }
        }

    }


}
