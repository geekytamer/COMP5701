package om.edu.squ.uisp.registration.orchestration;

/** A business rejection raised by the workflow; carried back to the SOAP client as a failure response. */
public class RegistrationException extends RuntimeException {

    private final FailureReason reason;

    public RegistrationException(FailureReason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public FailureReason getReason() {
        return reason;
    }
}
