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

        // Ajout des trésors 
        ChestModel chest1 = new ChestModel(3.0, 3.0, 0.0,Orientation.EAST,new ChestClosedState());
        ChestModel chest2 = new ChestModel(5.0, 2.0, 0.0,Orientation.NORTH,new ChestOpenState());
        ChestModel chest3 = new ChestModel(6.0, 2.0, 0.0,Orientation.NORTH,new ChestOpenState());
        ChestModel chest4 = new ChestModel(3.0, 8.0, 0.0,Orientation.SOUTH,new ChestClosedState());
        ChestModel chest5 = new ChestModel(3.0, 6.0, 0.0,Orientation.NORTH,new ChestOpenState());
        ChestModel chest6 = new ChestModel(2.0, 7.0, 0.0,Orientation.EAST,new ChestClosedState());
        
        chests.add(chest1);
        chests.add(chest2);
        chests.add(chest3);
        chests.add(chest4);
        chests.add(chest5);
        chests.add(chest6);

        chests.forEach(world::addChest);

        //Ajout des murs 

        for (int i = 2; i < 10; i++) {
            boolean isDoor = i == 9; 
            world.addWall(new Wall(
                2, i, Wall.Side.WEST, Wall.Type.STONE, true
            ));
            world.addWall(new Wall(
                i, 9, Wall.Side.NORTH, isDoor? Wall.Type.DOOR : Wall.Type.STONE, !isDoor
            ));
        }

       
    


        crusader = new CrusaderModel(10.0, 1.0, 0.0, world);

        spiders.add(new SpiderModel(5.0, 3.0, 0.0, Orientation.NORTH_EAST, false, world));
        spiders.add(new SpiderModel(8.0, 7.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(3.0, 8.0, 0.0, Orientation.SOUTH_WEST, true, world));

         // Mur horizontal avec deux portes aux positions x=4 et x=9.
        for (double x = 2; x < 10; x++) {
            boolean isDoor = x == 5 || x == 8;

            world.addWall(new Wall(
                x,
                4,
                Wall.Side.NORTH,
                isDoor ? Wall.Type.DOOR : Wall.Type.STONE,
                !isDoor
            ));
        }

        // Mur séparant les deux zones.
        for (int y = 2; y <= 9; y++) {
            boolean isDoor = y == 7;
            world.addWall(new Wall(
                7, 
                y, 
                Wall.Side.WEST, 
                isDoor ? Wall.Type.DOOR : Wall.Type.STONE, 
                !isDoor
            ));
        }

        // Obstacle non-mur (table cassée affichée par GameView)
        world.block(5, 1);

    
        view = new GameView(chests, world.getWalls());
        chests.forEach(c -> c.addObserver(view));
        spiders.forEach(s -> {
            s.addObserver(view);
            s.notifyCreated();
        });

        new GameController(crusader, chests, view);
        new SpiderController(spiders, crusader);
    }
}
