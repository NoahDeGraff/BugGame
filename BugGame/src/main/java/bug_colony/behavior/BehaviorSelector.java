package bug_colony.behavior;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import bug_colony.entity.Entity;
import bug_colony.simulation.SimulationContext;

public final class BehaviorSelector {
	
	private List<Behavior> behaviors;
	
	
	
	public Optional<? extends Behavior> select(Entity entity, SimulationContext context, Collection<? extends Behavior> behaviors) {
		Objects.requireNonNull(entity);
		Objects.requireNonNull(context);
		Objects.requireNonNull(behaviors);
		return behaviors.stream()
				.filter(Objects::nonNull)
				.filter(behavior -> {
					double utility = behavior.getUtility(entity, context);
					return Double.isFinite(utility) && utility > 0.0;
				}).max(Comparator.comparingDouble(
						behavior -> behavior.getUtility(entity, context)));
	}
}
