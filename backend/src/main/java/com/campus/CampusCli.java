package com.campus;

import com.campus.course.CourseEnrollmentService;
import com.campus.course.CourseEnrollmentService.Course;
import com.campus.course.CourseEnrollmentService.EnrollmentResult;
import com.campus.grade.GpaCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 校园管理系统交互式命令行界面。
 *
 * <p>以当前登录学号身份操作：选课、退课、查看课程与名单、录入成绩并计算 GPA。
 * 运行方式：{@code java -jar campus-management-backend-*.jar -i}</p>
 */
public class CampusCli {

    private final CourseEnrollmentService enrollmentService = new CourseEnrollmentService();
    private final GpaCalculator gpaCalculator = new GpaCalculator();
    private final Scanner scanner = new Scanner(System.in);

    /** 登录学号（启动时输入）。 */
    private String currentStudent;

    public static void main(String[] args) {
        new CampusCli().run();
    }

    /** 启动交互界面并进入主菜单循环。 */
    public void run() {
        printBanner();
        login();
        seedCourses();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("请选择操作: ");
            switch (choice.trim()) {
                case "1" -> enroll();
                case "2" -> drop();
                case "3" -> listCourses();
                case "4" -> showRoster();
                case "5" -> inputGradesAndGpa();
                case "6" -> whoAmI();
                case "0" -> {
                    System.out.println("再见，" + currentStudent + "！");
                    running = false;
                }
                default -> System.out.println("!! 无效选项，请输入 0-6");
            }
        }
    }

    private void printBanner() {
        System.out.println("========================================");
        System.out.println("   校园管理系统 交互式命令行 v1.1");
        System.out.println("   Campus Management System - CLI");
        System.out.println("========================================");
    }

    private void login() {
        while (true) {
            String id = readLine("请输入学号登录: ").trim();
            if (!id.isBlank()) {
                currentStudent = id;
                System.out.println("登录成功，欢迎你，" + id + "！");
                return;
            }
            System.out.println("!! 学号不能为空，请重新输入");
        }
    }

    /** 预置演示课程（容量故意设置较小，方便演示「选课人数已满」分支）。 */
    private void seedCourses() {
        enrollmentService.addCourse("SE304", "软件工程导论", 3);
        enrollmentService.addCourse("CS201", "数据结构", 2);
        enrollmentService.addCourse("OS301", "操作系统", 2);
        enrollmentService.addCourse("GE105", "大学英语", 4);
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------- 主菜单 ----------");
        System.out.println(" 1. 选课");
        System.out.println(" 2. 退课");
        System.out.println(" 3. 查看课程列表");
        System.out.println(" 4. 查看课程选课名单");
        System.out.println(" 5. 录入成绩并计算 GPA");
        System.out.println(" 6. 当前登录信息");
        System.out.println(" 0. 退出系统");
    }

    private void enroll() {
        String courseId = readLine("课程编号 (如 SE304): ").trim();
        EnrollmentResult r = enrollmentService.enroll(currentStudent, courseId);
        System.out.println((r.success() ? ">> " : "!! ") + r.message());
    }

    private void drop() {
        String courseId = readLine("课程编号: ").trim();
        EnrollmentResult r = enrollmentService.drop(currentStudent, courseId);
        System.out.println((r.success() ? ">> " : "!! ") + r.message());
    }

    private void listCourses() {
        System.out.println("编号    课程名称          已选/容量  状态");
        System.out.println("----------------------------------------");
        for (Course c : enrollmentService.getCourses()) {
            System.out.printf("%-7s %-15s %d/%d       %s%n",
                    c.getCourseId(), c.getCourseName(),
                    c.getEnrolledCount(), c.getCapacity(),
                    c.isFull() ? "已满" : "可选");
        }
    }

    private void showRoster() {
        String courseId = readLine("课程编号: ").trim();
        Course course = findCourse(courseId);
        if (course == null) {
            System.out.println("!! 课程不存在: " + courseId);
            return;
        }
        List<String> roster = enrollmentService.enrolledStudents(courseId);
        System.out.println("课程 " + course.getCourseName()
                + " 选课名单 (" + roster.size() + " 人): " + roster);
    }

    private void inputGradesAndGpa() {
        int n = readInt("本学期课程数: ", 1, 20);
        List<String> names = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        List<Integer> credits = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            String name = readLine("第" + i + "门 课程名称: ").trim();
            double score = readDouble("  分数 (0-100): ", 0, 100);
            int credit = readInt("  学分 (1-10): ", 1, 10);
            names.add(name);
            scores.add(score);
            credits.add(credit);
        }
        System.out.println("----------------------------------------");
        for (int i = 0; i < n; i++) {
            double s = scores.get(i);
            System.out.printf("%-12s %.0f 分 (学分 %d) -> 绩点 %.1f  %s%n",
                    names.get(i), s, credits.get(i),
                    gpaCalculator.toGradePoint(s),
                    gpaCalculator.isPassed(s) ? "通过" : "未通过");
        }
        System.out.printf("加权 GPA: %.2f | 通过课程: %d/%d%n",
                gpaCalculator.weightedGpa(scores, credits),
                gpaCalculator.countPassed(scores), n);
    }

    private void whoAmI() {
        System.out.println("当前登录学号: " + currentStudent);
        System.out.println("我的选课情况:");
        for (Course c : enrollmentService.getCourses()) {
            if (enrollmentService.courseContains(c.getCourseId(), currentStudent)) {
                System.out.println("  - " + c.getCourseId() + " " + c.getCourseName());
            }
        }
    }

    private Course findCourse(String courseId) {
        for (Course c : enrollmentService.getCourses()) {
            if (c.getCourseId().equals(courseId)) {
                return c;
            }
        }
        return null;
    }

    // ---------- 输入工具 ----------

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\n(输入流结束，退出)");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt).trim();
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
                // fall through
            }
            System.out.println("!! 请输入 " + min + "-" + max + " 之间的整数");
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            String s = readLine(prompt).trim();
            try {
                double v = Double.parseDouble(s);
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
                // fall through
            }
            System.out.println("!! 请输入 " + (int) min + "-" + (int) max + " 之间的数字");
        }
    }
}
