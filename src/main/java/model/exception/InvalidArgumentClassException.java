package model.exception;

@SuppressWarnings("serial")
public class InvalidArgumentClassException extends RuntimeException {
	public InvalidArgumentClassException(int position, Class<?> expectedClass, Class<?> actualClass) {
		super(String.format("Invalid class for argument at position %d: expected %s but got %s", position, expectedClass.getSimpleName(), actualClass.getSimpleName()));
	}
}
