package om.edu.squ.uisp.student.service;

import om.edu.squ.uisp.student.model.Student;
import om.edu.squ.uisp.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {
        this.repo = repo;
    }

    public List<Student> getAll(){
        return repo.findAll();
    }


    public Student getStudent(Long id){
        Student student = repo.findById(id).orElse(null);
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        return student;
    }

    public Student save(Student student){
        student.setStudentId(null);
        return repo.save(student);
    }

    public Student update(Long id, Student student){
        getStudent(id);
        student.setStudentId(id);
        return repo.save(student);
    }

    public void deleteStudent(Long id){
        getStudent(id);
        repo.deleteById(id);
    }
}
