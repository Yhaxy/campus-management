package com.campus;

import com.campus.grade.GpaCalculator;

import java.util.Arrays;
import java.util.List;

/**
 * 校园管理系统演示入口。
 * 容器化运行时输出一份 GPA 演示报告，验证应用在容器内正常工作。
 */
public class Main {

    public static void main(String[] args) {
        // -i / --interactive 进入交互式命令行；默认输出 GPA 演示报告（CI 冒烟验证依赖此输出）
        if (args.length > 0 && (args[0].equals("-i") || args[0].equals("--interactive"))) {
            CampusCli.main(args);
            return;
        }
        GpaCalculator calculator = new GpaCalculator();

        List<String> courses = Arrays.asList("软件工程导论", "数据结构", "操作系统", "大学英语");
        List<Double> scores = Arrays.asList(92.0, 85.0, 78.0, 66.0);
        List<Integer> credits = Arrays.asList(3, 4, 4, 2);

        System.out.println("========================================");
        System.out.println("  校园管理系统 (campus-management) v1.0");
        System.out.println("  容器化部署验证 - 学号 242210709111");
        System.out.println("========================================");

        for (int i = 0; i < courses.size(); i++) {
            double score = scores.get(i);
            System.out.printf("课程 %-8s 分数 %.0f (学分 %d) -> 绩点 %.1f %s%n",
                    courses.get(i), score, credits.get(i),
                    calculator.toGradePoint(score),
                    calculator.isPassed(score) ? "通过" : "未通过");
        }

        System.out.println("----------------------------------------");
        System.out.printf("加权 GPA: %.2f, 获得学分课程: %d/%d%n",
                calculator.weightedGpa(scores, credits),
                calculator.countPassed(scores), courses.size());
        System.out.println("容器运行正常 ✔");
    }
}
