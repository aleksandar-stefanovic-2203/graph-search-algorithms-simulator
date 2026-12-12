package core.graph.exception;

@SuppressWarnings("serial")
public class InvalidWeightException extends RuntimeException {
	
	public static final String MESSAGE = "Weight argument must be a whole number greater than or equal to 1.";
	
	public InvalidWeightException() {
		super(MESSAGE);
	}
}
