package bricker.brick_strategies;

import bricker.gameobjects.Puck;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;

/**
 * Spawns two additional puck balls travelling in random directions when a
 * brick is hit.
 * The pucks are smaller than the main ball (75% size) and travel in random
 * upward directions. They do not affect the life count when leaving the screen.
 *
 * @author dvora blaut and shai shaked
 * @see AdvancedStrategyDecorator
 * @see Puck
 */
public class ExtraBallStrategy extends AdvancedStrategyDecorator {
    private static final float PUCK_SPEED = 200f;
    private final GameObjectCollection gameObjects;
    private final Renderable puckRenderable;
    private final Sound collisionSound;
    private final Counter ballsInPlay;
    private final Random random = new Random();
    private static final int NUM_PUCKS = 2;

    /**
     * Constructs a new ExtraBallStrategy.
     *
     * @param decoratedStrategy The base collision strategy to decorate
     * @param gameObjects       The collection of all game objects
     * @param puckRenderable    The visual representation for the pucks
     * @param collisionSound    The sound to play when pucks collide
     * @param ballsInPlay       Counter tracking the number of active balls/pucks
     */
    public ExtraBallStrategy(CollisionStrategy decoratedStrategy,
                        GameObjectCollection gameObjects,
                        Renderable puckRenderable,
                        Sound collisionSound,
                        Counter ballsInPlay) {
        super(decoratedStrategy);
        this.gameObjects = gameObjects;
        this.puckRenderable = puckRenderable;
        this.collisionSound = collisionSound;
        this.ballsInPlay = ballsInPlay;
    }

    @Override
    protected void onAdditionalCollision(GameObject thisObj, GameObject otherObj) {
        for (int i = 0; i < NUM_PUCKS; i++) {
            float angle = (float) (random.nextDouble() * Math.PI);
            float vx = (float) Math.cos(angle) * PUCK_SPEED;
            float vy = (float) Math.sin(angle) * PUCK_SPEED * -1;

            Puck puck = new Puck(thisObj.getCenter(), puckRenderable, collisionSound);
            puck.setVelocity(new Vector2(vx, vy));
            gameObjects.addGameObject(puck);
            ballsInPlay.increment();
        }
    }
}