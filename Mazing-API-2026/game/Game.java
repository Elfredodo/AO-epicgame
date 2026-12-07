package game;

import controller.GameController;
import controller.SpiderController;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.ChestModel;
import model.CrusaderModel;
import model.Obstacle;
import model.SpiderModel;
import model.Wall;
import model.World;
import state.ChestClosedState;
import state.ChestOpenState;
import view.GameView;

public class Game {

    private final World world = new World(14, 14);
    private final List<ChestModel> chests = new ArrayList<>();
    private final List<SpiderModel> spiders = new ArrayList<>();
    private final CrusaderModel crusader;
    private final GameView view;

    public Game() {
        int width = world.getWidth();
        int height = world.getHeight();

        // Murs de bordure (gauche x=0, fond y=height-1)
        addVerticalWall(0, 0, height - 1, Set.of());
        addHorizontalWall(height - 1, 0, width - 1);

        // --- Organisation irrégulière (arêtes NORTH en y+0.5, WEST en x-0.5) ---
        // Aile Est : entrée par (11, 5), passage vers le vestibule central par (8, 8)
        addHorizontalWall(5, 7, width - 1, 11);
        addVerticalWall(8, 6, height - 1, Set.of(), 8);

        // Recoin caché au Nord-Est (entrée contournée par x=13, y=9)
        addHorizontalWall(9, 11, 12);
        addVerticalWall(11, 10, height - 1, Set.of());

        // Alcôve Sud et entrée vers le repaire Ouest par (7, 5)
        addVerticalWall(4, 0, 3, Set.of());
        addHorizontalWall(3, 4, 7);
        addVerticalWall(7, 4, 5, Set.of(), 5);

        // Séparation décalée vers la salle du Boss : porte en (2, 7), mur en escalier jusqu'à (7, 10)
        addHorizontalWall(7, 0, 7, 2);
        addVerticalWall(5, 8, 11, Set.of());
        addHorizontalWall(10, 5, 7);

        // Mur d'alcôve derrière le Boss (y=11, x=2..4) : passage étroit par la gauche
        addHorizontalWall(11, 2, 4);

        // --- Obstacles (piliers, caisses, tonneaux) ---
        world.addObstacle(new Obstacle(13, 1, Obstacle.Type.CRATE));
        world.addObstacle(new Obstacle(13, 3, Obstacle.Type.BARREL));
        world.addObstacle(new Obstacle(9, 2, Obstacle.Type.PILLAR));

        // Obstacles devant les coffres pour les dissimuler
        world.addObstacle(new Obstacle(5, 1, Obstacle.Type.CRATE));
        world.addObstacle(new Obstacle(6, 1, Obstacle.Type.BARREL));
        world.addObstacle(new Obstacle(10, 7, Obstacle.Type.PILLAR));
        world.addObstacle(new Obstacle(9, 10, Obstacle.Type.CRATE));
        world.addObstacle(new Obstacle(12, 6, Obstacle.Type.BARREL));
        world.addObstacle(new Obstacle(12, 11, Obstacle.Type.BARREL));
        world.addObstacle(new Obstacle(1, 1, Obstacle.Type.BARREL));
        world.addObstacle(new Obstacle(2, 2, Obstacle.Type.PILLAR));
        world.addObstacle(new Obstacle(5, 4, Obstacle.Type.CRATE));
        world.addObstacle(new Obstacle(7, 7, Obstacle.Type.BARREL));
        world.addObstacle(new Obstacle(4, 9, Obstacle.Type.PILLAR));
        world.addObstacle(new Obstacle(7, 11, Obstacle.Type.CRATE));

        // --- 4 coffres dissimulés ---
        chests.add(new ChestModel(5.0, 2.0, 0.0, Orientation.SOUTH, new ChestClosedState())); // Alcôve Sud derrière
                                                                                              // caisses/tonneaux
        chests.add(new ChestModel(12.0, 12.0, 0.0, Orientation.SOUTH, new ChestClosedState())); // Réserve Nord-Est
                                                                                                // derrière
                                                                                                // muret/tonneau
        chests.add(new ChestModel(1.0, 2.0, 0.0, Orientation.EAST, new ChestClosedState())); // Coin Sud-Ouest derrière
                                                                                             // tonneau/pilier
        chests.add(new ChestModel(6.0, 11.0, 0.0, Orientation.SOUTH, new ChestClosedState())); // Couloir caché derrière
                                                                                               // le Boss et le mur y=10
        chests.forEach(world::addChest);

        // Départ du chevalier (entrée Sud-Est)
        crusader = new CrusaderModel(11.0, 1.0, 0.0, world);

        // Araignées éparpillées
        spiders.add(new SpiderModel(9.0, 4.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(9.0, 8.0, 0.0, Orientation.EAST, false, world));
        spiders.add(new SpiderModel(12.0, 8.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(9.0, 12.0, 0.0, Orientation.SOUTH, false, world));
        spiders.add(new SpiderModel(2.0, 5.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(5.0, 6.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(2.0, 0.0, 0.0, Orientation.NORTH_EAST, false, world));
        spiders.add(new SpiderModel(6.0, 8.0, 0.0, Orientation.WEST, false, world));

        // Boss dans la salle Nord-Ouest (protège l'accès au couloir arrière vers le 4e
        // coffre)
        spiders.add(new SpiderModel(3.0, 9.0, 0.0, Orientation.SOUTH, true, world));

        view = new GameView(chests, world.getWalls(), world.getObstacles(), width, height);
        chests.forEach(c -> c.addObserver(view));
        world.addObserver(view);
        spiders.forEach(s -> {
            s.addObserver(view);
            s.notifyCreated();
        });

        new GameController(crusader, chests, view);
        new SpiderController(spiders, crusader);
    }

    private void addHorizontalWall(int y, int fromX, int toX, int... doors) {
        addWallLine(Wall.Side.NORTH, y, fromX, toX, Set.of(), doors);
    }

    private void addVerticalWall(int x, int fromY, int toY, Set<Integer> skipY, int... doors) {
        addWallLine(Wall.Side.WEST, x, fromY, toY, skipY, doors);
    }

    private void addWallLine(Wall.Side side, int fixed, int from, int to, Set<Integer> skip, int... doors) {
        for (int pos = from; pos <= to; pos++) {
            if (skip.contains(pos)) {
                continue;
            }
            boolean isDoor = contains(doors, pos);
            int x = side == Wall.Side.NORTH ? pos : fixed;
            int y = side == Wall.Side.NORTH ? fixed : pos;
            world.addWall(new Wall(x, y, side, isDoor ? Wall.Type.DOOR : Wall.Type.STONE, !isDoor));
        }
    }

    private boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }

}

    //

    //

    //

    //

    //

    
    // 
    

    

    
