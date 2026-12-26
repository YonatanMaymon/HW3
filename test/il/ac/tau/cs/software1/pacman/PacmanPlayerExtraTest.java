package il.ac.tau.cs.software1.pacman;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.inventory.Inventory;
import il.ac.tau.cs.software1.inventory.InventoryComponent;

/*
 * Edge cases for Question 12 (the inventory of the player), in addition to PacmanComponentsTest.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class PacmanPlayerExtraTest {

    private final PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));

    private static PacmanBonusDot dot() {
        return new PacmanBonusDot(new PacmanGridComponent(1, 1));
    }

    private static PacmanBonusCherry cherry() {
        return new PacmanBonusCherry(new PacmanGridComponent(1, 1));
    }

    private Inventory inventory() {
        return player.getComponent(InventoryComponent.class).getInventory();
    }

    private void assertCollected(int count, float weight, int score) {
        assertEquals(count, inventory().getCurrentCount(), "the number of items");
        assertEquals(weight, inventory().getTotalWeight(), "the total weight");
        assertEquals(score, player.getScore(), "the score");
    }

    @Test
    void q12_theFieldAndTheGetterWereRemoved() {
        for (Field field : PacmanPlayer.class.getDeclaredFields()) {
            assertNotEquals(InventoryComponent.class, field.getType(),
                    "PacmanPlayer still has the field " + field.getName());
        }
        for (Method method : PacmanPlayer.class.getMethods()) {
            assertNotEquals("getInventoryComponent", method.getName(),
                    "PacmanPlayer still has the method getInventoryComponent");
        }
    }

    @Test
    void q12_fiveCherriesFillTheInventory() {
        for (int i = 0; i < 6; i++) {
            player.onHit(cherry());
        }
        assertCollected(5, 10.0f, 150);
    }

    @Test
    void q12_aCherryThatIsTooHeavyIsLeftButADotStillFits() {
        for (int i = 0; i < 9; i++) {
            player.onHit(dot());
        }

        PacmanBonusCherry tooHeavy = cherry();
        float x = tooHeavy.getTransformComponent().position.x;
        float y = tooHeavy.getTransformComponent().position.y;
        player.onHit(tooHeavy);

        assertCollected(9, 9.0f, 90);
        assertEquals(x, tooHeavy.getTransformComponent().position.x);
        assertEquals(y, tooHeavy.getTransformComponent().position.y);
        assertFalse(tooHeavy.getShouldDelete());

        player.onHit(dot());
        assertCollected(10, 10.0f, 100);
    }

    @Test
    void q12_onHitUsesTheComponentOfThePlayer() {
        player.getComponent(InventoryComponent.class).setMaxWeight(2.0f);

        player.onHit(cherry());
        player.onHit(dot());

        assertCollected(1, 2.0f, 30);
    }

    @Test
    void q12_wallsAreNotCollected() {
        player.onHit(new PacmanObstacle(new PacmanGridComponent(1, 1)));
        assertCollected(0, 0.0f, 0);
    }

    @Test
    void q12_playersDoNotShareAnInventory() {
        PacmanPlayer other = new PacmanPlayer(new PacmanGridComponent(2, 2));
        other.onHit(dot());

        assertCollected(0, 0.0f, 0);
        assertEquals(10, other.getScore());
    }
}
