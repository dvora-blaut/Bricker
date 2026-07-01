package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Ball is a movable game object.
 * Plays a sound when colliding with walls, paddles, or bricks.
 */
public class Ball extends GameObject {
    /** The default size of the ball */
    public static final Vector2 BALL_SIZE = new Vector2(20, 20);
    public static final String BALL_TAG = "ball";

    private final Sound collisionSound;

    /**
     * Constructs a new Ball object.
     *
     * @param topLeftCorner  Position of the ball in window coordinates.
     * @param dimensions     Width and height of the ball in window coordinates.
     * @param renderable     The renderable representing the ball's image.
     * @param collisionSound Sound to play when the ball collides with an object.
     */
    public Ball(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                Sound collisionSound) {
        super(topLeftCorner, dimensions, renderable);
        setTag(BALL_TAG);
        this.collisionSound = collisionSound;
    }

    /**
     * Called when the ball collides with another game object.
     * Bounces the ball by flipping its velocity along the collision normal
     * and plays the collision sound.
     *
     * @param other     The game object the ball collided with.
     * @param collision Collision information.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        Vector2 newVel = getVelocity().flipped(collision.getNormal());
        setVelocity(newVel);
        collisionSound.play();
    }
}
