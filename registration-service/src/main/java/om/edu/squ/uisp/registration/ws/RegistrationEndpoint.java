package om.edu.squ.uisp.registration.ws;

import om.edu.squ.uisp.registration.model.Enrollment;
import om.edu.squ.uisp.registration.orchestration.RegistrationException;
import om.edu.squ.uisp.registration.orchestration.RegistrationWorkflow;
import om.edu.squ.uisp.registration.ws.gen.*;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.Instant;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * SOAP facade. Translates between the generated XSD types (ws.gen) and the workflow,
 * so the business logic never depends on SOAP classes.
 */
@Endpoint
public class RegistrationEndpoint {

    private static final String NS = WebServiceConfig.NAMESPACE;

    private final RegistrationWorkflow workflow;
    private final DatatypeFactory datatypes;

    public RegistrationEndpoint(RegistrationWorkflow workflow) throws DatatypeConfigurationException {
        this.workflow = workflow;
        this.datatypes = DatatypeFactory.newInstance();
    }

    @PayloadRoot(namespace = NS, localPart = "RegisterCourseRequest")
    @ResponsePayload
    public RegisterCourseResponse register(@RequestPayload RegisterCourseRequest request) {
        RegisterCourseResponse response = new RegisterCourseResponse();
        try {
            Enrollment e = workflow.register(request.getStudentId(), request.getCourseCode(), request.getSemester());
            response.setSuccess(true);
            response.setEnrollmentId(e.getId());
            response.setStatus(EnrollmentStatus.valueOf(e.getStatus().name()));
            response.setMessage("Registered in " + e.getCourseCode() + " for " + e.getSemester());
        } catch (RegistrationException ex) {
            response.setSuccess(false);
            response.setFailureReason(FailureReason.valueOf(ex.getReason().name()));
            response.setMessage(ex.getMessage());
        }
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "DropCourseRequest")
    @ResponsePayload
    public DropCourseResponse drop(@RequestPayload DropCourseRequest request) {
        DropCourseResponse response = new DropCourseResponse();
        try {
            Enrollment e = workflow.drop(request.getStudentId(), request.getCourseCode(), request.getSemester());
            response.setSuccess(true);
            response.setMessage("Dropped " + e.getCourseCode() + " for " + e.getSemester());
        } catch (RegistrationException ex) {
            response.setSuccess(false);
            response.setFailureReason(FailureReason.valueOf(ex.getReason().name()));
            response.setMessage(ex.getMessage());
        }
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "GetStudentEnrollmentsRequest")
    @ResponsePayload
    public GetStudentEnrollmentsResponse enrollments(@RequestPayload GetStudentEnrollmentsRequest request) {
        GetStudentEnrollmentsResponse response = new GetStudentEnrollmentsResponse();
        for (Enrollment e : workflow.enrollmentsOf(request.getStudentId(), request.getSemester())) {
            om.edu.squ.uisp.registration.ws.gen.Enrollment xml = new om.edu.squ.uisp.registration.ws.gen.Enrollment();
            xml.setEnrollmentId(e.getId());
            xml.setStudentId(e.getStudentId());
            xml.setCourseCode(e.getCourseCode());
            xml.setSemester(e.getSemester());
            xml.setStatus(EnrollmentStatus.valueOf(e.getStatus().name()));
            xml.setEnrolledAt(toXml(e.getEnrolledAt()));
            response.getEnrollment().add(xml);
        }
        return response;
    }

    private XMLGregorianCalendar toXml(Instant instant) {
        GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(instant.toEpochMilli());
        return datatypes.newXMLGregorianCalendar(cal);
    }
}
