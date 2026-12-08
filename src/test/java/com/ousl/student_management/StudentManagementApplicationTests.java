package com.ousl.student_management;

import com.ousl.student_management.entity.Student;
import com.ousl.student_management.controller.StudentController;
import com.ousl.student_management.repository.StudentRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentManagementApplicationTests {

	@Test
	void studentCreationTest() {
		Student student = new Student(
				"Test Student", "Cloud Computing");

		assertEquals("Test Student", student.getName());
		assertEquals("Cloud Computing", student.getCourse());
	}

	@Test
	void studentUpdateTest() {
		Student student = new Student("Original", "Java");

		student.setName("Updated");
		student.setCourse("Cloud Computing");

		assertEquals("Updated", student.getName());
		assertEquals("Cloud Computing", student.getCourse());
	}

	@Test
	void getAllStudentsTest() {
		StudentRepository repository =
				mock(StudentRepository.class);

		Student student = new Student(
				"Test Student", "Cloud Computing");

		when(repository.findAll())
				.thenReturn(List.of(student));

		StudentController controller =
				new StudentController(repository);

		List<Student> result = controller.getAllStudents();

		assertEquals(1, result.size());
		assertEquals("Test Student", result.get(0).getName());

		verify(repository).findAll();
	}

	@Test
	void studentNotFoundTest() {
		StudentRepository repository =
				mock(StudentRepository.class);

		when(repository.findById(1L))
				.thenReturn(Optional.empty());

		StudentController controller =
				new StudentController(repository);

		assertEquals(404,
				controller.getStudentById(1L)
						.getStatusCode().value());
	}
}