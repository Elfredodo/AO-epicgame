package strategy;



import model.SpiderModel;
import controller.SpiderController;
import model.CrusaderModel;

public class SpiderAttackStrategy implements SpiderStrategy {

    @Override
    public void execute(SpiderModel spider, CrusaderModel model) {
        spider.moveTowards(model);
    }

    @Override
    public int getDamage(){
        return SpiderController.SPIDER_DAMAGE;
    }
}