package com.ousl.student_management;

import com.ousl.student_management.dto.StudentRequest;
import com.ousl.student_management.entity.Student;
import com.ousl.student_management.controller.StudentController;
import com.ousl.student_management.repository.StudentRepository;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentManagementApplicationTests {

	private final StudentRepository repository =
			mock(StudentRepository.class);

	private final StudentController controller =
			new StudentController(repository);

	private StudentRequest createRequest() {

		StudentRequest request = new StudentRequest();

		request.setName("Test Student");
		request.setCourse("Cloud Computing");

		return request;
	}

	@Test
	void studentCreationTest() {

		Student student = new Student(
				"Test Student", "Cloud Computing");

		assertEquals("Test Student", student.getName());
		assertEquals("Cloud Computing", student.getCourse());
		assertNull(student.getId());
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
	void defaultStudentConstructorTest() {

		Student student = new Student();

		assertNull(student.getId());
		assertNull(student.getName());
		assertNull(student.getCourse());
	}

	@Test
	void studentRequestTest() {

		StudentRequest request = createRequest();

		assertEquals("Test Student", request.getName());
		assertEquals("Cloud Computing", request.getCourse());
	}

	@Test
	void getAllStudentsTest() {

		Student student = new Student(
				"Test Student", "Cloud Computing");

		when(repository.findAll())
				.thenReturn(List.of(student));

		List<Student> result = controller.getAllStudents();

		assertEquals(1, result.size());
		assertEquals("Test Student", result.get(0).getName());

		verify(repository).findAll();
	}

	@Test
	void getEmptyStudentsTest() {

		when(repository.findAll())
				.thenReturn(List.of());

		assertTrue(controller.getAllStudents().isEmpty());
	}

	@Test
	void getStudentByIdTest() {

		Student student = new Student(
				"Test Student", "Cloud Computing");

		when(repository.findById(1L))
				.thenReturn(Optional.of(student));

		var response = controller.getStudentById(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals("Test Student",
				response.getBody().getName());
	}

	@Test
	void studentNotFoundTest() {

		when(repository.findById(1L))
				.thenReturn(Optional.empty());

		var response = controller.getStudentById(1L);

		assertEquals(HttpStatus.NOT_FOUND,
				response.getStatusCode());
	}

	@Test
	void createStudentTest() {

		StudentRequest request = createRequest();

		when(repository.save(any(Student.class)))
				.thenAnswer(invocation ->
						invocation.getArgument(0));

		var response = controller.createStudent(request);

		assertEquals(HttpStatus.CREATED,
				response.getStatusCode());

		assertNotNull(response.getBody());

		assertEquals("Test Student",
				response.getBody().getName());

		assertEquals("Cloud Computing",
				response.getBody().getCourse());

		verify(repository).save(any(Student.class));
	}

	@Test
	void updateStudentTest() {

		Student existingStudent =
				new Student("Original", "Java");

		StudentRequest request = createRequest();

		when(repository.findById(1L))
				.thenReturn(Optional.of(existingStudent));

		when(repository.save(any(Student.class)))
				.thenAnswer(invocation ->
						invocation.getArgument(0));

		var response =
				controller.updateStudent(1L, request);

		assertEquals(HttpStatus.OK,
				response.getStatusCode());

		assertNotNull(response.getBody());

		assertEquals("Test Student",
				response.getBody().getName());

		assertEquals("Cloud Computing",
				response.getBody().getCourse());

		verify(repository).save(existingStudent);
	}

	@Test
	void updateStudentNotFoundTest() {

		when(repository.findById(1L))
				.thenReturn(Optional.empty());

		var response =
				controller.updateStudent(1L, createRequest());

		assertEquals(HttpStatus.NOT_FOUND,
				response.getStatusCode());

		verify(repository, never())
				.save(any(Student.class));
	}

	@Test
	void deleteStudentTest() {

		when(repository.existsById(1L))
				.thenReturn(true);

		var response = controller.deleteStudent(1L);

		assertEquals(HttpStatus.NO_CONTENT,
				response.getStatusCode());

		verify(repository).deleteById(1L);
	}

	@Test
	void deleteStudentNotFoundTest() {

		when(repository.existsById(1L))
				.thenReturn(false);

		var response = controller.deleteStudent(1L);

		assertEquals(HttpStatus.NOT_FOUND,
				response.getStatusCode());

		verify(repository, never()).deleteById(1L);
	}

	@Test
	void studentAddressTest() {

		Student student = new Student(
				"Test Student", "Cloud Computing");

		student.setAddress("Kandy");

		assertEquals("Kandy", student.getAddress());
	}

	@Test
	void createStudentWithAddressTest() {

		StudentRepository repository =
				mock(StudentRepository.class);

		StudentRequest request = new StudentRequest();

		request.setName("Test Student");
		request.setCourse("Cloud Computing");
		request.setAddress("Kandy");

		when(repository.save(any(Student.class)))
				.thenAnswer(invocation ->
						invocation.getArgument(0));

		StudentController controller =
				new StudentController(repository);

		var response = controller.createStudent(request);

		assertEquals(HttpStatus.CREATED,
				response.getStatusCode());

		assertNotNull(response.getBody());

		assertEquals("Kandy",
				response.getBody().getAddress());

		verify(repository).save(any(Student.class));
	}
}