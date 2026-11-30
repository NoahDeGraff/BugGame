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
import bug_colony.world.Tile;

// Moves an idle entity to a randomly selected passable neighbor tile
public final class ExploreBehavior implements Behavior{
	
	
	// Low constant utility. any real scent will beat this
	public static final double BASE_UTILITY = 0.25;
	
	// Extra weight on a strongly scented neighbor
	public static final double SCENT_BIAS = 3.0;
	
	// Level when neighbor gets half of the extra weight
	public static final double SCENT_HALF_SATURATION = 1.0;
	
	@Override
	public String getName() {return "Explore";}
	
	@Override
	public double getUtility(Entity entity, SimulationContext context) {
		if(!entity.hasComponent(PositionComponent.class)
				|| !entity.hasComponent(MovementComponent.class)) return 0.0;
		MovementComponent movement = entity.requireComponent(MovementComponent.class);
		if (movement.isMoving()) return 0.0;
		
		return ScentSensor.reachableNeighbors(entity, context).isEmpty() ? 0.0 : BASE_UTILITY;		
	}
	
	@Override
	public boolean begin(Entity entity, SimulationContext context) {
		
		List<Reading> options = ScentSensor.reachableNeighbors(entity, context);
		Position destination = ScentSensor.pickWeighted(options, reading -> weightOf(reading.scent()), context.getRandom());
		if(destination == null) return false;
		
		entity.requireComponent(MovementComponent.class).beginMove(destination);
		return true;
		
	}
	
	private static double weightOf(double scent) {
		return 1.0 + SCENT_BIAS * scent / (scent + SCENT_HALF_SATURATION);
	}
}
