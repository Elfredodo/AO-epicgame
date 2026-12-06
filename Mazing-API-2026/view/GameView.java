package view;

import fr.ubordeaux.ao.mazing.Scene;
import fr.ubordeaux.ao.mazing.view.Orientation;
import fr.ubordeaux.ao.mazing.view.entity.AnimatedEntity;
import fr.ubordeaux.ao.mazing.view.entity.OccludingEntity;
import fr.ubordeaux.ao.mazing.view.entity.Entity;
import fr.ubordeaux.ao.mazing.view.entity.FloorTile;
//import fr.ubordeaux.ao.mazing.view.sound.FootstepSound;
import fr.ubordeaux.ao.mazing.view.sprite.AnimatedSprites;
import fr.ubordeaux.ao.mazing.view.sprite.IsometricSprites;
import model.CrusaderModel;
import model.Observer;
import model.SpiderModel;
import model.ChestModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class GameView implements Observer {

    private final Scene scene;
    private AnimatedEntity crusaderEntity;
    //private final FootstepSound footstepSound;
    private boolean currentlyWalking = false;
    private int attackFramesLeft = 0;
    private static final int ATTACK_FRAMES = 15; // number of frames to play during attack 
    private Runnable onAttackFinished;

    private Map<Integer, AnimatedEntity> spiderEntities = new HashMap<>(); //spider models and their corresponding animated entities

    private Map<ChestModel, OccludingEntity> chestEntities = new HashMap<>(); //spider models and their corresponding animated entities


    private final JProgressBar healthBar;
    private boolean crusaderDead = false;

    private final JPanel gameOverPanel;
    private Runnable onRestartRequested;

    public GameView(List<ChestModel> chests) {
        // Create the scene (window width, window height, grid width, grid height)
        this.scene = new Scene(1024*2, 768*2, 12, 12);
        //this.footstepSound = new FootstepSound();

        // Create a basic stone floor of 10x10 to see where the crusader walks
        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 12; y++) {
                scene.addRenderable(new FloorTile(IsometricSprites.STONE_TILE, Orientation.NORTH, x, y, 0));
            }
        }

        // Murs

        Random r = new Random(); 

        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 12; y++) {

                // Mur délimitant la salle 
                
                scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL, Orientation.WEST, 0, y, 0));
                scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL, Orientation.NORTH, x, 11, 0));

            }

            // Mur avec porte d'entrée

            if (x != 4){ // emplacement porte
                scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL, Orientation.NORTH, x, 2, 0));}
        
        
        }

        scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL_DOOR, Orientation.NORTH,9,2,0)); //porte entrée

        scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL_DOOR, Orientation.NORTH,4,2,0)); //porte salle aux trésors 

        // Murs entre entrée et salle au trésor 
        scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL, Orientation.WEST, 7, 0, 0));
        scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL, Orientation.WEST, 7, 1, 0));
        scene.addRenderable(new OccludingEntity(IsometricSprites.STONE_WALL, Orientation.WEST, 7, 2, 0));


        // salle au trésor 1 

        for (ChestModel chest : chests) {
        OccludingEntity entity = new OccludingEntity(
            chest.isOpen() ? IsometricSprites.CHEST_OPEN : IsometricSprites.CHEST_CLOSED,
            chest.isOpen() ? Orientation.NORTH : Orientation.EAST,
            (int) chest.getX(),
            (int) chest.getY(),
            (int) chest.getZ()
        );
        entity.setScale(1.5);
        chestEntities.put(chest, entity);
        scene.addRenderable(entity);
}


        OccludingEntity open_treasure1 = new OccludingEntity(IsometricSprites.CHEST_OPEN, Orientation.NORTH, 2, 0, 0);
        open_treasure1.setScale(1.5);    
        scene.addRenderable(open_treasure1); 

        OccludingEntity open_treasure2 = new OccludingEntity(IsometricSprites.CHEST_OPEN, Orientation.NORTH, 3, 0, 0);
        open_treasure2.setScale(1.5);    
        scene.addRenderable(open_treasure2); 

        OccludingEntity table_broken_1 = new OccludingEntity(IsometricSprites.TABLE_CHAIRS_BROKEN, Orientation.WEST, 5, 1, 0);
        table_broken_1.setScale(1.5);    
        scene.addRenderable(table_broken_1); 


    
   

        /* 
        // Instantiate the crusader entity with the initial position and orientation from the model
        this.crusaderEntity = new AnimatedEntity(
            AnimatedSprites.CRUSADER_IDLE,
            model.getOrientation(),
            (int) model.getX(),
            (int) model.getY(),
            (int) model.getZ()
        );

        for (SpiderModel spider : spiderModels) {
            AnimatedEntity spiderEntity = new AnimatedEntity(
                AnimatedSprites.SPIDER_WALK,
                spider.getOrientation(),
                (int) spider.getX(),
                (int) spider.getY(),
                (int) spider.getZ()
            );
            // position the spider entity based on the model's coordinates
            spiderEntity.setPosition(spider.getX(), spider.getY(), spider.getZ());
            
            // pause the spider  animation if it is not moving
            spiderEntity.setAnimationPaused(!spider.isMoving());

            spiderEntities.put(spider, spiderEntity);
            scene.addRenderable(spiderEntity);
        }
        */

        //scene.addRenderable(crusaderEntity);

        //Health Bar
        this.healthBar = new JProgressBar(0, 100);
        this.healthBar.setValue(100);
        this.healthBar.setStringPainted(true);
        this.healthBar.setString("HP: 100 / 100");
        this.healthBar.setPreferredSize(new Dimension(220, 24));
        this.healthBar.setForeground(new Color(46, 204, 113)); // Verde
        this.healthBar.setBackground(new Color(45, 45, 45));
        this.healthBar.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        this.healthBar.setFocusable(false); // Imprescindible para no perder las teclas

        /*
        JPanel panel = scene.getPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panel.add(healthBar);
        */
       JPanel panel = scene.getPanel();
        panel.setLayout(new BorderLayout());

        // Barra superior transparente para la barra de vida
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setOpaque(false);
        topBar.add(healthBar);
        panel.add(topBar, BorderLayout.NORTH);

        // Pantalla de Game Over centrada (oculta al empezar)
        this.gameOverPanel = createGameOverPanel();
        this.gameOverPanel.setVisible(false);
        panel.add(gameOverPanel, BorderLayout.CENTER);

        scene.show();
        scene.centerMap();
        scene.startAnimation(60); // Start the animation loop at 60 FPS
    }

    public void setOnAttackFinished(Runnable onAttackFinished) {
        this.onAttackFinished = onAttackFinished;
    }

    @Override
    public void onCrusaderCreated(double x, double y, double z, Orientation orientation) {
        this.crusaderEntity = new AnimatedEntity(
            AnimatedSprites.CRUSADER_IDLE,
            orientation,
            (int) x,
            (int) y,
            (int) z
        );
        this.crusaderEntity.setPosition(x, y, z);

        this.crusaderEntity.setScale(0.75);

        // registers the listener one time
        attachCrusaderAttackListener();

        scene.addRenderable(crusaderEntity);
        scene.repaint();
    }


    public void onCrusaderMoved(double x, double y, double z, Orientation orientation) {
        if (crusaderEntity == null) return;
        crusaderEntity.setOrientation(orientation);
        crusaderEntity.setPosition(x, y, z);

        if (!currentlyWalking && attackFramesLeft == 0) {
            crusaderEntity.setSprite(AnimatedSprites.CRUSADER_WALK);
            currentlyWalking = true;
        }
        scene.repaint();
    }

    @Override
    public void onCrusaderStopped() {
        if (crusaderEntity == null || crusaderDead) return;
        currentlyWalking = false;
        if (attackFramesLeft == 0) {
            crusaderEntity.setSprite(AnimatedSprites.CRUSADER_IDLE);
            scene.repaint();
        }
    }

    @Override
    public void onCrusaderAttackStarted() {
        if (crusaderEntity == null || attackFramesLeft > 0) return;
        currentlyWalking = false;
        crusaderEntity.setSprite(AnimatedSprites.CRUSADER_ATTACK);
        attackFramesLeft = ATTACK_FRAMES;
        scene.repaint();
    }

    @Override
    public void onSpiderCreated(int id, double x, double y, double z, Orientation orientation, double scale ) {
        AnimatedEntity spiderEntity = new AnimatedEntity(
            AnimatedSprites.SPIDER_WALK,
            orientation,
            (int) x,
            (int) y,
            (int) z
        );
        spiderEntity.setPosition(x, y, z);
        spiderEntity.setAnimationPaused(true);
        spiderEntity.setScale(scale);

        spiderEntities.put(id, spiderEntity);
        scene.addRenderable(spiderEntity);
        scene.repaint();
    }

    @Override
    public void onSpiderMoved(int id, double x, double y, double z, Orientation orientation, double scale ) {
        AnimatedEntity entity = spiderEntities.get(id);
        if (entity == null) return;

        entity.setOrientation(orientation);
        entity.setPosition(x, y, z);
        if (entity.getSprite() != AnimatedSprites.SPIDER_WALK) {
            entity.setSprite(AnimatedSprites.SPIDER_WALK);
        }
        entity.setAnimationPaused(false);
        scene.repaint();
    }

    @Override
    public void onSpiderAttacked(int id, Orientation orientation) {
        AnimatedEntity entity = spiderEntities.get(id);
        if (entity == null) return;

        entity.setOrientation(orientation);
        if (entity.getSprite() != AnimatedSprites.SPIDER_ATTACK) {
            entity.setSprite(AnimatedSprites.SPIDER_ATTACK);
        }
        entity.setAnimationPaused(false);
        scene.repaint();
    }

    @Override
    public void onSpiderDied(int id) {
        AnimatedEntity entity = spiderEntities.get(id);
        if (entity == null) return;

        if (entity.getSprite() != AnimatedSprites.SPIDER_DEATH) {
            entity.setSprite(AnimatedSprites.SPIDER_DEATH);
            entity.setAnimationPaused(false);
            int lastFrame = AnimatedSprites.SPIDER_DEATH.animationSize() - 1;
            entity.setAnimationFrameListener(frame -> {
                if (frame >= lastFrame) {
                    entity.setAnimationPaused(true);
                }
            });
        }
        scene.repaint();
    }

    @Override
    public void onCrusaderHealthChanged(int currentHealth, int maxHealth) {
        healthBar.setMaximum(maxHealth);
        healthBar.setValue(currentHealth);
        healthBar.setString("HP: " + currentHealth + " / " + maxHealth);

        double ratio = (double) currentHealth / maxHealth;
        if (ratio > 0.5) {
            healthBar.setForeground(new Color(46, 204, 113));  // Verde
        } else if (ratio > 0.25) {
            healthBar.setForeground(new Color(243, 156, 18));  // Naranja
        } else {
            healthBar.setForeground(new Color(231, 76, 60));   // Rojo
        }
        healthBar.repaint();
    }

    @Override
    public void onCrusaderDied() {
        if (crusaderEntity == null || crusaderDead) return;
        crusaderDead = true;
        currentlyWalking = false;
        attackFramesLeft = 0;

        crusaderEntity.setSprite(AnimatedSprites.CRUSADER_DEATH);
        crusaderEntity.setAnimationPaused(false);
        int lastFrame = AnimatedSprites.CRUSADER_DEATH.animationSize() - 1;
        crusaderEntity.setAnimationFrameListener(frame -> {
            if (frame >= lastFrame) {
                crusaderEntity.setAnimationPaused(true);
                SwingUtilities.invokeLater(() -> {
                    if (!gameOverPanel.isVisible()) {
                        gameOverPanel.setVisible(true);
                        scene.getPanel().revalidate();
                        scene.getPanel().repaint();
                    }
                });
            }
        });
        scene.repaint();
    }

    @Override
    public void onCrusaderReset(double x, double y, double z, Orientation orientation) {
        if (crusaderEntity == null) return;
        crusaderDead = false;
        currentlyWalking = false;
        attackFramesLeft = 0;

        crusaderEntity.setOrientation(orientation);
        crusaderEntity.setPosition(x, y, z);
        crusaderEntity.setSprite(AnimatedSprites.CRUSADER_IDLE);
        crusaderEntity.setAnimationPaused(false);
        attachCrusaderAttackListener();

        gameOverPanel.setVisible(false);
        scene.getPanel().revalidate();
        scene.getPanel().repaint();
        scene.getPanel().requestFocusInWindow();
    }

    @Override
    public void onSpiderReset(int id, double x, double y, double z, Orientation orientation) {
        AnimatedEntity entity = spiderEntities.get(id);
        if (entity == null) return;

        // Limpiamos el listener de muerte para que no vuelva a pausar al caminar
        entity.setAnimationFrameListener(frame -> {});
        entity.setOrientation(orientation);
        entity.setPosition(x, y, z);
        entity.setSprite(AnimatedSprites.SPIDER_WALK);
        entity.setAnimationPaused(true);
        scene.repaint();
    }

    /* 
    @Override
    public void update(Subject subject) {
        if (subject instanceof CrusaderModel model) {
            // Update orientation and exact position in the API
            crusaderEntity.setOrientation(model.getOrientation());
            crusaderEntity.setPosition(model.getX(), model.getY(), model.getZ());

            // Switch between walking (WALK) and idle (IDLE) sprite
            if (model.isMoving() && !currentlyWalking) {
                crusaderEntity.setSprite(AnimatedSprites.CRUSADER_WALK);
                currentlyWalking = true;
                //footstepSound.play();
            } else if (!model.isMoving() && currentlyWalking) {
                crusaderEntity.setSprite(AnimatedSprites.CRUSADER_IDLE);
                currentlyWalking = false;
            }
            

            // Attack 
            crusaderEntity.setAnimationFrameListener(frame -> {
                if (attackFramesLeft > 0) {
                    attackFramesLeft--; //decrementation to avoid infinite loop
                    if (attackFramesLeft == 0) {
                        crusaderEntity.setSprite(AnimatedSprites.CRUSADER_IDLE);
                        model.stopAttack();   // put isAttack at false when no frames left
                    }
                }
            });

            // Starting an attack 
            if (model.isAttacking() && attackFramesLeft == 0) {
                crusaderEntity.setSprite(AnimatedSprites.CRUSADER_ATTACK);
                attackFramesLeft = ATTACK_FRAMES; //number of frames to play at each attack
            }
            scene.repaint();

        } else if (subject instanceof SpiderModel spider) {
            AnimatedEntity entity = spiderEntities.get(spider);
                if (entity != null) {
                    entity.setOrientation(spider.getOrientation());
                    entity.setPosition(spider.getX(), spider.getY(), spider.getZ());

                    if (spider.isDead()) {
                        if (entity.getSprite() != AnimatedSprites.SPIDER_DEATH) {
                            entity.setSprite(AnimatedSprites.SPIDER_DEATH);
                            entity.setAnimationPaused(false);

                            int lastFrame = AnimatedSprites.SPIDER_DEATH.animationSize() - 1;
                            entity.setAnimationFrameListener(frame -> {
                                if (frame >= lastFrame) {
                                    entity.setAnimationPaused(true);
                                    // Si quieres que desaparezca del mapa al morir, descomenta la siguiente línea:
                                    // scene.removeRenderable(entity);
                                }
                            });
                        }
                    } else if (spider.isAttacking()) {
                        entity.setSprite(AnimatedSprites.SPIDER_ATTACK);
                        entity.setAnimationPaused(false);
                    } else {
                        entity.setSprite(AnimatedSprites.SPIDER_WALK);
                        entity.setAnimationPaused(!spider.isMoving());
                    }
                    scene.repaint();
                }
        }
    }
        */

    public JPanel getPanel() {
        return scene.getPanel();
    }

    public void setOnRestartRequested(Runnable onRestartRequested) {
        this.onRestartRequested = onRestartRequested;
    }

    private JPanel createGameOverPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);

        // Tarjeta oscura semitransparente con esquinas redondeadas
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 15, 20, 210));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(new Color(180, 40, 40));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel title = new JLabel("GAME OVER");
        title.setFont(new Font("SansSerif", Font.BOLD, 44));
        title.setForeground(new Color(231, 76, 60));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("The knight has fallen in battle");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton restartBtn = new JButton("Retry");
        restartBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        restartBtn.setFocusable(false);
        restartBtn.addActionListener(e -> {
            if (onRestartRequested != null) {
                onRestartRequested.run();
            }
        });

        JButton quitBtn = new JButton("Exit");
        quitBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        quitBtn.setFocusable(false);
        quitBtn.addActionListener(e -> {
            scene.close();
            System.exit(0);
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttons.setOpaque(false);
        buttons.add(restartBtn);
        buttons.add(quitBtn);

        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(25));
        card.add(buttons);

        wrapper.add(card);
        return wrapper;
    }

    private void attachCrusaderAttackListener() {
        this.crusaderEntity.setAnimationFrameListener(frame -> {
            if (attackFramesLeft > 0) {
                attackFramesLeft--;
                if (attackFramesLeft == 0) {
                    crusaderEntity.setSprite(AnimatedSprites.CRUSADER_IDLE);
                    if (onAttackFinished != null) {
                        onAttackFinished.run();
                    }
                }
            }
        });
    }

    @Override
    public void onChestStateChanged(ChestModel chest) {
        OccludingEntity entity = chestEntities.get(chest);
        if (entity == null) {
            throw new IllegalArgumentException("Chest absent de GameView");
        }

        boolean open = chest.isOpen();
        entity.setSprite(open ? IsometricSprites.CHEST_OPEN : IsometricSprites.CHEST_CLOSED);
        scene.repaint();
}

}
