package game;

import controller.GameController;
import controller.SpiderController;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import model.ChestModel;
import model.CrusaderModel;
import model.SpiderModel;
import model.Wall;
import model.World;
import state.ChestClosedState;
import state.ChestOpenState;
import view.GameView;

public class Game {

    private final World world = new World(12, 12);
    private final List<ChestModel> chests = new ArrayList<>();
    private final List<SpiderModel> spiders = new ArrayList<>();
    private final CrusaderModel crusader;
    private final GameView view;

    public Game() {
        // Murs de bordure (gauche x=0, fond y=11)
        for (int i = 0; i < 12; i++) {
            world.addWall(new Wall(0, i, Wall.Side.WEST, Wall.Type.STONE, true));
            world.addWall(new Wall(i, 11, Wall.Side.NORTH, Wall.Type.STONE, true));
        }

        // Coffres à ouvrir pour gagner
        chests.add(new ChestModel(3.0, 5.0, 0.0, Orientation.EAST, new ChestClosedState()));
        chests.add(new ChestModel(6.0, 9.0, 0.0, Orientation.SOUTH, new ChestClosedState()));
        chests.add(new ChestModel(9.0, 5.0, 0.0, Orientation.WEST, new ChestClosedState()));
        chests.forEach(world::addChest);

        crusader = new CrusaderModel(10.0, 1.0, 0.0, world);

        spiders.add(new SpiderModel(5.0, 3.0, 0.0, Orientation.NORTH_EAST, false, world));
        spiders.add(new SpiderModel(8.0, 7.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(4.0, 8.0, 0.0, Orientation.SOUTH_WEST, true, world));

         // Mur horizontal avec deux portes aux positions x=5 et x=8.
        for (double x = 2; x < 10; x++) {
            boolean isDoor = x == 5 || x == 8;

            world.addWall(new Wall(
                x,
                2,
                Wall.Side.NORTH,
                isDoor ? Wall.Type.DOOR : Wall.Type.STONE,
                !isDoor
            ));
        }

        // Mur séparant les deux zones (x=7, y=0..2)
        for (int y = 0; y <= 2; y++) {
            world.addWall(new Wall(7, y, Wall.Side.WEST, Wall.Type.STONE, true));
        }

        view = new GameView(chests, world.getWalls());
        chests.forEach(c -> c.addObserver(view));
        world.addObserver(view);
        spiders.forEach(s -> {
            s.addObserver(view);
            s.notifyCreated();
        });

        new GameController(crusader, chests, view);
        new SpiderController(spiders, crusader);
    }
}






