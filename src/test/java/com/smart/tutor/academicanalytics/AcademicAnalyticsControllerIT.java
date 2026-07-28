package com.smart.tutor.academicanalytics;

import com.smart.tutor.analytics.LearningAnalyticsService;
import com.smart.tutor.insights.InsightsTestFixtures;
import com.smart.tutor.learningpath.GoalLearningPathService;
import com.smart.tutor.model.Classroom;
import com.smart.tutor.model.Course;
import com.smart.tutor.model.Enrollment;
import com.smart.tutor.model.Student;
import com.smart.tutor.repository.ClassroomRepository;
import com.smart.tutor.repository.CourseRepository;
import com.smart.tutor.repository.EnrollmentRepository;
import com.smart.tutor.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AcademicAnalyticsControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @MockBean
    private LearningAnalyticsService learningAnalyticsService;

    @MockBean
    private GoalLearningPathService goalLearningPathService;

    private Long classroomId;

    @BeforeEach
    void setUp() {
        Student student = new Student();
        student.setName("Grace Hopper");
        student.setEmail("grace-" + System.nanoTime() + "@example.com");
        Long studentId = studentRepository.save(student).getId();

        Course course = new Course();
        course.setTitle("Algebra I");
        course.setSubject("math");
        Long courseId = courseRepository.save(course).getId();

        Classroom classroom = new Classroom();
        classroom.setName("Period 3");
        classroom.setCourseId(courseId);
        classroom.setTeacherName("Ms. Turing");
        classroomId = classroomRepository.save(classroom).getId();

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setClassroomId(classroomId);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollment.setStatus("ACTIVE");
        enrollmentRepository.save(enrollment);

        when(learningAnalyticsService.preview(anyLong())).thenReturn(InsightsTestFixtures.analyticsReport());
        when(goalLearningPathService.preview(anyLong())).thenReturn(InsightsTestFixtures.learningPathResult());
    }

    @Test
    void classroomAnalyticsAggregatesEnrolledStudents() throws Exception {
        mockMvc.perform(get("/api/academic-analytics/classroom/{classroomId}", classroomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.studentCount").value(1))
                .andExpect(jsonPath("$.scopeType").value("CLASSROOM"));
    }

    @Test
    void teacherAnalyticsResolvesByTeacherName() throws Exception {
        mockMvc.perform(get("/api/academic-analytics/teacher").param("teacherName", "Ms. Turing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.studentCount").value(1));
    }

    @Test
    void exportClassroomCsvReturnsCsv() throws Exception {
        mockMvc.perform(get("/api/academic-analytics/export/classroom/{classroomId}/csv", classroomId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
    }
}
