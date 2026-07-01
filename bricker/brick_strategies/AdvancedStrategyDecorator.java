package bricker.brick_strategies;

import danogl.GameObject;

/**
 * Abstract decorator for collision strategies that adds extra behaviour on top
 * of a base {@link CollisionStrategy} without altering the original API.
 * Uses the Decorator pattern to allow composition of multiple behaviors.
 * Subclasses implement onAdditionalCollision() to define their special behavior
 * while the base strategy handles brick removal.
 *
 * @author dvora blaut and shai shaked
 * @see CollisionStrategy
 */
public abstract class AdvancedStrategyDecorator implements CollisionStrategy {
    /** The base collision strategy being decorated */
    protected final CollisionStrategy decoratedStrategy;

    /**
     * Constructs a new AdvancedStrategyDecorator.
     *
     * @param decoratedStrategy The base collision strategy to decorate
     */
    protected AdvancedStrategyDecorator(CollisionStrategy decoratedStrategy) {
        this.decoratedStrategy = decoratedStrategy;
    }

    @Override
    public final void onCollision(GameObject thisObj, GameObject otherObj) {
        decoratedStrategy.onCollision(thisObj, otherObj);
        onAdditionalCollision(thisObj, otherObj);
    }

    /**
     * Hook for subclasses to inject extra behaviour after the base collision
     * strategy has executed.
     *
     * @param thisObj  The brick that was collided with
     * @param otherObj The object that collided with the brick
     */
    protected abstract void onAdditionalCollision(GameObject thisObj, GameObject otherObj);
}