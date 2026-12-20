package model;

import java.util.List;

import ui.handlers.EventHandler;
import ui.stages.Window;
import utilities.Validator;

public abstract class ObservantController extends Controller implements Observant {
	
	private final List<Model> models;
	private EventHandler eventHandler;

	protected ObservantController(Window window, List<Model> models) {
		super(window);
		this.models = models;
	}

	protected final void setEventHandler(EventHandler eventHandler) {
		if(this.eventHandler != null) {
			throw new IllegalStateException("Event handler is already set");
		}

		Validator.requireNonNull(eventHandler);
		this.eventHandler = eventHandler;
		for(Model model : models) {
			model.subscribe(this);
		}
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

	public final Model getModel(ModelType type) {
		for(Model model: models) {
			if(model.getType() == type) {
				return model;
			}
		}

		throw new IllegalArgumentException("Model of type " + type + " not found");
	}

}
