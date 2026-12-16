package ui.handlers;

import ui.alert.Alert;
import utilities.exception.BlankArgumentException;

public final class ActionHandler {

	private ActionHandler() {
	}

	public static void execute(Action action) {
		try {
			action.run();
		} catch (BlankArgumentException e) {
			Alert.error("Field cannot be blank.");
		} catch (Exception e) {
			Alert.error(e.getMessage());
		}
	}

	@FunctionalInterface
	public interface Action {
		void run() throws Exception;
	}
}
