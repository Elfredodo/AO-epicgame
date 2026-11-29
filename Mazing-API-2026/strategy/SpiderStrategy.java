package strategy;


import model.SpiderModel;
import model.CrusaderModel;


public interface SpiderStrategy {
    void execute(SpiderModel spider, CrusaderModel model);
}