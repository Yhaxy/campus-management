package com.campus.grade;

import java.util.List;

/**
 * 绩点（GPA）计算器 —— 校园管理系统「成绩管理」功能的核心业务类。
 *
 * <p>采用常见的 4.0 标准绩点换算规则：</p>
 * <pre>
 *   90-100 分 -> 4.0
 *   85-89  分 -> 3.7
 *   82-84  分 -> 3.3
 *   78-81  分 -> 3.0
 *   75-77  分 -> 2.7
 *   72-74  分 -> 2.3
 *   68-71  分 -> 2.0
 *   64-67  分 -> 1.5
 *   60-63  分 -> 1.0
 *   60 分以下  -> 0（不及格）
 * </pre>
 */
public class GpaCalculator {

    /** 绩点换算非法分数异常信息。 */
    private static final String INVALID_SCORE_MSG = "分数必须在 0~100 之间";

    /**
     * 将百分制分数换算为绩点。
     *
     * @param score 百分制分数（0~100）
     * @return 对应绩点（0.0~4.0）
     * @throws IllegalArgumentException 分数不在合法区间时抛出
     */
    public double toGradePoint(double score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException(INVALID_SCORE_MSG);
        }
        if (score >= 90) {
            return 4.0;
        } else if (score >= 85) {
            return 3.7;
        } else if (score >= 82) {
            return 3.3;
        } else if (score >= 78) {
            return 3.0;
        } else if (score >= 75) {
            return 2.7;
        } else if (score >= 72) {
            return 2.3;
        } else if (score >= 68) {
            return 2.0;
        } else if (score >= 64) {
            return 1.5;
        } else if (score >= 60) {
            return 1.0;
        }
        return 0.0;
    }

    /**
     * 判断一门课程是否通过（60 分及以上）。
     *
     * @param score 百分制分数
     * @return true 表示通过
     */
    public boolean isPassed(double score) {
        checkScore(score);
        return score >= 60;
    }

    /**
     * 按学分加权平均计算 GPA。
     *
     * @param scores 分数列表（与 credits 一一对应）
     * @param credits 对应课程的学分列表
     * @return 加权 GPA（保留两位小数）
     * @throws IllegalArgumentException 参数为空、长度不一致或含非法分数时抛出
     */
    public double weightedGpa(List<Double> scores, List<Integer> credits) {
        if (scores == null || credits == null) {
            throw new IllegalArgumentException("分数与学分列表不能为空");
        }
        if (scores.isEmpty() || scores.size() != credits.size()) {
            throw new IllegalArgumentException("分数与学分数量必须一致且不为空");
        }
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (int i = 0; i < scores.size(); i++) {
            double score = scores.get(i);
            checkScore(score);
            int credit = credits.get(i);
            if (credit <= 0) {
                throw new IllegalArgumentException("学分必须为正数");
            }
            totalPoints += toGradePoint(score) * credit;
            totalCredits += credit;
        }
        return round2(totalPoints / totalCredits);
    }

    /**
     * 统计已修课程中获得学分（通过）的课程数。
     *
     * @param scores 分数列表
     * @return 通过的课程数
     */
    public int countPassed(List<Double> scores) {
        if (scores == null) {
            throw new IllegalArgumentException("分数列表不能为空");
        }
        int passed = 0;
        for (Double score : scores) {
            if (score == null) {
                throw new IllegalArgumentException("分数不能为 null");
            }
            if (isPassed(score)) {
                passed++;
            }
        }
        return passed;
    }

    private void checkScore(double score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException(INVALID_SCORE_MSG);
        }
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
