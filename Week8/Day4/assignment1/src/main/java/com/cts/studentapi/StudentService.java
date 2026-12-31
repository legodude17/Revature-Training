package com.cts.studentapi;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Methods are synchronized because the ArrayList is shared by all requests.
@Service
public class StudentService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public synchronized Student addStudent(Student student) {
        validate(student);
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        return studentRepository.save(student);
    }

    public synchronized List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public synchronized Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    public synchronized void deleteStudent(Long id) {
        studentRepository.delete(getStudent(id));
    }

    private void validate(Student student) {
        String name = student.getName();
        if (name == null || name.isBlank() || name.length() < 3 || name.length() > 30) {
            throw badRequest("Name is required and must contain 3-30 characters");
        }

        Integer age = student.getAge();
        if (age == null || age < 18 || age > 60) {
            throw badRequest("Age must be between 18 and 60");
        }

        String email = student.getEmail();
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw badRequest("A valid email address is required");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
