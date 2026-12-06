package game;

import controller.GameController;
import controller.SpiderController;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import model.ChestModel;
import model.CrusaderModel;
import model.SpiderModel;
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
        for (int i = 0; i < 12; i++) {
            world.addWall(0, i);   // mur gauche
            world.addWall(i, 11);  // mur fond
            if (i != 4 && i != 9) {
                world.addWall(i, 2); // mur horizontal sauf portes (4, 2) et (9, 2)
            }
        }
        world.addWall(7, 0); // mur intérieur vertical
        world.addWall(7, 1);
        world.addWall(5, 1); // table cassée

        // Ajout des trésors
        ChestModel chest1 = new ChestModel(1.0, 1.0, 0.0, Orientation.EAST, new ChestClosedState());
        ChestModel chest2 = new ChestModel(2.0, 0.0, 0.0, Orientation.NORTH, new ChestOpenState());
        ChestModel chest3 = new ChestModel(3.0, 0.0, 0.0, Orientation.NORTH, new ChestOpenState());

        chests.add(chest1);
        chests.add(chest2);
        chests.add(chest3);
        chests.forEach(world::addChest);

        crusader = new CrusaderModel(10.0, 1.0, 0.0, world);

        spiders.add(new SpiderModel(2.0, 4.0, 0.0, Orientation.NORTH_EAST, false, world));
        spiders.add(new SpiderModel(8.0, 3.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(8.0, 3.0, 0.0, Orientation.SOUTH_WEST, true, world));

        view = new GameView(chests);
        chests.forEach(c -> c.addObserver(view));
        spiders.forEach(s -> {
            s.addObserver(view);
            s.notifyCreated();
        });

        new GameController(crusader, chests, view);
        new SpiderController(spiders, crusader);
    }
}
