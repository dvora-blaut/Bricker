package bricker.brick_strategies;

import bricker.gameobjects.ExtraPaddle;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Spawns an additional controllable paddle when the brick is hit.
 * Only one extra paddle can exist in the game at a time.
 * Uses a static flag to prevent multiple instances from being created
 * even when multiple bricks with this strategy are hit simultaneously.
 * The extra paddle disappears after being hit 4 times.
 *
 * @author dvora blaut and shai shaked
 * @see AdvancedStrategyDecorator
 * @see ExtraPaddle
 */
public class ExtraPaddleStrategy extends AdvancedStrategyDecorator {
    private static boolean extraPaddleExists = false;
    private final GameObjectCollection gameObjects;
    private final Renderable paddleImage;
    private final UserInputListener inputListener;
    private final Vector2 windowDimensions;
    private static final float SCREEN_CENTER_RATIO = 0.5f;

    /**
     * Constructs a new ExtraPaddleStrategy.
     *
     * @param decoratedStrategy The base collision strategy to decorate
     * @param gameObjects       The collection of all game objects
     * @param paddleImage       The visual representation for the extra paddle
     * @param inputListener     The input listener for keyboard control
     * @param windowDimensions  The dimensions of the game window
     */
    public ExtraPaddleStrategy(CollisionStrategy decoratedStrategy,
                               GameObjectCollection gameObjects,
                               Renderable paddleImage,
                               UserInputListener inputListener,
                               Vector2 windowDimensions) {
        super(decoratedStrategy);
        this.gameObjects = gameObjects;
        this.paddleImage = paddleImage;
        this.inputListener = inputListener;
        this.windowDimensions = windowDimensions;
    }

    @Override
    protected void onAdditionalCollision(GameObject thisObj, GameObject otherObj) {
        // If flag says paddle exists, verify it's still in the game
        if (extraPaddleExists) {
            boolean stillExists = false;
            for (GameObject obj : gameObjects) {
                if (obj.getTag().equals(ExtraPaddle.EXTRA_PADDLE_TAG)) {
                    stillExists = true;
                    break;
                }
            }
            if (stillExists) {
                return;  // Extra paddle still active
            }
            // Paddle was removed, reset flag
            extraPaddleExists = false;
        }

        // Create new extra paddle
        ExtraPaddle paddle = new ExtraPaddle(Vector2.ZERO, ExtraPaddle.EXTRA_PADDLE_SIZE,
                paddleImage, inputListener, windowDimensions);
        float y = windowDimensions.y() * SCREEN_CENTER_RATIO;
        paddle.setCenter(new Vector2(windowDimensions.x() * SCREEN_CENTER_RATIO, y));
        gameObjects.addGameObject(paddle);
        extraPaddleExists = true;  // Set flag immediately
    }

    public static void resetExtraPaddle() {
        extraPaddleExists = false;
    }
}