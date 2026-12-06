import controller.GameController;
import controller.SpiderController;
import model.CrusaderModel;
import model.SpiderModel;
import model.ChestModel; 
import view.GameView;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.List;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // initial position and orientation of the crusader



            List<ChestModel> chests = List.of(
                new ChestModel(1.0, 1.0, 0.0)
            );

            GameView view = new GameView(chests);


            for (ChestModel chest : chests) {
                chest.addObserver(view);
            }

            

            CrusaderModel model = new CrusaderModel(10.0, 1.0, 0.0);
            
            //pair of spiders with their initial positions and orientations
            SpiderModel sp1 = new SpiderModel(2.0, 2.0, 0.0, Orientation.NORTH_EAST, false);
            SpiderModel sp2 = new SpiderModel(8.0, 3.0, 0.0, Orientation.SOUTH_WEST, false);
            SpiderModel sp3 = new SpiderModel(8.0, 3.0, 0.0, Orientation.SOUTH_WEST, true);
            List<SpiderModel> spiders = List.of(sp1, sp2,sp3);

            //if list empy add new big araignee
            
            

            //add the view as an observer to each spider model
            for (SpiderModel spider : spiders) {
                spider.addObserver(view);
                spider.notifyCreated();
            }

            new GameController(model, chests, view);
            new SpiderController(spiders, model);
        });
    }
}
