package model.simulation.config;

import model.*;

public class SimulationConfigModel extends Model {
	
	public SimulationConfigModel() {
		super(ModelType.SIMULATION_CONFIG);
	}
	
	public String getStartNode() {
		return startNode;
	}
	
	public String getEndNode() {
		return endNode;
	}
	
	public String getAlgorithm() {
		return algorithm;
	}
	
	public void set(String startNode, String endNode, String algorithm) {
		this.startNode = startNode;
		this.endNode = endNode;
		this.algorithm = algorithm;
		notifyObservers(new SimulationConfigEvent("SIMULATION_CONFIG_CHANGED"));
	}

	private String startNode;
	private String endNode;
	private String algorithm;
	
}
