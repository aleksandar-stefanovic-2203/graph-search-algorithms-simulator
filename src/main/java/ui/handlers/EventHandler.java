package ui.handlers;

import model.Controller;
import model.Event;
import utilities.Validator;

public abstract class EventHandler {

	private final Controller controller;

	protected EventHandler(Controller controller) {
		Validator.requireNonNull(controller);
		this.controller = controller;
	}

	protected final Controller getController() {
		return controller;
	}

	public abstract void handle(Event event);
}
