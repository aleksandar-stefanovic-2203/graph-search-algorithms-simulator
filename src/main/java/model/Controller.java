package model;

import ui.stages.Window;

public abstract class Controller<W extends Window> {
	
	private final W window;
	
	protected Controller(W window) {
		this.window = window;
		this.window.setController(this);
	}
	
	public final W getWindow() {
		return window;
	}
	
}
