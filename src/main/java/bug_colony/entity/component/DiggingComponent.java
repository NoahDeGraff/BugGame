package bug_colony.entity.component;

import java.util.Objects;

import bug_colony.world.Position;

public final class DiggingComponent implements Component {
	
	private Position target;
	private double progressSeconds;
	
	public boolean isDigging() {
		return target != null;
	}
	
	public Position getTarget() {
		return target;
	}
	
	public double getProgressSeconds() {
		return progressSeconds;
	}
	
	public void beginDig(Position target) {
		if(isDigging()) {
			throw new IllegalArgumentException("Ant is already digging.");
		}
		this.target = Objects.requireNonNull(target);
		this.progressSeconds = 0.0;
	}
	
	public void addProgress(double deltaTime) {
		if(!isDigging() || !Double.isFinite(deltaTime) || deltaTime < 0.0) {
			throw new IllegalArgumentException("Invalid digging progress");
		}
		progressSeconds += deltaTime;
	}
	
	public void finishDig() {
		target = null;
		progressSeconds = 0.0;
	}
	
	public void cancelDig() {
		finishDig();
	}
		
}
