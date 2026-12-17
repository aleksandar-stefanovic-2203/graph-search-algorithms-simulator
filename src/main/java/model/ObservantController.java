package model;

import ui.handlers.EventHandler;
import ui.stages.Window;
import utilities.Validator;

public abstract class ObservantController extends Controller implements Observant {
	
	private final Model model;
	private EventHandler eventHandler;

	protected ObservantController(Window window, Model model) {
		super(window);
		this.model = model;
	}

	protected final void setEventHandler(EventHandler eventHandler) {
		if(this.eventHandler != null) {
			throw new IllegalStateException("Event handler is already set");
		}

		Validator.requireNonNull(eventHandler);
		this.eventHandler = eventHandler;
		this.model.subscribe(this);
	}

	@Override
	public final void update(Event event) {
		if(eventHandler == null) {
			throw new IllegalStateException("Event handler is not set");
		}

		eventHandler.handle(event);
		onEventHandled(event);
	}

	protected void onEventHandled(Event event) {}

	public final Model getModel() {
		return model;
	}

}
