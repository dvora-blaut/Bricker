package bricker.main;

import bricker.brick_strategies.*;
import bricker.gameobjects.*;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;
import java.awt.event.KeyEvent;

/**
 * The main class that controls the Bricker game.
 * It initializes the game objects and handles
 * game updates, win/lose conditions, and input.
 */
public class BrickerGameManager extends GameManager {
    private StrategyFactory strategyFactory;

    // Asset paths - constants
    private static final String BACKGROUND_IMAGE_PATH = "assets/DARK_BG2_small.jpeg";
    private static final String BALL_IMAGE_PATH = "assets/ball.png";
    private static final String PADDLE_IMAGE_PATH = "assets/paddle.png";
    private static final String BRICK_IMAGE_PATH = "assets/brick.png";
    private static final String HEART_IMAGE_PATH = "assets/heart.png";
    private static final String PUCK_IMAGE_PATH = "assets/mockBall.png";
    private static final String COLLISION_SOUND_PATH = "assets/blop.wav";
    private static final String EXPLOSION_SOUND_PATH = "assets/explosion.wav";

    // Ball constants
    private static final float BALL_SPEED = 150;
    private static final float BALL_INITIAL_POS = 0.5f;

    // Paddle constants
    private static final float PADDLE_Y = 30f;

    // Wall constants
    private static final float WALL_THICKNESS = 20f;

    // Brick constants
    private static final int DEFAULT_BRICK_ROWS = 7;
    private static final int DEFAULT_BRICK_COLS = 8;
    private static final float BRICK_HEIGHT = 15f;
    private static final float BRICK_SPACING = 5f;
    private static final float BRICK_START_Y = 20f;

    // Lives display constants
    private static final Vector2 LIVES_POSITION = new Vector2(10, 10);
    private static final int MAX_STRIKES = 3;
    private static final int ABSOLUTE_MAX_LIVES = 4;

    // Game objects
    private Ball ball;
    private Lives livesDisplay;
    private Vector2 windowDimensions;
    private WindowController windowController;
    private Counter bricksLeft;
    private UserInputListener inputListener;
    private String[] args;
    private int strikesLeft = MAX_STRIKES;
    private ImageReader imageReader;
    private SoundReader soundReader;
    private Renderable paddleImage;
    private Renderable ballImage;
    private Renderable heartImage;
    private Sound collisionSound;
    private GameObject mainPaddle;
    private Counter ballsInPlay;

    /**
     * Constructor for BrickerGameManager.
     *
     * @param windowTitle       Title of the window
     * @param windowDimensions  Initial window size
     * @param args              Optional command line arguments
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions, String[] args) {
        super(windowTitle, windowDimensions);
        this.windowDimensions = windowDimensions;
        this.args = args;
    }

    /**
     * Creates all game objects and sets up initial state.
     *
     * @param imageReader      used to load images
     * @param soundReader      used to load sounds
     * @param inputListener    Listener for user input
     * @param windowController Controller to manage window state
     */
    @Override
    public void initializeGame(ImageReader imageReader,
                               SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.windowController = windowController;
        this.inputListener = inputListener;
        this.imageReader = imageReader;
        this.soundReader = soundReader;
        this.ballsInPlay = new Counter(0);

        createBackground(imageReader);
        createBall(imageReader, soundReader);
        createPaddle(imageReader);  // user
        createWalls();
        createBricks(imageReader);
        createLives(imageReader);
        ExtraPaddleStrategy.resetExtraPaddle();
    }

    /**
     * Called every frame to update game state.
     *
     * @param deltaTime Time elapsed since the last frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        checkBallOutOfBounds();
        removeOutOfBoundsPucks();
        removeOutOfBoundsFallingHearts();
        removeExpiredExtraPaddles();
        handleWin();
    }

    /**
     * The main method of the program. Starts the Bricker game.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Vector2 windowDimensions = new Vector2(700, 500);
        BrickerGameManager game = new BrickerGameManager(
                "Bouncing Ball",
                windowDimensions,
                args
        );
        game.run();
    }

    /**
     * Creates the background image and adds it to the game.
     */
    private void createBackground(ImageReader imageReader) {
        Renderable backgroundImage = imageReader.readImage(BACKGROUND_IMAGE_PATH,
                false);
        GameObject background = new GameObject(Vector2.ZERO,
                new Vector2(windowDimensions.x(), windowDimensions.y()),
                backgroundImage);
        background.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        gameObjects().addGameObject(background, Layer.BACKGROUND);
    }

    /**
     * Creates the ball with random initial velocity.
     */
    private void createBall(ImageReader imageReader, SoundReader soundReader) {
        ballImage = imageReader.readImage(BALL_IMAGE_PATH, true);
        collisionSound = soundReader.readSound(COLLISION_SOUND_PATH );
        ball = new Ball(new Vector2(0,0), Ball.BALL_SIZE, ballImage, collisionSound);

        resetBall();
        gameObjects().addGameObject(ball);
    }

    /**
     * Creates a paddle.
     */
    private GameObject createPaddle(ImageReader imageReader) {
        paddleImage = imageReader.readImage(PADDLE_IMAGE_PATH ,
                false);

        mainPaddle = new Paddle(Vector2.ZERO, Paddle.PADDLE_SIZE, paddleImage,
                inputListener, windowDimensions);
        // Position the paddle
        float y = windowDimensions.y() - PADDLE_Y;

        mainPaddle.setCenter(new Vector2(windowDimensions.x() / 2, y));
        gameObjects().addGameObject(mainPaddle);

        return mainPaddle;
    }

    /**
     * Creates static walls to bound the play area.
     */
    private void createWalls() {
        GameObject topWall = new GameObject(new Vector2(0, 0),
                new Vector2(windowDimensions.x(), WALL_THICKNESS), null);
        gameObjects().addGameObject(topWall, Layer.STATIC_OBJECTS);

        GameObject leftWall = new GameObject(new Vector2(0, 0),
                new Vector2(WALL_THICKNESS, windowDimensions.y()), null);
        gameObjects().addGameObject(leftWall, Layer.STATIC_OBJECTS);

        GameObject rightWall = new GameObject(new Vector2(windowDimensions.x() - WALL_THICKNESS, 0),
                new Vector2(WALL_THICKNESS, windowDimensions.y()), null);
        gameObjects().addGameObject(rightWall, Layer.STATIC_OBJECTS);
    }

    /**
     * Creates the grid of bricks based on default or command line arguments.
     */
    private void createBricks(ImageReader imageReader) {
        Renderable brickImage = imageReader.readImage(BRICK_IMAGE_PATH, false);
        heartImage = imageReader.readImage(HEART_IMAGE_PATH, true);
        Renderable puckImage = imageReader.readImage(PUCK_IMAGE_PATH, true);
        Sound explosionSound = soundReader.readSound(EXPLOSION_SOUND_PATH);

        int rows = DEFAULT_BRICK_ROWS;
        int cols = DEFAULT_BRICK_COLS;

        if (args != null && args.length == 2) {
            cols = Integer.parseInt(args[0]);
            rows = Integer.parseInt(args[1]);
        }

        // Calculate the width of each brick based on available window width and spacing
        float availableWidth = windowDimensions.x() - 2 * WALL_THICKNESS;
        float brickWidth = (availableWidth - (cols + 1) * BRICK_SPACING) / cols;

        bricksLeft = new Counter(rows * cols);

        strategyFactory = new StrategyFactory(gameObjects(), bricksLeft, puckImage, paddleImage,
                heartImage, collisionSound, explosionSound, inputListener, windowDimensions,
                this::collectHeart, mainPaddle, ballsInPlay);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                // Calculate the top-left position of the brick
                Vector2 brickPos = new Vector2(
                        WALL_THICKNESS + BRICK_SPACING + col * (brickWidth + BRICK_SPACING),
                        BRICK_START_Y + row * (BRICK_HEIGHT + BRICK_SPACING)
                );
                CollisionStrategy brickStrategy = strategyFactory.pickStrategy();
                Brick brick = new Brick(brickPos, new Vector2(brickWidth, BRICK_HEIGHT),
                        brickImage, row, col, brickStrategy);
                gameObjects().addGameObject(brick, Layer.DEFAULT);
            }
        }
    }

    /**
     * Creates the lives display with hearts and numeric counter.
     */
    private void createLives(ImageReader imageReader) {
        Renderable heartImage = imageReader.readImage(HEART_IMAGE_PATH, true);
        livesDisplay = new Lives(LIVES_POSITION, ABSOLUTE_MAX_LIVES, MAX_STRIKES, heartImage);
        GameObject[] hearts = livesDisplay.getHearts();
        // Add each heart to the game in the UI layer
        for(int i = 0; i < hearts.length; i++) {
            gameObjects().addGameObject(hearts[i], Layer.UI);
        }
        // Add the numeric text object
        gameObjects().addGameObject(livesDisplay.getTextObject(), Layer.UI);
        livesDisplay.updateDisplay(strikesLeft, heartImage);
    }


    /**
     * Checks if all balls have fallen below the screen or gone out of play.
     * Uses the ballsInPlay counter to track active balls without iterating objects.
     */
    private void checkBallOutOfBounds() {
        // Check if main ball is out of bounds
        if (ball.getCenter().y() > windowDimensions.y()) {
            ballsInPlay.decrement();
            outOfBounds();
            return;
        }

        // If no balls are in play (all pucks and main ball are gone), handle out of bounds
        if (ballsInPlay.value() <= 0) {
            outOfBounds();
        }
    }

    /**
     * Removes pucks that have fallen below the screen.
     */
    private void removeOutOfBoundsPucks() {
        for (GameObject obj : gameObjects()) {
            if (obj.getTag().equals(Puck.PUCK_TAG) && obj.getCenter().y() > windowDimensions.y()) {
                gameObjects().removeGameObject(obj);
                ballsInPlay.decrement();
            }
        }
    }

    /**
     * Removes falling hearts that have fallen below the screen.
     */
    private void removeOutOfBoundsFallingHearts() {
        for (GameObject obj : gameObjects()) {
            if (obj.getTag().equals(FallingHeart.FALLING_HEART_TAG) && obj.getCenter().y() > windowDimensions.y()) {
                gameObjects().removeGameObject(obj);
            }
        }
    }

    /**
     * Removes extra paddles that have reached their maximum hit count.
     */
    private void removeExpiredExtraPaddles() {
        for (GameObject obj : gameObjects()) {
            if (obj.getTag().equals(ExtraPaddle.EXTRA_PADDLE_TAG)) {
                ExtraPaddle extraPaddle = (ExtraPaddle) obj;
                if (extraPaddle.shouldBeRemoved()) {
                    gameObjects().removeGameObject(extraPaddle);
                }
            }
        }
    }

    /**
     * Handles a collected heart power-up.
     */
    private void collectHeart(FallingHeart heart) {
        if (strikesLeft < ABSOLUTE_MAX_LIVES) {
            strikesLeft++;
            livesDisplay.updateDisplay(strikesLeft, heartImage);
        }
        gameObjects().removeGameObject(heart);
    }

    /**
     * Handles the scenario where the ball goes out of bounds.
     * Decreases strikes left, updates the lives display, and resets the ball or ends the game.
     */
    private void outOfBounds() {
        strikesLeft--;
        livesDisplay.updateDisplay(strikesLeft, heartImage);
        if (strikesLeft > 0) {
            resetBall();
        } else {
            gameOver();
        }
    }

    /**
     * Resets the ball to the center of the screen and assigns it a random velocity direction.
     */
    private void resetBall() {
        ball.setCenter(windowDimensions.mult(BALL_INITIAL_POS));

        // Randomize horizontal and vertical direction
        float vx = BALL_SPEED;
        float vy = BALL_SPEED;
        if (Math.random() < 0.5){
            vx *= -1;
        }
        if (Math.random() < 0.5){
            vy *= -1;
        }

        ball.setVelocity(new Vector2(vx, vy));

        // Ensure the counter reflects the ball is back in play
        ballsInPlay.increment();
    }

    /**
     * Handles the game over scenario.
     * Prompts the player to restart or close the game.
     */
    private void gameOver() {
        String prompt = "You lose! Play again?";
        if (windowController.openYesNoDialog(prompt)) {
            strikesLeft = MAX_STRIKES;
            windowController.resetGame();
        } else {
            windowController.closeWindow();
        }
    }

    /**
     * Checks if the player has won the game
     * winning - all bricks destroyed or W key pressed.
     * Prompts the player to restart or close the game.
     */
    private void handleWin() {
        if (bricksLeft.value() == 0 || inputListener.isKeyPressed(KeyEvent.VK_W)) {
            String prompt = "You win! Play again?";
            if (windowController.openYesNoDialog(prompt)) {
                strikesLeft = MAX_STRIKES;
                windowController.resetGame();
            } else {
                windowController.closeWindow();
            }
        }
    }
}