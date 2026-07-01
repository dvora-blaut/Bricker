package bricker.brick_strategies;

import danogl.GameObject;

/**
 * Interface defining a strategy for handling collisions with bricks.
 * Different strategies can implement custom behavior when a brick is hit.
 */
public interface CollisionStrategy {
    /**
     * Called when a collision occurs with a brick.
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The object that collided with the brick.
     */
    void onCollision(GameObject thisObj, GameObject otherObj);

}
