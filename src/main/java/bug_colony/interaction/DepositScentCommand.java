package bug_colony.interaction;

import java.util.Objects;

import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;

// Adds scent to a tile that is in bounds and passable.
public record DepositScentCommand(Position position, double amount) implements SimulationCommand {

	public DepositScentCommand {
		Objects.requireNonNull(position);
		if(!Double.isFinite(amount) || amount <=0.0) {
			throw new IllegalArgumentException("Scent amount must be positive and finite.");
		}
	}
	
	@Override
	public void apply(SimulationContext context) {
		context.getWorld().getEnvironment().addScent(position, amount);
	}

}
