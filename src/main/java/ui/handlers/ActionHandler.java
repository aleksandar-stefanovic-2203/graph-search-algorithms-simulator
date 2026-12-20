package ui.handlers;

import ui.alert.Alert;
import utilities.exception.*;

public final class ActionHandler {

	private ActionHandler() {
	}

	public static void execute(Action action) {
		try {
			action.run();
		} catch (BlankArgumentException | NullArgumentException e) {
			Alert.error("Field is not specified.");
		} catch (Exception e) {
			Alert.error(e.getMessage());
		}
	}

	@FunctionalInterface
	public interface Action {
		void run() throws Exception;
	}
}
