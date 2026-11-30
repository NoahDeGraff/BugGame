package bug_colony.system;

import bug_colony.entity.Entity;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.movement.MovementRules;
import bug_colony.simulation.GameSystem;
import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;

public final class MovementSystem implements GameSystem {

	@Override
	public void update(SimulationContext context, double deltaTime) {
		for(Entity entity : context.getEntityManager().getEntitiesWith(
				PositionComponent.class, MovementComponent.class)) {
			MovementComponent movement = entity.requireComponent(MovementComponent.class);
			if(!movement.isMoving()) continue;
			
			Position current = entity.requireComponent(PositionComponent.class).getPosition();
			Position destination = movement.getDestination();
			if(!MovementRules.canMove(entity, context.getWorld(), current, destination)) {
				movement.cancelMove();
				continue;
			}
			
			movement.addProgress(movement.getTilesPerSecond() * deltaTime);
			if (movement.isComplete()) {
				entity.requireComponent(PositionComponent.class).setPosition(destination);
				movement.finishMove();
			}
			
		}

	}
	

}
