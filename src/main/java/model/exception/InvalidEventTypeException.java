package model.exception;

import java.util.Set;

@SuppressWarnings("serial")
public class InvalidEventTypeException extends RuntimeException {
	public InvalidEventTypeException(String type, Set<String> validTypes) {
		super(String.format("Invalid event type: %s. Valid types are: %s", type, validTypes));
	}
}
