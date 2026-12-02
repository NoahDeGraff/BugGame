package bug_colony.behavior.behaviors;

import java.util.ArrayList;
import java.util.List;

import bug_colony.behavior.Behavior;
import bug_colony.entity.Entity;
import bug_colony.entity.component.DiggingComponent;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.movement.MovementRules;
import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;
import bug_colony.world.Tile;
import bug_colony.world.TunnelRules;

// Starts an excavtion of a suitable neighboring soil tile
public final class DigBehavior implements Behavior {
	public static final double BASE_UTILITY = 0.45;
	public static final double MIN_MOISTURE = 0.30;
	public static final double MAX_MOISTURE = 0.85;
	
	
	@Override
	public String getName() {return "Dig";}

	@Override
	public double getUtility(Entity entity, SimulationContext context) {
		if(!canStart(entity)) {
			return 0.0;
		}
		return findDiggableNeighbors(entity, context).isEmpty() ? 0.0 : BASE_UTILITY;
		
	}

	@Override
	public boolean begin(Entity entity, SimulationContext context) {
		if(!canStart(entity)) return false;
		
		List<Position> candidates = findDiggableNeighbors(entity, context);
		if (candidates.isEmpty()) return false;
		
		Position target = candidates.get(context.getRandom().nextInt(candidates.size()));
		entity.requireComponent(DiggingComponent.class).beginDig(target);
		return true;
		
	}
	
	private static boolean canStart(Entity entity) {
		return entity.hasComponent(PositionComponent.class) 
				&& entity.hasComponent(MovementComponent.class) 
				&& entity.hasComponent(DiggingComponent.class)
				&& ! entity.requireComponent(MovementComponent.class).isMoving()
				&& ! entity.requireComponent(DiggingComponent.class).isDigging();
				
	}
	
	private static List<Position> findDiggableNeighbors(Entity entity, SimulationContext context){
		Position current = entity.requireComponent(PositionComponent.class).getPosition();
		List<Position> candidates = new ArrayList<>(4);
		List<Position> reservedDigTargets = getReservedDigTargets(entity, context);
		
		for(Tile tile : context.getWorld().getGrid().getNeighbors4(current)) {
			if(!tile.getType().isExcavatable()) continue;
			if(!TunnelRules.canExcavateAsSingleWidthTunnel(context.getWorld().getGrid(), tile.getPosition(),reservedDigTargets)) continue;
			double moisture = tile.getMoisture();
			if (moisture < MIN_MOISTURE || moisture > MAX_MOISTURE) continue;
			//if (!MovementRules.canMoveAfterExcavation(entity, context.getWorld(), current, tile.getPosition())) continue;
			//if (isBeingDug(tile.getPosition(), entity, context)) continue;
			candidates.add(tile.getPosition());
		}
		return candidates;
	}
	
//	private static boolean isBeingDug(Position target, Entity requester, SimulationContext context) {
//		for (Entity other : context.getEntityManager().getEntitiesWith(DiggingComponent.class)) {
//			if (other == requester) continue;
//			Position otherTarget = other.requireComponent(DiggingComponent.class).getTarget();
//			if (target.equals(otherTarget)) return true;
//		}
//		return false;
//	}
	
	private static List<Position> getReservedDigTargets(Entity requester, SimulationContext context) {
		List<Position> reserved = new ArrayList<Position>();
		for (Entity other : context.getEntityManager().getEntitiesWith(DiggingComponent.class)) {
			if (other == requester) continue;
			DiggingComponent digging = other.requireComponent(DiggingComponent.class);
			if (digging.isDigging()) {
				reserved.add(digging.getTarget());
			}
		}
		return reserved;
	}
	

}
