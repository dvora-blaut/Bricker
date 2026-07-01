package bricker.brick_strategies;

import bricker.gameobjects.Brick;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.Sound;
import danogl.util.Counter;

/**
 * Removes neighbouring bricks around the impacted brick to simulate an
 * explosion.
 * When a brick with this strategy is hit, it plays an explosion sound and
 * triggers the collision of all orthogonally adjacent bricks (not diagonal).
 * If neighboring bricks have special strategies, those are also activated,
 * creating potential chain reactions.
 *
 * @author dvora blaut and shai shaked
 * @see AdvancedStrategyDecorator
 * @see Brick
 */
public class ExplodingBrickStrategy extends AdvancedStrategyDecorator {
    private final GameObjectCollection gameObjects;
    private final Sound explosionSound;

    /**
     * Constructs a new ExplodingBrickStrategy.
     *
     * @param decoratedStrategy The base collision strategy to decorate
     * @param gameObjects       The collection of all game objects
     * @param explosionSound1   The sound to play when explosion occurs
     */
    public ExplodingBrickStrategy(CollisionStrategy decoratedStrategy,
                                  GameObjectCollection gameObjects, Sound explosionSound1) {
        super(decoratedStrategy);
        this.gameObjects = gameObjects;
        this.explosionSound = explosionSound1;
    }

    @Override
    protected void onAdditionalCollision(GameObject thisObj, GameObject otherObj) {
        if (!thisObj.getTag().equals(Brick.BRICK_TAG)) {
            return;
        }

        explosionSound.play();
        for (GameObject obj : gameObjects) {
            if (obj.getTag().equals(Brick.BRICK_TAG) && obj != thisObj) {
                Brick brick = (Brick) obj;
                Brick origin = (Brick) thisObj;
                if (!brick.isCollisionHandled()) {
                    int rowDiff = Math.abs(brick.getRow() - origin.getRow());
                    int colDiff = Math.abs(brick.getCol() - origin.getCol());
                    if (rowDiff + colDiff == 1) {
                        brick.onCollisionEnter(otherObj, null);
                    }
                }
            }
        }
    }
}