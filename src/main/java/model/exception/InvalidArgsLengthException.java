package model.exception;

@SuppressWarnings("serial")
public class InvalidArgsLengthException extends RuntimeException {
	public InvalidArgsLengthException(String type, int expectedLength, int actualLength) {
		super(String.format("Invalid number of arguments for event type: %s. Expected: %d, Actual: %d", type, expectedLength, actualLength));
	}
}
