package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.function.Consumer;

/**
 * A collectible heart that falls downward and awards an extra life when
 * caught by the paddle.
 * The heart falls at constant speed and only collides with the main paddle
 * (not the extra paddle). When collected, it grants one life up to a maximum
 * of 4 lives total.
 *
 * @author dvora blaut and shai shaked
 * @see bricker.brick_strategies.LifeStrategy
 */
public class FallingHeart extends GameObject {
    private static final float HEART_SIZE = 30f;
    private final Consumer<FallingHeart> onCollected;
    private final GameObject mainPaddle;
    public static final String FALLING_HEART_TAG = "fallingHeart";

    /**
     * Constructs a new FallingHeart.
     *
     * @param topLeftCorner The position of the top-left corner of the heart
     * @param renderable    The visual representation of the heart
     * @param onCollected   Callback function to execute when the heart is collected
     * @param mainPaddle    Reference to the main paddle (for collision detection)
     */
    public FallingHeart(Vector2 topLeftCorner, Renderable renderable,
                        Consumer<FallingHeart> onCollected, GameObject mainPaddle) {
        super(topLeftCorner, new Vector2(HEART_SIZE, HEART_SIZE), renderable);
        setTag(FALLING_HEART_TAG);
        this.onCollected = onCollected;
        this.mainPaddle = mainPaddle;
    }

    /**
     * Determines if this heart should collide with another object.
     * The heart only collides with the main paddle (not the extra paddle).
     *
     * @param other The other GameObject
     * @return true if should collide, false otherwise
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other == mainPaddle;
    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        onCollected.accept(this);
    }
}