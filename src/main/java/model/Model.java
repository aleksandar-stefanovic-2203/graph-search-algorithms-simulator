package model;

import java.util.*;

public abstract class Model {
	
	protected Model(ModelType type) { this.type = type; }
	
	public final ModelType getType() { return type; }
	
	public final void subscribe(Observant observer) {
		observers.add(observer);
	}
	
	public final void unsubscribe(Observant observer) {
		observers.remove(observer);
	}
	
	public final void notifyObservers(Event event) {
		for(Observant observer : observers) {
			observer.update(event);
		}
	}
	
	private List<Observant> observers = new ArrayList<>();
	private final ModelType type;
}
