package game;

import controller.GameController;
import controller.SpiderController;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import model.ChestModel;
import model.CrusaderModel;
import model.SpiderModel;
import model.Wall;
import model.World;
import state.ChestClosedState;
import state.ChestOpenState;
import view.GameView;

public class Game {

    private final World world = new World(20, 20);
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

        // Séparations horizontales (y=6 et y=12) : portes en x=4, 10, 16
        addHorizontalWall(6, 1, width - 1, 4, 10, 16);
        addHorizontalWall(12, 1, width - 1, 4, 10, 16);

        // Séparations verticales (x=7 et x=13) : portes en y=3, 9 (en sautant les intersections y=6, 12)
        Set<Integer> intersections = Set.of(6, 12);
        addVerticalWall(7, 0, height - 2, intersections, 3, 9);
        addVerticalWall(13, 0, height - 2, intersections, 3, 9);

        // Alcôve du trésor cachée derrière le boss (y=16, ouverture centrale en x=4)
        addHorizontalWall(16, 1, 6, 4);

        // Coffres à ouvrir pour gagner (4 coffres répartis dans les salles d'objectif)
        chests.add(new ChestModel(1.0, 3.0, 0.0, Orientation.EAST, new ChestClosedState()));   // Nid des araignées (Sud-Ouest)
        chests.add(new ChestModel(18.0, 18.0, 0.0, Orientation.SOUTH, new ChestClosedState())); // Salle du Trésor (Nord-Est)
        chests.add(new ChestModel(10.0, 18.0, 0.0, Orientation.SOUTH, new ChestClosedState())); // Salle des Reliques (Nord-Centre)
        chests.add(new ChestModel(4.0, 18.0, 0.0, Orientation.SOUTH, new ChestClosedState()));  // Sanctuaire caché derrière le boss (Nord-Ouest)
        chests.forEach(world::addChest);

        // 1. Hall d'entrée (Sud-Est : x=14..19, y=0..5)
        crusader = new CrusaderModel(16.0, 2.0, 0.0, world);

        // 2. Avant-poste Sud (Sud-Centre : x=8..12, y=0..5)
        spiders.add(new SpiderModel(10.0, 2.0, 0.0, Orientation.EAST, false, world));

        // 3. Nid des araignées éparpillées (Sud-Ouest : x=1..6, y=0..5)
        spiders.add(new SpiderModel(2.0, 4.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(5.0, 4.0, 0.0, Orientation.SOUTH_WEST, false, world));
        spiders.add(new SpiderModel(2.0, 1.0, 0.0, Orientation.NORTH_EAST, false, world));
        spiders.add(new SpiderModel(5.0, 1.0, 0.0, Orientation.NORTH_WEST, false, world));

        // 4. Crypte Est (Centre-Est : x=14..19, y=7..11)
        spiders.add(new SpiderModel(15.0, 10.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(18.0, 8.0, 0.0, Orientation.WEST, false, world));

        // 5. Carrefour Central (Centre : x=8..12, y=7..11)
        spiders.add(new SpiderModel(10.0, 9.0, 0.0, Orientation.SOUTH, false, world));

        // 6. Antichambre Ouest (Centre-Ouest : x=1..6, y=7..11)
        spiders.add(new SpiderModel(2.0, 10.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(5.0, 8.0, 0.0, Orientation.NORTH_WEST, false, world));

        // 7. Salle du Trésor (Nord-Est : x=14..19, y=13..18)
        spiders.add(new SpiderModel(15.0, 17.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(18.0, 14.0, 0.0, Orientation.WEST, false, world));

        // 8. Salle des Reliques (Nord-Centre : x=8..12, y=13..18)
        spiders.add(new SpiderModel(9.0, 16.0, 0.0, Orientation.SOUTH_EAST, false, world));
        spiders.add(new SpiderModel(11.0, 14.0, 0.0, Orientation.NORTH_WEST, false, world));

        // 9. Salle du Boss (Nord-Ouest : x=1..6, y=13..15) + Sanctuaire caché derrière (y=17..18)
        spiders.add(new SpiderModel(4.0, 14.0, 0.0, Orientation.SOUTH, true, world));

        view = new GameView(chests, world.getWalls(), width, height);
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






