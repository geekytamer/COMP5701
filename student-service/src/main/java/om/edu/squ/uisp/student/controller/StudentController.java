package om.edu.squ.uisp.student.controller;

import om.edu.squ.uisp.student.model.Student;
import om.edu.squ.uisp.student.service.StudentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Student> getAllStudents(){
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id){
        return service.getStudent(id);
    }

    @PostMapping(consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public Student saveStudent(@RequestBody Student student){
        return service.save(student);
    }

    @PutMapping(value="/{id}", consumes="application/json")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student student){
        return service.update(id, student);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id){
        service.deleteStudent(id);
    }
}
