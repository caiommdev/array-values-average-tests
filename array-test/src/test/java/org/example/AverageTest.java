package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class AverageTest {

    private static final double SMALL_VALUE = 0.00001d;

    @ParameterizedTest(name = "average({0}) should be approximately {1}")
    @MethodSource("provideDoubleArrays")
    void testAverageDouble(double[] numbers, double expected) {
        assertEquals(expected, Average.average(numbers), SMALL_VALUE);
    }

    @ParameterizedTest(name = "average({0}) should be {1}")
    @MethodSource("provideIntArrays")
    void testAverageInt(int[] numbers, long expected) {
        assertEquals(expected, Average.average(numbers));
    }

    @Test
    void testAverageDoubleThrowsExceptionOnNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> Average.average((double[]) null));
        assertThrows(IllegalArgumentException.class, () -> Average.average(new double[0]));
    }

    @Test
    void testAverageIntThrowsExceptionOnNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> Average.average((int[]) null));
        assertThrows(IllegalArgumentException.class, () -> Average.average(new int[0]));
    }

    @Test
    void testAverageDoubleWithSingleElement() {
        assertEquals(5.0, Average.average(new double[]{5.0}), SMALL_VALUE);
        assertEquals(-3.7, Average.average(new double[]{-3.7}), SMALL_VALUE);
        assertEquals(0.0, Average.average(new double[]{0.0}), SMALL_VALUE);
    }

    @Test
    void testAverageIntWithSingleElement() {
        assertEquals(5L, Average.average(new int[]{5}));
        assertEquals(-3L, Average.average(new int[]{-3}));
        assertEquals(0L, Average.average(new int[]{0}));
    }

    @Test
    void testAverageDoubleWithLargeNumbers() {
        double[] largeNumbers = {Double.MAX_VALUE, 0.0};
        double expected = Double.MAX_VALUE / 2.0;
        assertEquals(expected, Average.average(largeNumbers), expected * 0.00001);
    }

    @Test
    void testAverageDoubleWithVerySmallNumbers() {
        double[] smallNumbers = {1e-100, 1e-100, 1e-100};
        assertEquals(1e-100, Average.average(smallNumbers), 1e-105);
    }

    @Test
    void testAverageDoubleWithInfinityHandling() {
        double[] overflowNumbers = {1e308, 1e308};
        assertEquals(Double.POSITIVE_INFINITY, Average.average(overflowNumbers));
    }

    @Test
    void testAverageIntWithTruncation() {
        assertEquals(1L, Average.average(new int[]{1, 2}));
        assertEquals(2L, Average.average(new int[]{1, 2, 4}));
        assertEquals(4L, Average.average(new int[]{1, 2, 3, 4, 5, 6, 7}));
        assertEquals(3L, Average.average(new int[]{1, 2, 3, 4, 5, 6}));
        assertEquals(0L, Average.average(new int[]{-1, 1}));
    }

    @Test
    void testAverageIntWithLargeNumbers() {
        assertEquals(Integer.MAX_VALUE, Average.average(new int[]{Integer.MAX_VALUE}));
        assertEquals(Integer.MIN_VALUE, Average.average(new int[]{Integer.MIN_VALUE}));
        assertEquals(0L, Average.average(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, -1}));
    }

    @Test
    void testAverageIntWithOverflowPrevention() {
        int[] numbers = {Integer.MAX_VALUE, Integer.MAX_VALUE};
        assertEquals(Integer.MAX_VALUE, Average.average(numbers));
    }

    @Test
    void testAverageIntWithIdenticalElements() {
        assertEquals(5L, Average.average(new int[]{5, 5, 5, 5, 5}));
        assertEquals(-2L, Average.average(new int[]{-2, -2, -2}));
        assertEquals(0L, Average.average(new int[]{0, 0, 0, 0}));
    }

    @Test
    void testAverageDoubleWithMixedSigns() {
        assertEquals(0.0, Average.average(new double[]{-5.0, 5.0}), SMALL_VALUE);
        assertEquals(0.6666666666666666, Average.average(new double[]{-2.0, 2.0, 2.0}), SMALL_VALUE);
        assertEquals(-1.5, Average.average(new double[]{-1.0, -2.0}), SMALL_VALUE);
    }

    @Test
    void testAverageIntWithMixedSigns() {
        assertEquals(0L, Average.average(new int[]{-5, 5}));
        assertEquals(0L, Average.average(new int[]{-3, 1, 2}));
        assertEquals(-1L, Average.average(new int[]{-1, -2}));
    }

    @Test
    void testPrivateConstructor() throws Exception {
        Constructor<Average> constructor = Average.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    }

    private static Stream<Arguments> provideDoubleArrays() {
        return Stream.of(
                Arguments.of(new double[]{3d, 6d, 9d, 12d, 15d, 18d, 21d}, 12d),
                Arguments.of(new double[]{5d, 10d, 15d, 20d, 25d, 30d, 35d}, 20d),
                Arguments.of(new double[]{1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d}, 4.5d),
                Arguments.of(new double[]{0d, 0d, 0d}, 0d),
                Arguments.of(new double[]{0d, 5d, 10d}, 5d),
                Arguments.of(new double[]{-5d, 0d, 5d}, 0d),
                Arguments.of(new double[]{-1d, -2d, -3d}, -2d),
                Arguments.of(new double[]{-10d, -20d, -30d}, -20d),
                Arguments.of(new double[]{-1.5d, -2.5d, -3.5d}, -2.5d),
                Arguments.of(new double[]{1.1d, 2.2d, 3.3d}, 2.2d),
                Arguments.of(new double[]{0.5d, 1.5d, 2.5d}, 1.5d),
                Arguments.of(new double[]{3.14d, 2.71d, 1.41d}, 2.42d),
                Arguments.of(new double[]{1e-10, 1e-10, 1e-10}, 1e-10),
                Arguments.of(new double[]{Double.MIN_VALUE, Double.MIN_VALUE}, Double.MIN_VALUE),
                Arguments.of(new double[]{-5d, 0d, 5d, 10d}, 2.5d),
                Arguments.of(new double[]{-1d, 1d, -1d, 1d}, 0d),
                Arguments.of(new double[]{100d, -50d, 25d, -25d}, 12.5d),
                Arguments.of(new double[]{1d, 1d, 1d, 1d, 1d, 1d, 1d}, 1d),
                Arguments.of(new double[]{1d, 2d, 3d, 4d, 5d, 6d, 7d, 8d, 9d, 10d}, 5.5d)
        );
    }

    private static Stream<Arguments> provideIntArrays() {
        return Stream.of(
                Arguments.of(new int[]{2, 4, 10}, 5L),
                Arguments.of(new int[]{5, 10, 15}, 10L),
                Arguments.of(new int[]{1, 3, 5, 7, 9}, 5L),
                Arguments.of(new int[]{0, 0, 0}, 0L),
                Arguments.of(new int[]{0, 5, 10}, 5L),
                Arguments.of(new int[]{-5, 0, 5}, 0L),
                Arguments.of(new int[]{-1, -2, -3}, -2L),
                Arguments.of(new int[]{-10, -20, -30}, -20L),
                Arguments.of(new int[]{-2, -4, -6}, -4L),
                Arguments.of(new int[]{1, 1, 1, 1, 1}, 1L),
                Arguments.of(new int[]{7, 7, 7}, 7L),
                Arguments.of(new int[]{-3, -3, -3, -3}, -3L),
                Arguments.of(new int[]{1, 2}, 1L),
                Arguments.of(new int[]{2, 3}, 2L),
                Arguments.of(new int[]{1, 4}, 2L),
                Arguments.of(new int[]{3, 4}, 3L),
                Arguments.of(new int[]{1, 2, 3}, 2L),
                Arguments.of(new int[]{-5, 5, 10}, 3L),
                Arguments.of(new int[]{-2, 2, -2, 2}, 0L),
                Arguments.of(new int[]{100, -50, 25}, 25L),
                Arguments.of(new int[]{1000, 2000, 3000}, 2000L),
                Arguments.of(new int[]{10000, 20000}, 15000L),
                Arguments.of(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9}, 5L),
                Arguments.of(new int[]{2, 4, 6, 8, 10, 12, 14, 16, 18, 20}, 11L),
                Arguments.of(new int[]{-1, -2, -3, -4, -5, -6}, -3L)
        );
    }
}
