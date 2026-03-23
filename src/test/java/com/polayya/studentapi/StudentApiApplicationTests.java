package com.polayya.studentapi;

import com.polayya.studentapi.model.Student;
import com.polayya.studentapi.repository.StudentRepository;
import com.polayya.studentapi.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class StudentApiApplicationTests {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void shouldCreateStudent() {
        Student student = new Student("John", "Doe", "john.doe@test.com", 20, "CS");
        Student saved = studentService.createStudent(student);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("john.doe@test.com");
    }

    @Test
    void shouldGetAllStudents() {
        studentService.createStudent(new Student("Jane", "Doe", "jane@test.com", 21, "Math"));
        studentService.createStudent(new Student("Jake", "Smith", "jake@test.com", 22, "Physics"));
        List<Student> students = studentService.getAllStudents();
        assertThat(students).hasSize(2);
    }

    @Test
    void shouldGetStudentById() {
        Student created = studentService.createStudent(new Student("Tom", "Lee", "tom@test.com", 20, "CS"));
        Student found = studentService.getStudentById(created.getId());
        assertThat(found.getFirstName()).isEqualTo("Tom");
    }

    @Test
    void shouldUpdateStudent() {
        Student created = studentService.createStudent(new Student("Sam", "Green", "sam@test.com", 20, "CS"));
        created.setAge(21);
        created.setCourse("Mathematics");
        Student updated = studentService.updateStudent(created.getId(), created);
        assertThat(updated.getAge()).isEqualTo(21);
        assertThat(updated.getCourse()).isEqualTo("Mathematics");
    }

    @Test
    void shouldDeleteStudent() {
        Student created = studentService.createStudent(new Student("Max", "Blue", "max@test.com", 20, "CS"));
        studentService.deleteStudent(created.getId());
        assertThat(studentRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void shouldSearchStudentsByName() {
        studentService.createStudent(new Student("Alice", "Wonder", "alice@test.com", 20, "CS"));
        studentService.createStudent(new Student("Bob", "Wonder", "bob@test.com", 22, "Math"));
        List<Student> results = studentService.searchStudents("alice");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getFirstName()).isEqualTo("Alice");
    }

    @Test
    void shouldThrowExceptionForDuplicateEmail() {
        studentService.createStudent(new Student("Ann", "Fox", "ann@test.com", 20, "CS"));
        assertThrows(IllegalArgumentException.class, () ->
                studentService.createStudent(new Student("Anna", "Fox", "ann@test.com", 21, "Math")));
    }
}
