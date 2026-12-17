package om.edu.squ.uisp.course.controller;

import jakarta.validation.Valid;
import om.edu.squ.uisp.course.dto.CourseRequest;
import om.edu.squ.uisp.course.dto.CourseResponse;
import om.edu.squ.uisp.course.dto.EligibilityRequest;
import om.edu.squ.uisp.course.dto.EligibilityResponse;
import om.edu.squ.uisp.course.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CourseResponse> getAllCourses(@RequestParam(required = false) String department) {
        return department == null || department.isBlank()
                ? courseService.getAllCourses()
                : courseService.getCoursesByDepartment(department);
    }

    @GetMapping(produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> getAllCoursesXml(@RequestParam(required = false) String department) {
        List<CourseResponse> courses = department == null || department.isBlank()
                ? courseService.getAllCourses()
                : courseService.getCoursesByDepartment(department);
        String items = courses.stream().map(this::toCourseXml).collect(Collectors.joining());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_XML)
                .body("<?xml version=\"1.0\" encoding=\"UTF-8\"?><courses>" + items + "</courses>");
    }

    /** Official JSON contract consumed by Registration Service's CourseClient. */
    @GetMapping(value = "/{courseCode}", produces = MediaType.APPLICATION_JSON_VALUE)
    public CourseResponse getCourse(@PathVariable String courseCode) {
        return courseService.getCourseByCode(courseCode);
    }

    @GetMapping(value = "/{courseCode}", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> getCourseXml(@PathVariable String courseCode) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_XML)
                .body("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + toCourseXml(courseService.getCourseByCode(courseCode)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseRequest request) {
        CourseResponse created = courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping(value = "/{courseCode}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CourseResponse updateCourse(@PathVariable String courseCode,
                                       @Valid @RequestBody CourseRequest request) {
        return courseService.updateCourse(courseCode, request);
    }

    @DeleteMapping("/{courseCode}")
    public ResponseEntity<Void> deleteCourse(@PathVariable String courseCode) {
        courseService.deleteCourse(courseCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{courseCode}/check-eligibility", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public EligibilityResponse checkEligibility(@PathVariable String courseCode,
                                                @RequestBody(required = false) EligibilityRequest request) {
        List<String> completed = request == null ? List.of() : request.completedCoursesOrEmpty();
        return courseService.checkEligibility(courseCode, completed);
    }

    @PostMapping(value = "/{courseCode}/check-eligibility", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> checkEligibilityXml(@PathVariable String courseCode,
                                                       @RequestBody(required = false) EligibilityRequest request) {
        List<String> completed = request == null ? List.of() : request.completedCoursesOrEmpty();
        EligibilityResponse response = courseService.checkEligibility(courseCode, completed);
        String missing = response.missingPrerequisites().stream()
                .map(value -> "<prerequisite>" + xmlEscape(value) + "</prerequisite>")
                .collect(Collectors.joining());
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><eligibilityResponse>"
                + "<eligible>" + response.eligible() + "</eligible>"
                + "<courseCode>" + xmlEscape(response.courseCode()) + "</courseCode>"
                + "<remainingSeats>" + response.remainingSeats() + "</remainingSeats>"
                + "<missingPrerequisites>" + missing + "</missingPrerequisites>"
                + "<message>" + xmlEscape(response.message()) + "</message>"
                + "</eligibilityResponse>";
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_XML).body(xml);
    }

    /** Official COMP5701 endpoint; the shorter legacy path remains supported. */
    @PostMapping(value = {"/{courseCode}/seats/reserve", "/{courseCode}/reserve"},
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CourseResponse reserveSeat(@PathVariable String courseCode) {
        return courseService.reserveSeat(courseCode);
    }

    /** Official COMP5701 endpoint; the shorter legacy path remains supported. */
    @PostMapping(value = {"/{courseCode}/seats/release", "/{courseCode}/release"},
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CourseResponse releaseSeat(@PathVariable String courseCode) {
        return courseService.releaseSeat(courseCode);
    }

    private String toCourseXml(CourseResponse course) {
        String prerequisites = course.prerequisites().stream()
                .map(value -> "<prerequisite>" + xmlEscape(value) + "</prerequisite>")
                .collect(Collectors.joining());
        return "<course>"
                + "<courseCode>" + xmlEscape(course.courseCode()) + "</courseCode>"
                + "<title>" + xmlEscape(course.title()) + "</title>"
                + "<department>" + xmlEscape(course.department()) + "</department>"
                + "<credits>" + course.credits() + "</credits>"
                + "<capacity>" + course.capacity() + "</capacity>"
                + "<availableSeats>" + course.availableSeats() + "</availableSeats>"
                + "<offered>" + course.offered() + "</offered>"
                + "<prerequisites>" + prerequisites + "</prerequisites>"
                + "</course>";
    }

    private String xmlEscape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
