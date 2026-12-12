package model;

import java.util.List;
import java.util.Map;

import model.exception.*;

public abstract class Event {

	protected Event(String type, Object... args) {
		validate(type, args);

		this.type = type;
		this.args = List.of(args);
	}

	private final void validate(String type, Object[] args) {
		Map<String, Class<?>[]> validTypes = getValidTypes();

		Class<?>[] expected = validTypes.get(type);
		if (expected == null) {
			throw new InvalidEventTypeException(type, validTypes.keySet());
		}

		if (args.length != expected.length) {
			throw new InvalidArgsLengthException(type, expected.length, args.length);
		}

		for (int i = 0; i < expected.length; i++) {
			if (!expected[i].isInstance(args[i])) {
				throw new InvalidArgumentClassException(i, expected[i], args[i].getClass());
			}
		}
	}

	protected abstract Map<String, Class<?>[]> getValidTypes();

	public String getType() {
		return type;
	}

	public List<Object> getArgs() {
		return args;
	}

	private final String type;
	private final List<Object> args;
}