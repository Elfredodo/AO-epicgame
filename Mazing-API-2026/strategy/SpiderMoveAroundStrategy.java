package strategy;

import java.util.Random;
import model.CrusaderModel;
import model.SpiderModel;

import fr.ubordeaux.ao.mazing.view.Orientation;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class SpiderMoveAroundStrategy implements SpiderStrategy {

    private long lastDirectionChange = 0;

    private List<Orientation> orientations_list = new ArrayList<>(Arrays.asList(Orientation.NORTH,Orientation.SOUTH,Orientation.EAST,Orientation.WEST));

    public Orientation new_orientation = Orientation.NORTH ; 

   @Override
    public void execute(SpiderModel spider, CrusaderModel model) {

        long currentTime = System.currentTimeMillis();

       
        // Changer de direction toutes les 3 secondes
        if (currentTime - lastDirectionChange >= 3000) {

            // Direction aléatoire

            Collections.shuffle(orientations_list);

            new_orientation = orientations_list.get(0);

            lastDirectionChange = currentTime;
        }

        
        // Déterminer le déplacement
        double speed = 0.1;
        double dx = 0;
        double dy = 0;

        switch (new_orientation) {
            case NORTH:
                dy = speed;
                break;
            case SOUTH:
                dy = -speed;
                break;
            case EAST:
                dx = speed;
                break;
            case WEST:
                dx = -speed;
                break;
        }

        spider.setOrientation(new_orientation);
        spider.move(dx, dy);
    }
    @Override
    public int getDamage(){
        return 0;
    }

}
