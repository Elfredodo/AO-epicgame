import controller.GameController;
import controller.SpiderController;
import model.CrusaderModel;
import model.SpiderModel;
import model.ChestModel;
import model.World ;  
import view.GameView;
import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.List;

import game.Game; 

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Game::new); {
        }
    }
}
