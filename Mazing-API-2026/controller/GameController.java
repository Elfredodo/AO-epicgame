package controller;

import fr.ubordeaux.ao.mazing.view.Orientation;
import model.CrusaderModel;
import view.GameView;

import javax.swing.JPanel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

import model.ChestModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class GameController {
    private final CrusaderModel model;
    private final CommandManager commandManager;
    private static final double STEP = 0.2; // Speed of the crusader's movement per command

    // Intercation with the chest 
    private final List<ChestModel> chests;
    private static final double CHEST_INTERACTION_RANGE = 1.5;
    

    public GameController(CrusaderModel model,  List<ChestModel> chests, GameView view) {
        this.model = model;
        this.chests = chests;
        this.commandManager = new CommandManager();

        // the controller observes the model and updates the view accordingly
        this.model.addObserver(view);
        this.model.notifyCreated();
        view.setOnAttackFinished(() -> commandManager.addCommand(model::stopAttack));
        view.setOnRestartRequested(() -> commandManager.addCommand(model::reset));

        // captures keyboard input from the view and translates it into commands for the model
        JPanel panel = view.getPanel();
        panel.setFocusable(true);
        panel.requestFocusInWindow();

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int keyCode = e.getKeyCode();
                switch (keyCode) {
                    case KeyEvent.VK_UP -> commandManager.addCommand(() -> 
                        model.move(0, STEP, Orientation.NORTH));
                    case KeyEvent.VK_DOWN -> commandManager.addCommand(() -> 
                        model.move(0, -STEP, Orientation.SOUTH));
                    case KeyEvent.VK_RIGHT -> commandManager.addCommand(() -> 
                        model.move(STEP, 0, Orientation.EAST));
                    case KeyEvent.VK_LEFT -> commandManager.addCommand(() -> 
                        model.move(-STEP, 0, Orientation.WEST));

                    case KeyEvent.VK_ENTER, KeyEvent.VK_E ->
                        commandManager.addCommand(GameController.this::interactWithNearbyChest);
                    
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_LEFT) {
                    commandManager.addCommand(model::stop);
                }
            }
        });

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                if (e.getButton() == MouseEvent.BUTTON1) {
                    commandManager.addCommand(() -> model.attack(true));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    commandManager.addCommand(() -> model.attack(false));
                }
            }
        });
    

       
        }

        private void interactWithNearbyChest() {
        for (ChestModel chest : chests) {
            double distance = Math.hypot(
                model.getX() - chest.getX(),
                model.getY() - chest.getY()
            );

            if (distance <= CHEST_INTERACTION_RANGE) {
                chest.interact();
                return;
            }
        }
    }
}
