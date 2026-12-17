package model;

import ui.stages.Window;

public abstract class Controller {
	
	private final Window window;
	
	protected Controller(Window window) {
		this.window = window;
		this.window.setController(this);
	}
	
	public final Window getWindow() {
		return window;
	}
	
}
