package bricker.brick_strategies;

import danogl.GameObject;

import java.util.Objects;

/**
 * A strategy that combines two collision strategies while ensuring the base
 * brick-removal logic is executed only once.
 * The primary strategy includes brick removal logic, while the secondary
 * strategy is typically decorated with NoOpCollisionStrategy to prevent
 * duplicate removal.
 *
 * @author dvora blaut and shai shaked
 * @see CollisionStrategy
 * @see NoOpCollisionStrategy
 */
public class DoubleStrategy implements CollisionStrategy {
    private final CollisionStrategy primaryStrategy;
    private final CollisionStrategy secondaryStrategy;

    /**
     * Constructs a new DoubleStrategy that combines two collision strategies.
     *
     * @param primaryStrategy   The primary strategy that includes brick removal logic
     * @param secondaryStrategy The secondary strategy for additional behavior
     */
    public DoubleStrategy(CollisionStrategy primaryStrategy,
                          CollisionStrategy secondaryStrategy) {
        this.primaryStrategy = Objects.requireNonNull(primaryStrategy);
        this.secondaryStrategy = Objects.requireNonNull(secondaryStrategy);
    }

    @Override
    public void onCollision(GameObject thisObj, GameObject otherObj) {
        primaryStrategy.onCollision(thisObj, otherObj);
        secondaryStrategy.onCollision(thisObj, otherObj);
    }
}