package bricker.brick_strategies;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.util.Counter;

/**
 * BasicCollisionStrategy implements the CollisionStrategy interface.
 * removes the brick from the game upon collision
 * and decrements the counter that tracks remaining bricks.
 */
public class BasicCollisionStrategy implements CollisionStrategy {
    private final GameObjectCollection gameObjects;
    private final Counter bricksLeft;

    /**
     * Constructs a new BasicCollisionStrategy.
     *
     * @param gameObjects Reference to the game's object collection.
     * @param bricksLeft  Counter that keeps track of how many bricks are left.
     */
    public BasicCollisionStrategy(GameObjectCollection gameObjects, Counter bricksLeft) {
        this.gameObjects = gameObjects;
        this.bricksLeft = bricksLeft;
    }

    /**
     * Called when a collision occurs with a brick.
     * Removes the brick from the game and decrements the remaining bricks counter.
     *
     * @param thisObj  The brick that was hit.
     * @param otherObj The ball.
     */
    @Override
    public void onCollision(GameObject thisObj, GameObject otherObj) {
        boolean removed = gameObjects.removeGameObject(thisObj);
        if (removed) {
            bricksLeft.decrement();
        }
    }
}
