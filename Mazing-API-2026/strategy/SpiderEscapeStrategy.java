package strategy;


import model.SpiderModel;
import model.CrusaderModel;
import controller.SpiderController;
import fr.ubordeaux.ao.mazing.view.Orientation;


public class SpiderEscapeStrategy implements SpiderStrategy {


    public void moveAwayFrom(SpiderModel spider, CrusaderModel model) {

        double speed = 0.3;
        double distance_x = spider.getX() - model.getX();
        double distance_y = spider.getY() - model.getY();
        double distance = Math.sqrt(distance_x * distance_x + distance_y * distance_y);

        double dx = 0;
        double dy = 0;

        if (distance > 0) {
            dx = (distance_x / distance) * speed;
            dy = (distance_y / distance) * speed;
        } else {
            switch (model.getOrientation()) {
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
                default:
                    dx = speed;
                    break;
            }
        }

        if (Math.abs(dx) > Math.abs(dy)) {
            spider.setOrientation(dx > 0 ? Orientation.EAST : Orientation.WEST);
        } else {
            spider.setOrientation(dy > 0 ? Orientation.NORTH : Orientation.SOUTH);
        }

        spider.move(dx, dy);

    }

    @Override
    public void execute(SpiderModel spider, CrusaderModel model) {
        moveAwayFrom(spider, model);
    }

    @Override
    public int getDamage(){
        return 0;
    }

    
}