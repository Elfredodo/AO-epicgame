package controller;


import model.CrusaderModel;
import model.Observer;
import model.SpiderModel;
import model.Subject;

import java.util.List;
import javax.swing.Timer;

import strategy.SpiderStrategy;
import strategy.SpiderMoveAroundStrategy;
import strategy.SpiderEscapeStrategy;
import strategy.SpiderAngryStrategy;
import strategy.SpiderAttackStrategy;



import fr.ubordeaux.ao.mazing.view.Orientation;
import view.GameView;

import javax.swing.JPanel;
import java.util.HashMap;
import java.util.Map;

public class SpiderController implements Observer {

    private static final double ATTACK_RANGE = 1.5;
    private final List<SpiderModel> spiders;
    private final CrusaderModel model;

    public static final int SPIDER_DAMAGE = 5;


    public SpiderController(List<SpiderModel> spiders, CrusaderModel model) {

        this.spiders = spiders;
        this.model = model;

        this.model.addObserver(this);

        // Donner une stratégie initiale à chaque araignée
        for (SpiderModel spider : spiders) {
            spider.setStrategy(new SpiderMoveAroundStrategy());
            spider.executeStrategy(model);
        }

        // Moving every 300s
        Timer timer = new Timer(300, e -> moveSpiders());
        timer.start();
    }

    private void moveSpiders() {

        for (SpiderModel spider : spiders) {

            if (spider.isDead()) {
                continue;
            }

            double dx = model.getX() - spider.getX();
            double dy = model.getY() - spider.getY();

            double distance = Math.sqrt(dx * dx + dy * dy);

            // Bloc pour switcher stratégies de les araignées 

            if (spider.hit_number >= 2 && distance < 5.0) {
                // L'araignée fuit le Crusader après 2 coups reçus
                if (!(spider.getStrategy() instanceof SpiderEscapeStrategy) && !spider.isBoss()) {
                    spider.setStrategy(new SpiderEscapeStrategy());
                }
                else if (!(spider.getStrategy() instanceof SpiderAngryStrategy && spider.isBoss())){
                    spider.setStrategy((new SpiderAngryStrategy()));
                }
            } else if (distance < 3.0) { // poursuite quand a 3 cases du crusader
                // L'araignée poursuit le Crusader
                if (!(spider.getStrategy() instanceof SpiderAttackStrategy)) {
                    spider.setStrategy(new SpiderAttackStrategy());
                }
            } else {
                if (!(spider.getStrategy() instanceof SpiderMoveAroundStrategy)) {
                    spider.setStrategy(new SpiderMoveAroundStrategy());
                }
            }
            spider.executeStrategy(model);
            
            if (spider.isAttacking() && !spider.isBoss()) {
                    model.takeDamage(spider.getStrategy().getDamage());
            } else if (spider.isAttacking() && spider.isBoss()) {

                model.takeDamage(spider.getStrategy().getDamage()); //boss inflige 2x plus de degats
            }
        }
    }
    
    @Override
    public void onCrusaderAttackStarted() {
        checkSpiderHits();
    }

    private void checkSpiderHits() {
        for (SpiderModel spider : spiders) {
            if (spider.isDead()) {
                continue;
            }
            double dx = model.getX() - spider.getX();
            double dy = model.getY() - spider.getY();
            double distance = Math.hypot(dx, dy);

            if (distance <= ATTACK_RANGE) {

                spider.hit_number ++; 

                if (spider.hit_number > 6 && !spider.isBoss()) {
                    spider.die();
                } else if (spider.hit_number >= 4 && !spider.isBoss()) {
                    if (!(spider.getStrategy() instanceof SpiderEscapeStrategy)) {
                        spider.setStrategy(new SpiderEscapeStrategy());
                    }

                    spider.executeStrategy(model);
                }
                
                if (spider.hit_number > 15 && spider.isBoss()){
                    spider.die();
                } else if (spider.hit_number >= 6 && spider.isBoss()){
                    spider.setStrategy(new SpiderAngryStrategy()); 

                    spider.executeStrategy(model);
                }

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