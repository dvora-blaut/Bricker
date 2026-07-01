package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import java.awt.event.KeyEvent;

/**
 * Represents a paddle controlled by the user in the Bricker game.
 * The paddle moves horizontally according to keyboard input
 * and is constrained to stay within the window bounds.
 */
public class Paddle extends GameObject {
    /** The default size of the paddle */
    public static final Vector2 PADDLE_SIZE = new Vector2(100, 15);

    private static final float MOVEMENT_SPEED = 300;
    private final UserInputListener inputListener;
    private final Vector2 windowDimensions;

    /**
     * Constructs a new Paddle instance.
     *
     * @param topLeftCorner   The initial top-left corner position of the paddle in window coordinates.
     * @param dimensions      Width and height of the paddle in window coordinates.
     * @param renderable      The visual representation of the paddle.
     * @param inputListener   Listener used to detect keyboard input from the user.
     * @param windowDimensions dimensions of the window.
     */
    public Paddle(Vector2 topLeftCorner, Vector2 dimensions,
                  Renderable renderable, UserInputListener inputListener,
                  Vector2 windowDimensions) {
        super(topLeftCorner, dimensions, renderable);
        this.inputListener = inputListener;
        this.windowDimensions = windowDimensions;
    }

    /**
     * Updates the paddle's position every frame based on user input.
     * The paddle remains inside the bounds of the window.
     *
     * @param deltaTime Time elapsed since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        Vector2 movementDir = Vector2.ZERO;
        // Determine movement direction based on keyboard input
        if(inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            movementDir = movementDir.add(Vector2.LEFT);
        }
        if(inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            movementDir = movementDir.add(Vector2.RIGHT);
        }
        setVelocity(movementDir.mult(MOVEMENT_SPEED));

        // Ensure paddle stays in the window
        Vector2 topLeft = getTopLeftCorner();
        Vector2 dimensions = getDimensions();
        if(topLeft.x() < 0) {
            setTopLeftCorner(new Vector2(0, topLeft.y()));
        }
        if(topLeft.x() + dimensions.x() > windowDimensions.x()) {
            setTopLeftCorner(new Vector2(windowDimensions.x() - dimensions.x(), topLeft.y()));
        }
    }
}

