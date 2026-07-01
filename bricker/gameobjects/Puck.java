package bricker.gameobjects;

import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A smaller variant of the {@link Ball} used when spawning extra projectiles.
 * Pucks are 75% the size of the main ball and travel in random upward directions.
 * They can collide with all game objects including the main ball and other pucks.
 * When a puck leaves the screen, it does not affect the player's life count.
 *
 * @author dvora blaut and shai shaked
 * @see Ball
 * @see bricker.brick_strategies.ExtraBallStrategy
 */
public class Puck extends Ball {
    private static final float PUCK_TO_BALL_RATIO = 0.75f;
    private static final Vector2 PUCK_SIZE = Ball.BALL_SIZE.mult(PUCK_TO_BALL_RATIO);
    public static final String PUCK_TAG = "puck";

    /**
     * Constructs a new Puck.
     *
     * @param topLeftCorner  The position of the top-left corner of the puck
     * @param renderable     The visual representation of the puck
     * @param collisionSound The sound to play when the puck collides with objects
     */
    public Puck(Vector2 topLeftCorner, Renderable renderable, Sound collisionSound) {
        super(topLeftCorner, PUCK_SIZE, renderable, collisionSound);
        setTag(PUCK_TAG);
    }
}