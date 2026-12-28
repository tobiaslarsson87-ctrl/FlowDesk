package se.tobias.flowdesk.cases.common.exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import se.tobias.flowdesk.cases.casehandling.CaseNotFoundException;
import se.tobias.flowdesk.cases.casehandling.CaseTypeNotFoundException;
import se.tobias.flowdesk.cases.casehandling.StepNotFoundException;
import se.tobias.flowdesk.cases.workflow.IllegalTransitionException;
import se.tobias.flowdesk.cases.workflow.InsufficientClearanceException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CaseNotFoundException.class)
    public ProblemDetail handleCaseNotFound(CaseNotFoundException e) {
        logger.warn(e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setProperty("CaseId", e.getCaseId());

        return problem;
    }

    @ExceptionHandler(CaseTypeNotFoundException.class)
    public ProblemDetail handleCaseTypeNotFound(CaseTypeNotFoundException e) {
        logger.warn(e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problem.setProperty("CaseTypeId", e.getCaseId());

        return problem;
    }

    @ExceptionHandler(StepNotFoundException.class)
    public ProblemDetail handleStepNotFound(StepNotFoundException e) {
        logger.warn(e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problem.setProperty("StepId", e.getStepId());

        return problem;
    }

    @ExceptionHandler(IllegalTransitionException.class)
    public ProblemDetail handleIllegalTransition(IllegalTransitionException e) {
        logger.warn(e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problem.setProperty("FromStep", e.getFromStepName());
        problem.setProperty("ToStep", e.getToStepName());

        return problem;
    }

    @ExceptionHandler(InsufficientClearanceException.class)
    public ProblemDetail handleInsufficientClearance(InsufficientClearanceException e) {
        logger.warn(e.getMessage());

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
        problem.setProperty("Clearance", e.getClearance());
        problem.setProperty("RequiredClearance", e.getRequiredClearance());

        return problem;
    }
}
