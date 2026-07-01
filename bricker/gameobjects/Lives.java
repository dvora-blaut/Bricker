package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import java.awt.Color;

/**
 * LivesDisplay shows the remaining lives as hearts and a number.
 */
public class Lives {

    private static final Color COLOR_GOOD = Color.GREEN;
    private static final Color COLOR_WARNING = Color.YELLOW;
    private static final Color COLOR_DANGER = Color.RED;
    private static final int WARNING_LIVES = 2;
    private static final int DANGER_LIVES = 1;
    private static final float HEART_SIZE = 30f;
    private static final float HEART_SPACING = 30f;
    private static final float TEXT_OFFSET_Y = 40f;
    private static final Vector2 TEXT_SIZE = new Vector2(50, 50);

    private final GameObject[] hearts;
    private final GameObject textObject;
    private final TextRenderable textRenderable;

    /**
     * Constructs a Lives display with graphical hearts and numeric counter.
     *
     * @param topLeft      Top-left position where the lives display should start.
     * @param maxLives     number of hearts to display.
     * @param startingLives Initial number of lives for numeric display.
     * @param heartImage  heart image.
     */
    public Lives(Vector2 topLeft, int maxLives, int startingLives, Renderable heartImage) {
        // Create heart objects
        hearts = new GameObject[maxLives];
        for (int i = 0; i < maxLives; i++) {
            Vector2 heartPos = topLeft.add(new Vector2(i * HEART_SPACING, 0));
            hearts[i] = new GameObject(heartPos, new Vector2(HEART_SIZE, HEART_SIZE), heartImage);
        }

        // display current lives (num)
        textRenderable = new TextRenderable(Integer.toString(startingLives));
        textObject = new GameObject(topLeft.add(new Vector2(0, TEXT_OFFSET_Y)),
                TEXT_SIZE, textRenderable);
    }

    /**
     * Updates the display to show the current number and color of lives.
     * Hides hearts beyond the current life count.
     *
     * @param currentLives Current number of lives to display
     * @param heartImage   The renderable to use for visible hearts
     */
    public void updateDisplay(int currentLives, Renderable heartImage) {
        for (int i = 0; i < hearts.length; i++) {
            if (i < currentLives) {
                hearts[i].renderer().setRenderable(heartImage);
            } else {
                hearts[i].renderer().setRenderable(null);
            }
        }
        textRenderable.setString(Integer.toString(currentLives));
        if (currentLives <= DANGER_LIVES) {
            textRenderable.setColor(COLOR_DANGER);
        } else if (currentLives <= WARNING_LIVES) {
            textRenderable.setColor(COLOR_WARNING);
        } else {
            textRenderable.setColor(COLOR_GOOD);
        }
    }

    /**
     * Returns the array of heart GameObjects.
     *
     * @return Array of hearts.
     */
    public GameObject[] getHearts() {
        return hearts;
    }

    /**
     * Returns the GameObject representing the numeric lives display.
     *
     * @return Numeric lives GameObject.
     */
    public GameObject getTextObject() {
        return textObject;
    }
}
