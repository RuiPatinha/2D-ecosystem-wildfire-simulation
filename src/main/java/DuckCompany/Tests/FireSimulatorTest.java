package DuckCompany.Fire;

import DuckCompany.Environment.Weather;
import DuckCompany.Environment.Wind;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import DuckCompany.World.World;

public class FireSimulatorTest {

    public static void main(String[] args) {

        World world = new World(7, 6);

        Cell[][] grid = world.getGrid();

        // Create a simple test map
        for (int x = 0; x < 7; x++) {
            for (int y = 0; y < 6; y++) {
                grid[x][y].setType(CellType.GRASS);
            }
        }

        // Put the fire in the center
        grid[3][3].setType(CellType.STRONG_FIRE);

        Weather weather = new Weather(Wind.EAST);

        System.out.println("INITIAL:");
        printGrid(grid);

        for (int i = 1; i <= 5; i++) {

            FireSimulator.updateFire(grid, weather);

            System.out.println();
            System.out.println("TICK " + i + ":");
            printGrid(grid);
        }
    }

    private static void printGrid(Cell[][] grid) {

        for (int y = 0; y < grid[0].length; y++) {

            for (int x = 0; x < grid.length; x++) {

                CellType type = grid[x][y].getType();

                switch (type) {

                    case GRASS:
                        System.out.print("🟩 ");
                        break;

                    case TREE:
                        System.out.print("🌳 ");
                        break;

                    case STRONG_FIRE:
                        System.out.print("🟥 ");
                        break;

                    case MEDIUM_FIRE:
                        System.out.print("🟧 ");
                        break;

                    case WEAK_FIRE:
                        System.out.print("🟨 ");
                        break;

                    case BURNED:
                        System.out.print("⬛ ");
                        break;

                    case IMPASSABLE:
                        System.out.print("🟫 ");
                        break;

                    case DIRT:
                        System.out.print("🟫 ");
                        break;
                }
            }

            System.out.println();
        }
    }
}