package il.ac.tau.cs.software1.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Edge cases for Part D (Questions 14 - 15), in addition to CollectionsExerciseTest.
 * The collections that List.of, Map.of and Set.of create cannot be changed, so a method that
 * tries to change its input fails.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class CollectionsExerciseExtraTest {

    // ----------------------------------------------------------- Question 14

    @Test
    void q14_onlyEmptySetsGiveZero() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of(), 'b', Set.of("x")),
                Map.of('a', Set.of()));

        assertEquals(Map.of('a', 0, 'b', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_anEmptySetDoesNotResetTheCount() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of()),
                Map.of('a', Set.of("x")),
                Map.of('a', Set.of("x")),
                Map.of('a', Set.of()));

        assertEquals(Map.of('a', 2), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_theLargestCountIsNotTheLastOne() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("x")),
                Map.of('a', Set.of("x")),
                Map.of('a', Set.of("x", "y")),
                Map.of('a', Set.of("y")),
                Map.of('a', Set.of("z")));

        assertEquals(Map.of('a', 3), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_theSameStringUnderDifferentKeysIsCountedSeparately() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of("x"), 'A', Set.of("x")),
                Map.of('b', Set.of("x"), 'A', Set.of("x")));

        assertEquals(Map.of('a', 1, 'A', 2, 'b', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_emptyDictionaries() {
        assertEquals(Map.of(), CollectionsExercise.processDicts(List.of(Map.of())));
        assertEquals(Map.of('a', 1),
                CollectionsExercise.processDicts(List.of(Map.of(), Map.of('a', Set.of("x", "y", "z")))));
    }

    // ----------------------------------------------------------- Question 15

    @Test
    void q15_emptyAndSingle() {
        assertEquals(List.of(), CollectionsExercise.weirdSort(List.of(), 7));
        assertEquals(List.of(42), CollectionsExercise.weirdSort(List.of(42), 7));
    }

    @Test
    void q15_sameRemainderKeepsTheOrder() {
        // Modulo 2, cos(1) < cos(0): the odd numbers come first, each group in its original order
        assertEquals(List.of(9, 1, 5, 8, 0, 4),
                CollectionsExercise.weirdSort(List.of(8, 9, 0, 1, 4, 5), 2));
        assertEquals(List.of(17, 3, 10, 3),
                CollectionsExercise.weirdSort(List.of(17, 3, 10, 3), 7));
    }

    @Test
    void q15_manyNumbers() {
        int p = 101;
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            numbers.add(i);
        }
        Collections.shuffle(numbers, new Random(1)); // the same "random" order in every run
        List<Integer> copy = new ArrayList<>(numbers);

        List<Integer> sorted = CollectionsExercise.weirdSort(numbers, p);

        assertEquals(copy, numbers, "the given list was changed");
        assertEquals(numbers.size(), sorted.size());
        assertTrue(sorted.containsAll(numbers));
        for (int i = 1; i < sorted.size(); i++) {
            int a = sorted.get(i - 1);
            int b = sorted.get(i);
            if (a % p == b % p) {
                assertTrue(numbers.indexOf(a) < numbers.indexOf(b), a + " and " + b + " switched places");
            } else {
                assertTrue(Math.cos(a % p) < Math.cos(b % p), a + " should not come before " + b);
            }
        }
    }
}
