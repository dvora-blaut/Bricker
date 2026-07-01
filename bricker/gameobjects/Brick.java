package bricker.gameobjects;

import bricker.brick_strategies.CollisionStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A Brick represents a static game object in the grid.
 * It keeps track of its row and column in the game grid.
 */
public class Brick extends GameObject {

    private final int row;
    private final int col;
    private final CollisionStrategy collisionStrategy;
    private boolean collisionHandled = false;
    public static final String BRICK_TAG = "brick";

    /**
     * Constructor for a Brick.
     *
     * @param topLeftCorner Position of the brick in screen coordinates.
     * @param dimensions Width and height of the brick.
     * @param renderable Renderable representing the brick.
     * @param row Row index of the brick in the grid.
     * @param col Column index of the brick in the grid.
     * @param collisionStrategy Strategy to handle what happens when the brick is hit.
     */
    public Brick(Vector2 topLeftCorner, Vector2 dimensions,
                 Renderable renderable, int row, int col,
                 CollisionStrategy collisionStrategy) {
        super(topLeftCorner, dimensions, renderable);
        setTag(BRICK_TAG);
        this.row = row;
        this.col = col;
        this.collisionStrategy = collisionStrategy;
    }

    /**
     * Called when another GameObject collides with this brick.
     * Empty implementation for now.
     *
     * @param other The GameObject that collided with this brick.
     * @param collision Collision information.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (collisionHandled) {
            return;
        }
        collisionHandled = true;
        collisionStrategy.onCollision(this, other);
    }

    /**
     * Returns the row position of this brick in the game grid.
     *
     * @return Row index of the brick
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column position of this brick in the game grid.
     *
     * @return Column index of the brick
     */
    public int getCol() {
        return col;
    }

    /**
     * Checks if this brick has already handled a collision.
     *
     * @return true if collision was already handled, false otherwise
     */
    public boolean isCollisionHandled() {
        return collisionHandled;
    }
}
