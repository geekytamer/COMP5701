package om.edu.squ.uisp.registration.orchestration;

/** Why a registration step was rejected. Names match the FailureReason type in registration.xsd. */
public enum FailureReason {
    STUDENT_NOT_FOUND,
    STUDENT_NOT_ELIGIBLE,
    COURSE_NOT_FOUND,
    COURSE_NOT_OFFERED,
    PREREQUISITES_NOT_MET,
    NO_SEATS_AVAILABLE,
    FINANCIAL_HOLD,
    ALREADY_ENROLLED,
    NOT_ENROLLED,
    SERVICE_UNAVAILABLE
}
