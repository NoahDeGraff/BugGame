package bug_colony.entity.component;

import bug_colony.behavior.Behavior;
import bug_colony.world.Position;

public final class DecisionComponent implements Component{
	private String currentBehavior;
	private double decisionCooldown;
	
	public String getCurrentBehavior() {return currentBehavior;}
	public void setCurrentBehavior(String currentBehavior) {this.currentBehavior = currentBehavior;}
	public double getDecisionCooldown() { return decisionCooldown; }
	public void setDecisionCooldown(double seconds) {
		if(!Double.isFinite(seconds) || seconds < 0) {
			throw new IllegalArgumentException("Decision cooldown must be finite and non-negative.");
		}
		decisionCooldown = seconds;
	}
	
	public void update(double deltaTime) {
		decisionCooldown = Math.max(0.0, decisionCooldown - deltaTime);
	}
	public boolean canDecide() {return decisionCooldown <= 0.0;}
	
}
