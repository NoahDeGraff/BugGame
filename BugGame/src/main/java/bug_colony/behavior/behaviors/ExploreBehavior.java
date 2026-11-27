package bug_colony.behavior.behaviors;

import java.util.ArrayList;
import java.util.List;

import bug_colony.behavior.Behavior;
import bug_colony.entity.Entity;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;
import bug_colony.world.Tile;

// Moves an idle entity to a randomly selected passable neighbor tile
public final class ExploreBehavior implements Behavior{
	
	@Override
	public String getName() {return "Explore";}
	
	@Override
	public double getUtility(Entity entity, SimulationContext context) {
		if(!entity.hasComponent(PositionComponent.class)
				|| !entity.hasComponent(MovementComponent.class)) return 0.0;
		MovementComponent movement = entity.requireComponent(MovementComponent.class);
		if (movement.isMoving()) return 0.0;
		return getValidDestinations(entity,context).isEmpty() ? 0.0 : 1.0;
	}
	
	@Override
	public boolean begin(Entity entity, SimulationContext context) {
		List<Position> destinations = getValidDestinations(entity, context);
		if (destinations.isEmpty()) return false;
		Position destination = destinations.get(context.getRandom().nextInt(destinations.size()));
		entity.requireComponent(MovementComponent.class).beginMove(destination);
		return true;
		
		
	}
	
	private List<Position> getValidDestinations(Entity entity, SimulationContext context){
		Position current = entity.requireComponent(PositionComponent.class).getPosition();
		List<Position> destinations = new ArrayList<Position>(4);
		for(Tile neighbor : context.getWorld().getGrid().getNeighbors4(current)) {
			if(neighbor.isPassable()) destinations.add(neighbor.getPosition());
		}
		return destinations;
	}
}
