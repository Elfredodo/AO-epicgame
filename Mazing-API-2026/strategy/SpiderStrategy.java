package strategy;


import model.SpiderModel;
import model.CrusaderModel;


public interface SpiderStrategy {
    int getDamage() ; 
    void execute(SpiderModel spider, CrusaderModel model);
}