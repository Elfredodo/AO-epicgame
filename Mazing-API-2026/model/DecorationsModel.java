package model;

import java.util.ArrayList;
import java.util.List;

import fr.ubordeaux.ao.mazing.view.Orientation;

public class DecorationsModel {

    private final double x;
    private final double y;
    private final double z;
    private final Orientation orientation;

    private List<DecorationsModel> decorations = new ArrayList<>();

    public DecorationsModel(double x, double y, double z, Orientation orientation){

        this.x = x ; 
        this.y = y; 
        this.z = z; 
        this. orientation = orientation ; 
    }


    public List<DecorationsModel> getDecorations() {
        return decorations;
    }

    public void addDecoration(DecorationsModel decoration, int x, int y, int z, Orientation orientation) {
        decorations.add(decoration);
    }

    // Les getteurs 

    public double getX(){return this.x ; }
    public double getY(){return this.y ;}
    public double getZ(){return this.z;}
    public Orientation getOrientation(){return this.orientation;}


    
}
