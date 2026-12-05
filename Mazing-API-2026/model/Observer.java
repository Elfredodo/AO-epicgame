package model;
import fr.ubordeaux.ao.mazing.view.Orientation;

public interface Observer {
    // Crusader evnets
    default void onCrusaderCreated(double x, double y, double z, Orientation orientation) {

    }
    default void onCrusaderMoved(double x, double y, double z, Orientation orientation) {

    }
    default void onCrusaderStopped() {

    }
    default void onCrusaderAttackStarted() {

    }
    default void onCrusaderHealthChanged(int currentHealth, int maxHealth) {
    }
    default void onCrusaderDied() {
    }
    default void onCrusaderReset(double x, double y, double z, Orientation orientation) {
        
    }

    //Spiders events
    default void onSpiderCreated(int id, double x, double y, double z, Orientation orientation, double scale) {

    }
    default void onSpiderMoved(int id, double x, double y, double z, Orientation orientation, double scale) {

    }
    default void onSpiderAttacked(int id, Orientation orientation) {

    }
    default void onSpiderDied(int id) 
    {}

    default void onSpiderReset(int id, double x, double y, double z, Orientation orientation) {

    }

    //Decoration events 

    default void onDecorationCreated(double x, double y, double z, Orientation orientation){}
}
