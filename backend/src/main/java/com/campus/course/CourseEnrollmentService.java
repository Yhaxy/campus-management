package com.campus.course;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 选课服务 —— 校园管理系统「课程管理与选课」功能的核心业务类。
 *
 * <p>负责选课人数上限校验、重复选课校验与选课/退课记录维护。</p>
 */
public class CourseEnrollmentService {

    /** 一门课程的静态信息。 */
    public static class Course {
        private final String courseId;
        private final String courseName;
        private final int capacity;
        private final Set<String> enrolledStudents = new HashSet<>();

        public Course(String courseId, String courseName, int capacity) {
            if (courseId == null || courseId.isBlank()) {
                throw new IllegalArgumentException("课程编号不能为空");
            }
            if (capacity <= 0) {
                throw new IllegalArgumentException("课程容量必须为正数");
            }
            this.courseId = courseId;
            this.courseName = courseName;
            this.capacity = capacity;
        }

        public String getCourseId() {
            return courseId;
        }

        public String getCourseName() {
            return courseName;
        }

        public int getCapacity() {
            return capacity;
        }

        public int getEnrolledCount() {
            return enrolledStudents.size();
        }

        public boolean isFull() {
            return enrolledStudents.size() >= capacity;
        }

        public boolean contains(String studentId) {
            return enrolledStudents.contains(studentId);
        }

        boolean addStudent(String studentId) {
            return enrolledStudents.add(studentId);
        }

        boolean removeStudent(String studentId) {
            return enrolledStudents.remove(studentId);
        }
    }

    /** 选课结果信息。 */
    public record EnrollmentResult(String studentId, String courseId, boolean success, String message) {
    }

    private final List<Course> courses = new ArrayList<>();

    /**
     * 查询全部课程列表（按创建顺序返回）。
     *
     * @return 课程列表的快照
     */
    public List<Course> getCourses() {
        return List.copyOf(courses);
    }

    /**
     * 新增一门课程。
     *
     * @param courseId 课程编号
     * @param courseName 课程名称
     * @param capacity 容量上限
     * @return 创建成功的课程对象
     * @throws IllegalArgumentException 课程编号已存在时抛出
     */
    public Course addCourse(String courseId, String courseName, int capacity) {
        if (findCourse(courseId) != null) {
            throw new IllegalArgumentException("课程编号已存在: " + courseId);
        }
        Course course = new Course(courseId, courseName, capacity);
        courses.add(course);
        return course;
    }

    /**
     * 学生选课。
     *
     * @param studentId 学号
     * @param courseId 课程编号
     * @return 选课结果
     */
    public EnrollmentResult enroll(String studentId, String courseId) {
        validateStudentId(studentId);
        Course course = findCourse(courseId);
        if (course == null) {
            return new EnrollmentResult(studentId, courseId, false, "课程不存在");
        }
        if (course.contains(studentId)) {
            return new EnrollmentResult(studentId, courseId, false, "重复选课");
        }
        if (course.isFull()) {
            return new EnrollmentResult(studentId, courseId, false, "选课人数已满");
        }
        course.addStudent(studentId);
        return new EnrollmentResult(studentId, courseId, true, "选课成功");
    }

    /**
     * 学生退课。
     *
     * @param studentId 学号
     * @param courseId 课程编号
     * @return 退课结果
     */
    public EnrollmentResult drop(String studentId, String courseId) {
        validateStudentId(studentId);
        Course course = findCourse(courseId);
        if (course == null) {
            return new EnrollmentResult(studentId, courseId, false, "课程不存在");
        }
        if (!course.contains(studentId)) {
            return new EnrollmentResult(studentId, courseId, false, "未选修该课程，无法退课");
        }
        course.removeStudent(studentId);
        return new EnrollmentResult(studentId, courseId, true, "退课成功");
    }

    /**
     * 查询某门课程的选课名单。
     *
     * @param courseId 课程编号
     * @return 已选课学号列表（按学号排序，保证输出稳定）
     */
    public List<String> enrolledStudents(String courseId) {
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在: " + courseId);
        }
        List<String> result = new ArrayList<>(course.enrolledStudents);
        result.sort(String::compareTo);
        return result;
    }

    /**
     * 查询某门课程的已选人数。
     *
     * @param courseId 课程编号
     * @return 已选人数；课程不存在时返回 -1
     */
    public int findEnrolledCount(String courseId) {
        Course course = findCourse(courseId);
        return course == null ? -1 : course.getEnrolledCount();
    }

    /**
     * 判断课程是否已满员。
     *
     * @param courseId 课程编号
     * @return true 表示已满；课程不存在时返回 false
     */
    public boolean isCourseFull(String courseId) {
        Course course = findCourse(courseId);
        return course != null && course.isFull();
    }

    /**
     * 判断某学生是否已选修某课程。
     *
     * @param courseId 课程编号
     * @param studentId 学号
     * @return true 表示已选修；课程不存在时返回 false
     */
    public boolean courseContains(String courseId, String studentId) {
        Course course = findCourse(courseId);
        return course != null && course.contains(studentId);
    }

    private void validateStudentId(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("学号不能为空");
        }
    }

    private Course findCourse(String courseId) {
        if (courseId == null) {
            return null;
        }
        for (Course c : courses) {
            if (c.getCourseId().equals(courseId)) {
                return c;
            }
        }
        return null;
    }
}
