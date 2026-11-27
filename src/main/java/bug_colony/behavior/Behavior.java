package bug_colony.behavior;

import bug_colony.entity.Entity;
import bug_colony.simulation.SimulationContext;

public interface Behavior {
	
	String getName();
	double getUtility(Entity entity, SimulationContext context);
	
	boolean begin(Entity entity, SimulationContext context);

}
