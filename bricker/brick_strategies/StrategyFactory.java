package bricker.brick_strategies;

import bricker.gameobjects.FallingHeart;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;
import java.util.function.Consumer;

/**
 * Factory for creating collision strategies.
 * Centralizes strategy creation logic and handles random strategy selection.
 */
public class StrategyFactory {
    private static final int STRATEGY_ROLL_MAX = 10;
    private static final int ROLL_DOUBLE = 0;
    private static final int ROLL_PUCKS = 1;
    private static final int ROLL_EXTRA_PADDLE = 2;
    private static final int ROLL_LIFE = 3;
    private static final int ROLL_EXPLODING = 4;
    private static final int MAX_NESTING_DEPTH = 2;

    private final GameObjectCollection gameObjects;
    private final Counter bricksLeft;
    private final Renderable puckImage;
    private final Renderable paddleImage;
    private final Renderable heartImage;
    private final Sound collisionSound;
    private final Sound explosionSound;
    private final UserInputListener inputListener;
    private final Vector2 windowDimensions;
    private final Consumer<FallingHeart> onHeartCollected;
    private final GameObject mainPaddle;
    private final Counter ballsInPlay;
    private final Random random = new Random();

    /**
     * Constructs a new StrategyFactory.
     */
    public StrategyFactory(GameObjectCollection gameObjects,
                           Counter bricksLeft,
                           Renderable puckImage,
                           Renderable paddleImage,
                           Renderable heartImage,
                           Sound collisionSound,
                           Sound explosionSound,
                           UserInputListener inputListener,
                           Vector2 windowDimensions,
                           Consumer<FallingHeart> onHeartCollected,
                           GameObject mainPaddle,
                           Counter ballsInPlay) {
        this.gameObjects = gameObjects;
        this.bricksLeft = bricksLeft;
        this.puckImage = puckImage;
        this.paddleImage = paddleImage;
        this.heartImage = heartImage;
        this.collisionSound = collisionSound;
        this.explosionSound = explosionSound;
        this.inputListener = inputListener;
        this.windowDimensions = windowDimensions;
        this.onHeartCollected = onHeartCollected;
        this.mainPaddle = mainPaddle;
        this.ballsInPlay = ballsInPlay;
    }

    /**
     * Randomly picks a collision strategy for a brick.
     */
    public CollisionStrategy pickStrategy() {
        return pickStrategyRecursive(0);
    }

    private CollisionStrategy pickStrategyRecursive(int depth) {
        CollisionStrategy basic = new BasicCollisionStrategy(gameObjects, bricksLeft);
        int roll = random.nextInt(STRATEGY_ROLL_MAX);

        if (roll == ROLL_DOUBLE && depth < MAX_NESTING_DEPTH) {
            StrategyType first = randomAdvancedType(true);
            StrategyType second = randomAdvancedType(true);
            CollisionStrategy primary = createStrategyRecursive(first, basic, depth + 1);
            CollisionStrategy secondary = createStrategyRecursive(second,
                    new NoOpCollisionStrategy(), depth + 1);
            return new DoubleStrategy(primary, secondary);
        }

        if (roll == ROLL_PUCKS) return createStrategy(StrategyType.PUCKS, basic);
        if (roll == ROLL_EXTRA_PADDLE) return createStrategy(StrategyType.EXTRA_PADDLE, basic);
        if (roll == ROLL_LIFE) return createStrategy(StrategyType.LIFE, basic);
        if (roll == ROLL_EXPLODING) return createStrategy(StrategyType.EXPLODING, basic);

        return basic;
    }

    private CollisionStrategy createStrategyRecursive(StrategyType type,
                                                      CollisionStrategy base,
                                                      int depth) {
        if (type == StrategyType.DOUBLE && depth < MAX_NESTING_DEPTH) {
            StrategyType first = randomAdvancedType(true);
            StrategyType second = randomAdvancedType(true);
            CollisionStrategy primary = createStrategyRecursive(first, base, depth + 1);
            CollisionStrategy secondary = createStrategyRecursive(second,
                    new NoOpCollisionStrategy(), depth + 1);
            return new DoubleStrategy(primary, secondary);
        }

        if (type == StrategyType.DOUBLE) {
            StrategyType[] nonDouble = {StrategyType.PUCKS, StrategyType.EXTRA_PADDLE,
                    StrategyType.LIFE, StrategyType.EXPLODING};
            type = nonDouble[random.nextInt(nonDouble.length)];
        }

        return createStrategy(type, base);
    }

    private CollisionStrategy createStrategy(StrategyType type, CollisionStrategy base) {
        return switch (type) {
            case PUCKS -> new ExtraBallStrategy(base, gameObjects, puckImage,
                    collisionSound, ballsInPlay);
            case EXTRA_PADDLE -> new ExtraPaddleStrategy(base, gameObjects, paddleImage,
                    inputListener, windowDimensions);
            case LIFE -> new LifeStrategy(base, gameObjects, heartImage,
                    onHeartCollected, mainPaddle);
            case EXPLODING -> new ExplodingBrickStrategy(base, gameObjects, explosionSound);
            default -> base;
        };
    }

    private StrategyType randomAdvancedType(boolean includeDouble) {
        StrategyType[] types;
        if (includeDouble) {
            types = new StrategyType[]{StrategyType.PUCKS, StrategyType.EXTRA_PADDLE,
                    StrategyType.LIFE, StrategyType.EXPLODING, StrategyType.DOUBLE};
        } else {
            types = new StrategyType[]{StrategyType.PUCKS, StrategyType.EXTRA_PADDLE,
                    StrategyType.LIFE, StrategyType.EXPLODING};
        }
        return types[random.nextInt(types.length)];
    }
}