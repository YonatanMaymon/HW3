package il.ac.tau.cs.software1.core;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import il.ac.tau.cs.software1.components.IComponent;
import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.components.TransformComponent;

/*
 * Edge cases for Question 11 (addComponent and getComponent), in addition to GameObjectTest.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class GameObjectExtraTest {

    private static class Crate extends GameObject {
        @Override
        public void update() {
        }
    }

    // A component type that is an interface, with two unrelated implementations
    private interface Breakable extends IComponent {
    }

    private static class Glass implements Breakable {
    }

    private static class Wood implements Breakable {
    }

    @Test
    void q11_firstOfSeveralComponentsOfTheSameType() {
        GameObject crate = new Crate();
        ImageComponent first = new ImageComponent("first");
        crate.addComponent(first);
        crate.addComponent(new ImageComponent("second"));
        crate.addComponent(new ImageComponent("third"));

        assertSame(first, crate.getComponent(ImageComponent.class));
    }

    @Test
    void q11_lookupByAnInterface() {
        GameObject crate = new Crate();
        assertNull(crate.getComponent(Breakable.class));

        Wood wood = new Wood();
        Glass glass = new Glass();
        crate.addComponent(wood);
        crate.addComponent(glass);

        assertSame(wood, crate.getComponent(Breakable.class));
        assertSame(glass, crate.getComponent(Glass.class));
    }

    @Test
    void q11_anotherTransformDoesNotReplaceTheOriginal() {
        GameObject crate = new Crate();
        crate.addComponent(new TransformComponent());

        assertSame(crate.getTransformComponent(), crate.getComponent(TransformComponent.class));
    }

    @Test
    void q11_manyComponents() {
        GameObject crate = new Crate();
        for (int i = 0; i < 1000; i++) {
            crate.addComponent(new Wood());
        }
        Glass glass = new Glass();
        crate.addComponent(glass);

        assertSame(glass, crate.getComponent(Glass.class));
    }

    @Test
    void q11_oneComponentInTwoObjects() {
        GameObject first = new Crate();
        GameObject second = new Crate();
        Wood shared = new Wood();
        first.addComponent(shared);
        second.addComponent(shared);

        assertSame(shared, first.getComponent(Wood.class));
        assertSame(shared, second.getComponent(Wood.class));
    }
}
