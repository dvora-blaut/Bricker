package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * An additional paddle spawned by a collision strategy. Behaviour matches the
 * regular {@link Paddle}.
 * The extra paddle is controlled by the same keyboard input as the main paddle
 * and automatically disappears after being hit 4 times by any ball or puck.
 *
 * @author dvora blaut and shai shaked
 * @see Paddle
 * @see bricker.brick_strategies.ExtraPaddleStrategy
 */
public class ExtraPaddle extends Paddle {
    /** The default size of the extra paddle */
    public static final Vector2 EXTRA_PADDLE_SIZE = new Vector2(100, 15);
    private static final int MAX_HITS = 4;
    public static final String EXTRA_PADDLE_TAG = "extraPaddle";

    /** Counter for the number of times this paddle has been hit by a ball */
    private int hitsCount = 0;

    /**
     * Constructs a new ExtraPaddle.
     *
     * @param topLeftCorner     The position of the top-left corner of the paddle
     * @param dimensions        The dimensions (width and height) of the paddle
     * @param renderable        The visual representation of the paddle
     * @param inputListener     The input listener for keyboard control
     * @param windowDimensions  The dimensions of the game window
     */
    public ExtraPaddle(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                       UserInputListener inputListener, Vector2 windowDimensions) {
        super(topLeftCorner, dimensions, renderable, inputListener, windowDimensions);
        setTag(EXTRA_PADDLE_TAG);
    }

    @Override
    public void onCollisionEnter(GameObject other, danogl.collisions.Collision collision) {
        super.onCollisionEnter(other, collision);

        if (other.getTag().equals(Ball.BALL_TAG) || other.getTag().equals(Puck.PUCK_TAG)) {
            hitsCount++;
        }
    }

    /**
     * Determines whether this extra paddle should be removed from the game.
     * The paddle is removed after reaching the maximum number of collisions.
     *
     * @return true if the paddle should be removed, false otherwise
     */
    public boolean shouldBeRemoved() {
        return hitsCount >= MAX_HITS;
    }
}