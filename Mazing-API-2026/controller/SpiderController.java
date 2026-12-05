package controller;

import fr.ubordeaux.ao.mazing.view.Orientation;
import java.util.List;
import javax.swing.Timer;
import model.CrusaderModel;
import model.Observer;
import model.SpiderModel;

public class SpiderController implements Observer {
    private static final double ATTACK_RANGE = 1.5;
    public static final int SPIDER_DAMAGE = 5;

    private final List<SpiderModel> spiders;
    private final CrusaderModel model;

    public SpiderController(List<SpiderModel> spiders, CrusaderModel model) {
        this.spiders = spiders;
        this.model = model;
        this.model.addObserver(this);

        // Actualización de las arañas cada 300 ms
        Timer timer = new Timer(300, e -> moveSpiders());
        timer.start();
    }

    private void moveSpiders() {
        if (model.isDead()) {
            return;
        }
        for (SpiderModel spider : spiders) {
            spider.update(model);
        }
    }

    @Override
    public void onCrusaderAttackStarted() {
        for (SpiderModel spider : spiders) {
            if (spider.distanceTo(model) <= ATTACK_RANGE) {
                spider.takeHit(model);
            }
        }
    }

    @Override
    public void onCrusaderReset(double x, double y, double z, Orientation orientation) {
        for (SpiderModel spider : spiders) {
            spider.reset();
        }
    }
}