package bricker.brick_strategies;

import bricker.gameobjects.FallingHeart;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.function.Consumer;

/**
 * Drops a heart that grants an extra life when collected by the paddle.
 * When a brick with this strategy is hit, a FallingHeart object is spawned
 * at the brick's center position that falls downward at constant speed.
 * The heart can only be collected by the main paddle.
 *
 * @author dvora blaut and shai shaked
 * @see AdvancedStrategyDecorator
 * @see FallingHeart
 */
public class LifeStrategy extends AdvancedStrategyDecorator {
    private static final float HEART_SPEED = 100f;
    private final GameObjectCollection gameObjects;
    private final Renderable heartRenderable;
    private final Consumer<FallingHeart> onHeartCollected;
    private final GameObject mainPaddle;

    /**
     * Constructs a new LifeStrategy.
     *
     * @param decoratedStrategy  The base collision strategy to decorate
     * @param gameObjects        The collection of all game objects
     * @param heartRenderable    The visual representation for the falling heart
     * @param onHeartCollected   Callback function to execute when heart is collected
     * @param mainPaddle         Reference to the main paddle
     */
    public LifeStrategy(CollisionStrategy decoratedStrategy,
                        GameObjectCollection gameObjects,
                        Renderable heartRenderable,
                        Consumer<FallingHeart> onHeartCollected, GameObject mainPaddle) {
        super(decoratedStrategy);
        this.gameObjects = gameObjects;
        this.heartRenderable = heartRenderable;
        this.onHeartCollected = onHeartCollected;
        this.mainPaddle = mainPaddle;
    }

    @Override
    protected void onAdditionalCollision(GameObject thisObj, GameObject otherObj) {
        FallingHeart heart = new FallingHeart(
                thisObj.getCenter(),
                heartRenderable,
                onHeartCollected,
                mainPaddle
        );
        heart.setVelocity(new Vector2(0, HEART_SPEED));
        gameObjects.addGameObject(heart, Layer.DEFAULT);
    }
}