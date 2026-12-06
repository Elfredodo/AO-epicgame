package game; 

import controller.GameController;
import controller.SpiderController;
import model.CrusaderModel;
import model.SpiderModel;
import model.Wall;
import model.ChestModel;
import model.World ;  
import state.ChestOpenState;
import state.ChestClosedState;
import view.GameView;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.List;
import java.util.ArrayList;


public class Game {

    private final World world = new World();
    private final List<ChestModel> chests = new ArrayList<>();
    private final List<SpiderModel> spiders = new ArrayList<>();
    private final CrusaderModel crusader;
    private final GameView view;

    public Game() {

        // Ajout des trésors 
        ChestModel chest1 = new ChestModel(1.0, 1.0, 0.0,Orientation.EAST,new ChestClosedState());
        ChestModel chest2 = new ChestModel(2.0, 0.0, 0.0,Orientation.NORTH,new ChestOpenState());
        ChestModel chest3 = new ChestModel(3.0, 0.0, 0.0,Orientation.NORTH,new ChestOpenState());
        
        chests.add(chest1);
        chests.add(chest2);
        chests.add(chest3);

        chests.forEach(world::addChest);

        //Ajout des murs 

        for (int i = 0; i < 12; i++) {
            world.addWall(new Wall(
                0, i, Wall.Side.WEST, Wall.Type.STONE, true
            ));
            world.addWall(new Wall(
                i, 11, Wall.Side.NORTH, Wall.Type.STONE, true
            ));
        }

       
    


        crusader = new CrusaderModel(10.0, 1.0, 0.0, world);

        spiders.add(new SpiderModel(2.0, 2.0, 0.0, Orientation.NORTH_EAST, false, world));
        spiders.add(new SpiderModel(8.0, 3.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(8.0, 3.0, 0.0, Orientation.SOUTH_WEST, true, world));

         // Mur horizontal avec deux portes aux positions x=4 et x=9.
        for (double x = 0; x < 12; x++) {
            boolean isDoor = x == 4 || x == 9;

            world.addWall(new Wall(
                x,
                2,
                Wall.Side.NORTH,
                isDoor ? Wall.Type.DOOR : Wall.Type.STONE,
                !isDoor
            ));
        }

        // Mur séparant les deux zones.
        for (int y = 0; y <= 2; y++) {
            world.addWall(new Wall(
                7, y, Wall.Side.WEST, Wall.Type.STONE, true
            ));
        }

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