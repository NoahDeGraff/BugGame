package bug_colony.system;

import java.util.List;

import bug_colony.behavior.Behavior;
import bug_colony.behavior.BehaviorSelector;
import bug_colony.behavior.behaviors.DigBehavior;
import bug_colony.behavior.behaviors.ExploreBehavior;
import bug_colony.behavior.behaviors.FollowScentBehavior;
import bug_colony.entity.Entity;
import bug_colony.entity.component.AntComponent;
import bug_colony.entity.component.DecisionComponent;
import bug_colony.entity.component.DiggingComponent;
import bug_colony.entity.component.MovementComponent;
import bug_colony.simulation.GameSystem;
import bug_colony.simulation.SimulationContext;

// Chooses activity for idle ants
public final class AntDecisionSystem implements GameSystem{
	private static final double DECISION_INTERVAL_SECONDS = 0.20;
	private final BehaviorSelector selector = new BehaviorSelector();
	
	// Add all ant behaviors here
	private final List<Behavior> behaviors = List.of(
			new ExploreBehavior(), 
			new FollowScentBehavior(), 
			new DigBehavior());
	
	@Override
	public void update(SimulationContext context, double deltaTime) {
		for(Entity ant : context.getEntityManager().getEntitiesWith(
				AntComponent.class, DecisionComponent.class, MovementComponent.class)) {
			DecisionComponent decision = ant.requireComponent(DecisionComponent.class);
			decision.update(deltaTime);
			MovementComponent movement = ant.requireComponent(MovementComponent.class);
			
			// Add in component conditions which block decision making here
			if(!movement.isMoving() 
					&& !ant.requireComponent(DiggingComponent.class).isDigging()
					&& decision.canDecide()
					) {
				selector.select(ant, context, behaviors).ifPresent(behavior ->{
					if(behavior.begin(ant, context)) {
						decision.setCurrentBehavior(behavior.getName());
						decision.setDecisionCooldown(DECISION_INTERVAL_SECONDS);
					}
				});
			}
		}
	}
}
