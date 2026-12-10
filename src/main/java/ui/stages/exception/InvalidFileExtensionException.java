package ui.stages.exception;

@SuppressWarnings("serial")
public class InvalidFileExtensionException extends RuntimeException {
	public InvalidFileExtensionException(String fileName, String expectedExtension) {
		super(String.format("Invalid file extension for file '%s'. Expected extension: '%s'", fileName, expectedExtension));
	}
}
