package bug_colony.behavior.behaviors;

import java.util.ArrayList;
import java.util.List;

import bug_colony.behavior.Behavior;
import bug_colony.behavior.ScentSensor;
import bug_colony.behavior.ScentSensor.Reading;
import bug_colony.entity.Entity;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;

// Moves an idle ant one step towards stronger scent
public final class FollowScentBehavior implements Behavior {

	public static final double HALF_SATURATION = 1.0;
	
	public static final double MIN_GRADIENT = 0.01;
	
	
	@Override
	public String getName() {return "FollowScent";}

	@Override
	public double getUtility(Entity entity, SimulationContext context) {
		if(!canAct(entity)) return 0.0;
		
		double here = ScentSensor.scentHere(entity, context);
		double best = 0.0;
		for(Reading reading : uphill(entity, context, here)) {
			best = Math.max(best, reading.scent());
		}
		return best / (best + HALF_SATURATION); //0 when nothing is uphill;
	}

	@Override
	public boolean begin(Entity entity, SimulationContext context) {
		if(!canAct(entity)) return false;
		
		double here = ScentSensor.scentHere(entity, context);
		List<Reading> options = uphill(entity, context, here);
		
		// Weight by how much stronger each neighbor is
		Position destination = ScentSensor.pickWeighted(options, reading -> reading.scent() - here, context.getRandom());
		if (destination == null) return false;
		
		entity.requireComponent(MovementComponent.class).beginMove(destination);
		return true;
	}
	
	
	private boolean canAct(Entity entity) {
		if(!entity.hasComponent(PositionComponent.class) || !entity.hasComponent(MovementComponent.class)) {
			return false;
		}
		return !entity.requireComponent(MovementComponent.class).isMoving();
	}
	
	private List<Reading> uphill(Entity entity, SimulationContext context, double here){
		List<Reading> result = new ArrayList<>(4);
		for(Reading reading : ScentSensor.reachableNeighbors(entity, context)) {
			if(reading.scent() > here + MIN_GRADIENT) {
				result.add(reading);
			}
		}
		return result;
	}

}
