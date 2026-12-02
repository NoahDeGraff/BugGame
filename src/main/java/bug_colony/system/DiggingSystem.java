package bug_colony.system;

import java.util.ArrayList;
import java.util.List;

import bug_colony.behavior.behaviors.DigBehavior;
import bug_colony.entity.Entity;
import bug_colony.entity.component.DiggingComponent;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.movement.MovementRules;
import bug_colony.simulation.GameSystem;
import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;
import bug_colony.world.Tile;
import bug_colony.world.TileType;
import bug_colony.world.TunnelRules;

// Advances excavation and turns soil into tunnel
public final class DiggingSystem implements GameSystem {
	public static final double DIG_DURATION_SECONDS = 3.0;
	
	
	@Override
	public void update(SimulationContext context, double deltaTime) {
		for (Entity ant : context.getEntityManager().getEntitiesWith(
				DiggingComponent.class,
				PositionComponent.class,
				MovementComponent.class)) {
			DiggingComponent digging = ant.requireComponent(DiggingComponent.class);
			if(!digging.isDigging()) continue;
			
			Position current = ant.requireComponent(PositionComponent.class).getPosition();
			Position target = digging.getTarget();
			MovementComponent movement = ant.requireComponent(MovementComponent.class);
			if(movement.isMoving() || current.manhattanDistanceTo(target) != 1
					|| !context.getWorld().getGrid().isInBounds(target)) {
				digging.cancelDig();
				continue;
			}
			Tile targetTile = context.getWorld().getGrid().getTile(target);
			double moisture = targetTile.getMoisture();
			List<Position> reservedDigTargets = getOtherDigTargets(ant, context);
			if(!targetTile.getType().isExcavatable()
					|| !TunnelRules.canExcavateAsSingleWidthTunnel(context.getWorld().getGrid(), target, reservedDigTargets)
					|| moisture < DigBehavior.MIN_MOISTURE
					|| moisture > DigBehavior.MAX_MOISTURE) {
				digging.cancelDig();
				continue;
			}
			
			digging.addProgress(deltaTime);
			if (digging.getProgressSeconds() >= DIG_DURATION_SECONDS) {
				targetTile.setType(TileType.TUNNEL);
				digging.finishDig();
				if (MovementRules.canMove(ant, context.getWorld(), current, target)) {
					movement.beginMove(target);
				}
				
			}
			
		}

	}
	
	private static List<Position> getOtherDigTargets(Entity currentAnt, SimulationContext context) {
		List<Position> targets = new ArrayList<Position>();
		for (Entity other : context.getEntityManager().getEntitiesWith(DiggingComponent.class)) {
			if (other == currentAnt) continue;
			DiggingComponent otherDigging = other.requireComponent(DiggingComponent.class);
			if (otherDigging.isDigging()) {
				targets.add(otherDigging.getTarget());
			}
		}
		return targets;
	}

}
