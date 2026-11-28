package bug_colony.behavior.behaviors;

import bug_colony.behavior.Behavior;
import bug_colony.entity.Entity;
import bug_colony.simulation.SimulationContext;

public final class DigBehavior implements Behavior {

	@Override
	public String getName() {return "Dig";}

	@Override
	public double getUtility(Entity entity, SimulationContext context) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public boolean begin(Entity entity, SimulationContext context) {
		// TODO Auto-generated method stub
		return false;
	}

}
