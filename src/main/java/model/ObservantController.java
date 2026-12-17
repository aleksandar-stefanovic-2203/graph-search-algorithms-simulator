package model;

import ui.stages.Window;

public abstract class ObservantController<W extends Window, M extends Model> extends Controller<W> implements Observant {
	
	private final M model;

    protected ObservantController(W window, M model) {
    	super(window);
        this.model = model;
        this.model.subscribe(this);
    }
    
    public final M getModel() {
		return model;
	}
    
}
