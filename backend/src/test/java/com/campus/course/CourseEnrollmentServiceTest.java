package com.campus.course;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CourseEnrollmentService} 的单元测试。
 * 覆盖：建课、选课（成功/课程不存在/重复选课/人数已满）、退课（成功/未选退课）、名单查询。
 */
class CourseEnrollmentServiceTest {

    private CourseEnrollmentService service;

    @BeforeEach
    void setUp() {
        service = new CourseEnrollmentService();
        service.addCourse("CS101", "软件工程导论", 2);
        service.addCourse("MA201", "高等数学", 1);
    }

    @Nested
    @DisplayName("建课")
    class AddCourse {

        @Test
        void shouldCreateCourse() {
            CourseEnrollmentService.Course course = service.addCourse("EN301", "英语", 30);
            assertEquals("EN301", course.getCourseId());
            assertEquals("英语", course.getCourseName());
            assertEquals(30, course.getCapacity());
            assertEquals(0, course.getEnrolledCount());
            assertFalse(course.isFull());
        }

        @Test
        void shouldRejectDuplicateCourseId() {
            assertThrows(IllegalArgumentException.class, () -> service.addCourse("CS101", "重复课程", 10));
        }

        @Test
        void shouldRejectInvalidArguments() {
            assertThrows(IllegalArgumentException.class, () -> service.addCourse(null, "空编号", 10));
            assertThrows(IllegalArgumentException.class, () -> service.addCourse("  ", "空白编号", 10));
            assertThrows(IllegalArgumentException.class, () -> service.addCourse("XX100", "零容量", 0));
            assertThrows(IllegalArgumentException.class, () -> service.addCourse("XX101", "负容量", -1));
        }
    }

    @Nested
    @DisplayName("选课")
    class Enroll {

        @Test
        void shouldEnrollSuccessfully() {
            CourseEnrollmentService.EnrollmentResult result = service.enroll("242210709111", "CS101");
            assertTrue(result.success());
            assertEquals("选课成功", result.message());
            assertEquals(1, service.findEnrolledCount("CS101"));
            assertFalse(service.isCourseFull("CS101"));
        }

        @Test
        void shouldRejectUnknownCourse() {
            CourseEnrollmentService.EnrollmentResult result = service.enroll("S1", "NOPE");
            assertFalse(result.success());
            assertEquals("课程不存在", result.message());
        }

        @Test
        void shouldRejectDuplicateEnrollment() {
            service.enroll("S1", "CS101");
            CourseEnrollmentService.EnrollmentResult result = service.enroll("S1", "CS101");
            assertFalse(result.success());
            assertEquals("重复选课", result.message());
        }

        @Test
        void shouldRejectWhenFull() {
            service.enroll("S1", "MA201");
            service.enroll("S2", "MA201");
            CourseEnrollmentService.EnrollmentResult result = service.enroll("S3", "MA201");
            assertFalse(result.success());
            assertEquals("选课人数已满", result.message());
            assertTrue(service.isCourseFull("MA201"));
        }

        @Test
        void shouldRejectBlankStudentId() {
            assertThrows(IllegalArgumentException.class, () -> service.enroll(null, "CS101"));
            assertThrows(IllegalArgumentException.class, () -> service.enroll(" ", "CS101"));
        }

        @Test
        void shouldRejectUnknownCourseOnNullCourseId() {
            CourseEnrollmentService.EnrollmentResult result = service.enroll("S1", null);
            assertFalse(result.success());
        }
    }

    @Nested
    @DisplayName("退课")
    class Drop {

        @Test
        void shouldDropSuccessfully() {
            service.enroll("S1", "CS101");
            CourseEnrollmentService.EnrollmentResult result = service.drop("S1", "CS101");
            assertTrue(result.success());
            assertEquals("退课成功", result.message());
            assertEquals(0, service.findEnrolledCount("CS101"));
        }

        @Test
        void shouldRejectDropWithoutEnrollment() {
            CourseEnrollmentService.EnrollmentResult result = service.drop("S9", "CS101");
            assertFalse(result.success());
            assertEquals("未选修该课程，无法退课", result.message());
        }

        @Test
        void shouldRejectDropUnknownCourse() {
            CourseEnrollmentService.EnrollmentResult result = service.drop("S1", "GONE");
            assertFalse(result.success());
            assertEquals("课程不存在", result.message());
        }

        @Test
        void shouldRejectBlankStudentIdOnDrop() {
            assertThrows(IllegalArgumentException.class, () -> service.drop("", "CS101"));
        }
    }

    @Nested
    @DisplayName("名单查询")
    class Query {

        @Test
        void shouldReturnSortedEnrolledStudents() {
            service.enroll("S3", "CS101");
            service.enroll("S1", "CS101");
            List<String> students = service.enrolledStudents("CS101");
            assertEquals(List.of("S1", "S3"), students);
        }

        @Test
        void shouldThrowWhenCourseMissing() {
            assertThrows(IllegalArgumentException.class, () -> service.enrolledStudents("MISSING"));
        }

        @Test
        void shouldCheckCourseContainsStudent() {
            service.enroll("S1", "CS101");
            assertTrue(service.courseContains("CS101", "S1"));
            assertFalse(service.courseContains("CS101", "S2"));
        }
    }
}
