package il.ac.tau.cs.software1.polynomial;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * Edge cases for Part A (Questions 1 - 6), in addition to PolynomialTest.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class PolynomialExtraTest {

    private static final double EPSILON = 1e-9;

    private static Polynomial poly(double... coefficients) {
        return new Polynomial(coefficients);
    }

    // Checks the degree and all the coefficients. The last expected coefficient should not be 0,
    // unless it is the only one.
    private static void assertPolynomial(Polynomial p, double... expected) {
        assertNotNull(p, "the method returned null instead of a polynomial");
        assertEquals(expected.length - 1, p.getDegree(), "the degree");
        for (int n = 0; n < expected.length + 5; n++) {
            double coefficient = n < expected.length ? expected[n] : 0.0;
            assertEquals(coefficient, p.getCoefficient(n), EPSILON, "the coefficient of x^" + n);
        }
    }

    // ------------------------------------------------------------ Question 1

    @Test
    void q1_defaultConstructorIsTheZeroPolynomial() {
        assertPolynomial(new Polynomial(), 0.0);
    }

    @Test
    void q1_arrayOfZerosIsTheZeroPolynomial() {
        assertPolynomial(poly(0.0), 0.0);
        assertPolynomial(poly(0.0, 0.0, 0.0), 0.0);
    }

    @Test
    void q1_zerosInTheMiddleCount() {
        assertPolynomial(poly(0.0, 0.0, 5.0), 0.0, 0.0, 5.0);
        assertPolynomial(poly(1.0, 0.0, 0.0, -2.0, 0.0), 1.0, 0.0, 0.0, -2.0);
    }

    @Test
    void q1_coefficientFarBeyondTheDegreeIsZero() {
        assertEquals(0.0, poly(1.0, 2.0).getCoefficient(1000000), EPSILON);
        assertEquals(0.0, new Polynomial().getCoefficient(1000000), EPSILON);
    }

    // ------------------------------------------------------------ Question 2

    @Test
    void q2_setOnTheZeroPolynomial() {
        Polynomial constant = new Polynomial();
        constant.setCoefficient(0, 4.0);
        assertPolynomial(constant, 4.0);

        Polynomial cubic = new Polynomial();
        cubic.setCoefficient(3, 2.0);
        assertPolynomial(cubic, 0.0, 0.0, 0.0, 2.0);
    }

    @Test
    void q2_settingZeroBeyondTheDegreeChangesNothing() {
        Polynomial p = poly(1.0, 2.0);
        p.setCoefficient(10, 0.0);
        assertPolynomial(p, 1.0, 2.0);
    }

    @Test
    void q2_degreeDropsOverSeveralZeros() {
        Polynomial p = poly(1.0, 2.0, 0.0, 0.0, 3.0);
        p.setCoefficient(4, 0.0);
        assertPolynomial(p, 1.0, 2.0);
    }

    @Test
    void q2_canBecomeZeroAndGrowAgain() {
        Polynomial p = poly(0.0, 0.0, 3.0);
        p.setCoefficient(2, 0.0);
        assertPolynomial(p, 0.0);

        p.setCoefficient(4, 1.0);
        assertPolynomial(p, 0.0, 0.0, 0.0, 0.0, 1.0);
    }

    @Test
    void q2_setJustBeyondTheDegreeAndInsideTheGivenArray() {
        Polynomial p = poly(1.0, 2.0);
        p.setCoefficient(2, 3.0);
        assertPolynomial(p, 1.0, 2.0, 3.0);

        Polynomial withTrailingZeros = poly(1.0, 0.0, 0.0, 0.0);
        withTrailingZeros.setCoefficient(2, 3.0);
        assertPolynomial(withTrailingZeros, 1.0, 0.0, 3.0);
    }

    @Test
    void q2_doesNotChangeTheArrayOfTheCaller() {
        double[] coefficients = {1.0, 2.0, 3.0};
        new Polynomial(coefficients).setCoefficient(1, 9.0);
        assertEquals(2.0, coefficients[1], EPSILON);
    }

    // ------------------------------------------------------------ Question 3

    @Test
    void q3_addingTheZeroPolynomial() {
        Polynomial p = poly(1.0, 2.0, 3.0);
        assertPolynomial(p.adds(new Polynomial()), 1.0, 2.0, 3.0);
        assertPolynomial(new Polynomial().adds(p), 1.0, 2.0, 3.0);
        assertPolynomial(new Polynomial().adds(new Polynomial()), 0.0);
    }

    @Test
    void q3_everythingCancelsOut() {
        Polynomial p = poly(1.0, 2.0, 3.0);
        assertPolynomial(p.adds(p.multiply(-1.0)), 0.0);
    }

    @Test
    void q3_addingAPolynomialToItself() {
        Polynomial p = poly(1.0, 2.0, 3.0);
        assertPolynomial(p.adds(p), 2.0, 4.0, 6.0);
        assertPolynomial(p, 1.0, 2.0, 3.0);
    }

    @Test
    void q3_multiplyByZeroAndByANegativeNumber() {
        assertPolynomial(poly(1.0, 2.0, 3.0).multiply(0.0), 0.0);
        assertPolynomial(poly(1.0, 0.0, 3.0).multiply(-0.5), -0.5, 0.0, -1.5);
        assertPolynomial(new Polynomial().multiply(5.0), 0.0);
    }

    @Test
    void q3_resultsAreIndependentOfTheOperands() {
        Polynomial p = poly(1.0, 2.0);
        Polynomial sum = p.adds(new Polynomial());
        Polynomial product = p.multiply(1.0);
        assertNotSame(p, sum);
        assertNotSame(p, product);

        sum.setCoefficient(0, 50.0);
        product.setCoefficient(1, 60.0);
        assertPolynomial(p, 1.0, 2.0);

        p.setCoefficient(0, 70.0);
        assertPolynomial(sum, 50.0, 2.0);
        assertPolynomial(product, 1.0, 60.0);
    }

    // ------------------------------------------------------------ Question 4

    @Test
    void q4_constantHasTheSameValueEverywhere() {
        assertEquals(7.0, poly(7.0).computePolynomial(0.0), EPSILON);
        assertEquals(7.0, poly(7.0).computePolynomial(-123.0), EPSILON);
    }

    @Test
    void q4_oddAndEvenPowersOfANegativeNumber() {
        // 1 - x + x^3 + 2x^4 at x = -2 is 1 + 2 - 8 + 32
        assertEquals(27.0, poly(1.0, -1.0, 0.0, 1.0, 2.0).computePolynomial(-2.0), EPSILON);
    }

    @Test
    void q4_followsSetCoefficient() {
        Polynomial p = poly(1.0, 2.0);
        p.setCoefficient(10, 1.0); // 1 + 2x + x^10
        assertEquals(1029.0, p.computePolynomial(2.0), EPSILON);
        p.setCoefficient(10, 0.0);
        assertEquals(5.0, p.computePolynomial(2.0), EPSILON);
    }

    // ------------------------------------------------------------ Question 5

    @Test
    void q5_derivativeOfZeroAndOfAConstant() {
        assertPolynomial(new Polynomial().getFirstDerivation(), 0.0);
        assertPolynomial(poly(7.0).getFirstDerivation(), 0.0);
        assertPolynomial(poly(7.0, 0.0, 0.0).getFirstDerivation(), 0.0);
    }

    @Test
    void q5_derivativeWithMissingPowers() {
        // 5 + 4x^3 - x^5 -> 12x^2 - 5x^4
        assertPolynomial(poly(5.0, 0.0, 0.0, 4.0, 0.0, -1.0).getFirstDerivation(),
                0.0, 0.0, 12.0, 0.0, -5.0);
    }

    @Test
    void q5_repeatedDerivativesReachZero() {
        Polynomial p = poly(0.0, 0.0, 0.0, 1.0); // x^3
        Polynomial first = p.getFirstDerivation();
        assertPolynomial(first, 0.0, 0.0, 3.0);
        Polynomial second = first.getFirstDerivation();
        assertPolynomial(second, 0.0, 6.0);
        Polynomial third = second.getFirstDerivation();
        assertPolynomial(third, 6.0);
        assertPolynomial(third.getFirstDerivation(), 0.0);
        assertPolynomial(p, 0.0, 0.0, 0.0, 1.0);
    }

    // ------------------------------------------------------------ Question 6

    @Test
    void q6_minimumAndMaximum() {
        // x^3 - 3x: the first derivative is 3x^2 - 3, and the second is 6x
        Polynomial p = poly(0.0, -3.0, 0.0, 1.0);
        assertTrue(p.isExtrema(1.0), "a minimum");
        assertTrue(p.isExtrema(-1.0), "a maximum");
        assertFalse(p.isExtrema(0.0));
        assertFalse(p.isExtrema(2.0));
        assertPolynomial(p, 0.0, -3.0, 0.0, 1.0);
    }

    @Test
    void q6_constantsAndLinesHaveNoExtrema() {
        assertFalse(new Polynomial().isExtrema(0.0));
        assertFalse(poly(5.0).isExtrema(3.0));
        assertFalse(poly(1.0, 2.0).isExtrema(0.0));
    }

    @Test
    void q6_onlyTheGivenTestIsUsed() {
        // x^4 does have a minimum at 0, but its second derivative there is 0,
        // so according to the test in the assignment the answer is false
        assertFalse(poly(0.0, 0.0, 0.0, 0.0, 1.0).isExtrema(0.0));
    }
}
