package bricker.brick_strategies;

import danogl.GameObject;

/**
 * A collision strategy that performs no action.
 * Useful as a placeholder when additional behaviours should be triggered
 * without repeating the base collision handling.
 * Implements the Null Object Pattern to satisfy the CollisionStrategy interface
 * without performing any operations.
 *
 * @author dvora blaut and shai shaked
 * @see CollisionStrategy
 * @see DoubleStrategy
 */
public class NoOpCollisionStrategy implements CollisionStrategy {

    /**
     * Performs no action on collision. This method is intentionally empty
     * and serves as a no-operation placeholder.
     *
     * @param thisObj  The object that was collided with (ignored)
     * @param otherObj The object that initiated the collision (ignored)
     */
    @Override
    public void onCollision(GameObject thisObj, GameObject otherObj) {
        // intentionally left blank
    }
}