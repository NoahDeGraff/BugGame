package bug_colony.behavior;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import bug_colony.entity.Entity;
import bug_colony.simulation.SimulationContext;

public final class BehaviorSelector {
		
	public Optional<? extends Behavior> select(Entity entity, SimulationContext context, Collection<? extends Behavior> behaviors) {
		Objects.requireNonNull(entity);
		Objects.requireNonNull(context);
		Objects.requireNonNull(behaviors);
		
		Behavior best = null;
		double bestUtility = 0.0;
		
		for(Behavior behavior : behaviors) {
			if (behavior == null) continue;
			
			double utility = behavior.getUtility(entity, context);
			if (!Double.isFinite(utility) || utility <= 0) continue;
			
			if (best == null || utility > bestUtility) {
				best = behavior;
				bestUtility = utility;
			}
		}
		
		return Optional.ofNullable(best);
	}
}
