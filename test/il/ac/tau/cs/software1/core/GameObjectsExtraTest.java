package il.ac.tau.cs.software1.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.pacman.PacmanBonus;
import il.ac.tau.cs.software1.pacman.PacmanBonusCherry;
import il.ac.tau.cs.software1.pacman.PacmanBonusDot;
import il.ac.tau.cs.software1.pacman.PacmanGameObject;
import il.ac.tau.cs.software1.pacman.PacmanGridComponent;
import il.ac.tau.cs.software1.pacman.PacmanObstacle;

/*
 * Edge cases for Question 13 (GameObjects.findAll), in addition to GameObjectsTest.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class GameObjectsExtraTest {

    private final PacmanObstacle wall = new PacmanObstacle(new PacmanGridComponent(0, 0));
    private final PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(1, 0));
    private final PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(2, 0));

    @Test
    void q13_subclassesAreFoundInTheOriginalOrder() {
        // List.of creates a list that cannot be changed
        List<PacmanGameObject> objects = List.of(cherry, wall, dot);

        List<PacmanBonus> bonuses = GameObjects.findAll(objects, PacmanBonus.class);

        assertEquals(List.of(cherry, dot), bonuses);
    }

    @Test
    void q13_newListEvenWhenEverythingMatches() {
        List<GameObject> objects = new ArrayList<>(List.of(wall, dot));

        List<GameObject> found = GameObjects.findAll(objects, GameObject.class);
        assertNotSame(objects, found);

        // Later changes to the given list do not affect the result
        objects.clear();
        assertEquals(List.of(wall, dot), found);
    }

    @Test
    void q13_anObjectThatAppearsTwiceIsFoundTwice() {
        List<PacmanGameObject> objects = List.of(dot, wall, dot);

        assertEquals(List.of(dot, dot), GameObjects.findAll(objects, PacmanBonusDot.class));
    }

    @Test
    void q13_acceptsAListOfAMoreSpecificType() {
        List<PacmanBonusDot> dots = List.of(dot);

        assertEquals(List.of(dot), GameObjects.findAll(dots, PacmanGameObject.class));
        assertEquals(List.of(), GameObjects.findAll(dots, PacmanObstacle.class));
    }
}
