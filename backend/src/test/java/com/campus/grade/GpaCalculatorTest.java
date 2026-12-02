package com.campus.grade;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link GpaCalculator} 的单元测试。
 * 覆盖：正常换算边界值、非法输入异常、加权 GPA 计算、通过课程统计。
 */
class GpaCalculatorTest {

    private final GpaCalculator calculator = new GpaCalculator();

    @Test
    @DisplayName("百分制分数换算绩点：各档位典型值")
    void testToGradePointTypicalValues() {
        assertEquals(4.0, calculator.toGradePoint(90));
        assertEquals(4.0, calculator.toGradePoint(100));
        assertEquals(3.7, calculator.toGradePoint(85));
        assertEquals(3.3, calculator.toGradePoint(82));
        assertEquals(3.0, calculator.toGradePoint(78));
        assertEquals(2.7, calculator.toGradePoint(75));
        assertEquals(2.3, calculator.toGradePoint(72));
        assertEquals(2.0, calculator.toGradePoint(68));
        assertEquals(1.5, calculator.toGradePoint(64));
        assertEquals(1.0, calculator.toGradePoint(60));
        assertEquals(0.0, calculator.toGradePoint(59));
        assertEquals(0.0, calculator.toGradePoint(0));
    }

    @ParameterizedTest(name = "分数 {0} 应抛出 IllegalArgumentException")
    @ValueSource(doubles = {-1.0, -0.1, 100.1, 101, 1000})
    @DisplayName("非法分数（越界）应抛出异常")
    void testToGradePointInvalidScore(double invalidScore) {
        assertThrows(IllegalArgumentException.class, () -> calculator.toGradePoint(invalidScore));
    }

    @Test
    @DisplayName("isPassed：60 分为及格边界")
    void testIsPassedBoundary() {
        assertTrue(calculator.isPassed(60));
        assertTrue(calculator.isPassed(90));
        assertFalse(calculator.isPassed(59.9));
        assertFalse(calculator.isPassed(0));
    }

    @Test
    @DisplayName("isPassed：非法分数抛出异常")
    void testIsPassedInvalid() {
        assertThrows(IllegalArgumentException.class, () -> calculator.isPassed(-5));
        assertThrows(IllegalArgumentException.class, () -> calculator.isPassed(120));
    }

    @Test
    @DisplayName("加权 GPA：多门课程按学分加权平均")
    void testWeightedGpaNormal() {
        // 高数 4 学分 92 分（4.0），英语 2 学分 80 分（3.0）
        // GPA = (4.0*4 + 3.0*2) / 6 = 22/6 = 3.67
        double gpa = calculator.weightedGpa(Arrays.asList(92.0, 80.0), Arrays.asList(4, 2));
        assertEquals(3.67, gpa);
    }

    @Test
    @DisplayName("加权 GPA：单门课程")
    void testWeightedGpaSingleCourse() {
        double gpa = calculator.weightedGpa(Collections.singletonList(85.0), Collections.singletonList(3));
        assertEquals(3.7, gpa);
    }

    @Test
    @DisplayName("加权 GPA：非法参数抛出异常")
    void testWeightedGpaInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> calculator.weightedGpa(null, null));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.weightedGpa(Collections.emptyList(), Collections.emptyList()));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.weightedGpa(Collections.singletonList(90.0), Collections.emptyList()));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.weightedGpa(Collections.singletonList(90.0), Collections.singletonList(0)));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.weightedGpa(Collections.singletonList(-1.0), Collections.singletonList(2)));
    }

    @Test
    @DisplayName("统计通过课程数")
    void testCountPassed() {
        assertEquals(3, calculator.countPassed(Arrays.asList(90.0, 60.0, 30.0, 100.0, 59.0)));
        assertEquals(0, calculator.countPassed(Collections.singletonList(0.0)));
        assertEquals(0, calculator.countPassed(Collections.emptyList()));
    }

    @Test
    @DisplayName("统计通过课程数：非法输入抛出异常")
    void testCountPassedInvalid() {
        assertThrows(IllegalArgumentException.class, () -> calculator.countPassed(null));
        List<Double> withNull = Arrays.asList(90.0, null);
        assertThrows(IllegalArgumentException.class, () -> calculator.countPassed(withNull));
    }

    @ParameterizedTest(name = "课程分数列表 {0} 统计通过数")
    @NullAndEmptySource
    @ValueSource(strings = {"placeholder"})
    @DisplayName("参数化：空值与占位输入的行为验证")
    void testParameterizedEdgeInputs(String ignored) {
        // NullAndEmptySource 覆盖 null 与空列表场景
        assertThrows(IllegalArgumentException.class, () -> calculator.countPassed(null));
        assertEquals(0, calculator.countPassed(Collections.emptyList()));
    }
}
