package bug_colony.behavior;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.ToDoubleFunction;

import bug_colony.entity.Entity;
import bug_colony.entity.component.PositionComponent;
import bug_colony.movement.MovementRules;
import bug_colony.simulation.SimulationContext;
import bug_colony.world.Environment;
import bug_colony.world.Position;
import bug_colony.world.Tile;

// What and ant can sense around it
public final class ScentSensor {
	
	public record Reading(Position position, double scent) {}
	
	private ScentSensor() {}
	
	// Scent on an entity's tile
	public static double scentHere(Entity entity, SimulationContext context) {
		Position current = entity.requireComponent(PositionComponent.class).getPosition();
		return context.getWorld().getEnvironment().getScent(current);
	}
	
//	// scent on every passable neighbor
//	public static List<Reading> passableNeighbors(Entity entity, SimulationContext context){
//		Position current = entity.requireComponent(PositionComponent.class).getPosition();
//		Environment environment = context.getWorld().getEnvironment();
//		List<Reading> readings = new ArrayList<>(4);
//		for (Tile neighbor : context.getWorld().getGrid().getNeighbors4(current)) {
//			if(neighbor.isPassable()) {
//				Position position = neighbor.getPosition();
//				readings.add(new Reading(position, environment.getScent(position)));
//			}
//		}
//		return readings;
//	}
	
	// Scent readings are limited to tiles this entity can legally move to.
	public static List<Reading> reachableNeighbors(Entity entity, SimulationContext context) {
		Position current = entity.requireComponent(PositionComponent.class).getPosition();
		Environment environment = context.getWorld().getEnvironment();
		List<Reading> readings = new ArrayList<>(4);
		for (Tile neighbor : context.getWorld().getGrid().getNeighbors4(current)) {
			Position position = neighbor.getPosition();
			if(MovementRules.canMove(entity, context.getWorld(), current, position)) {
				readings.add(new Reading(position, environment.getScent(position)));
			}
		}
		return readings;
	}
	
	
	public static Position pickWeighted(
			List<Reading> options, ToDoubleFunction<Reading> weight, Random random) {
		Objects.requireNonNull(options);
		Objects.requireNonNull(weight);
		Objects.requireNonNull(random);
		
		double total = 0.0;
		for (Reading option : options) {
			total += Math.max(0.0, weight.applyAsDouble(option));
		}
		if(!(total > 0.0)) {
			return null;
		}
		
		double roll = random.nextDouble() * total;
		Position last = null;
		for(Reading option : options) {
			double w = Math.max(0.0, weight.applyAsDouble(option));
			if (w <= 0.0) continue;
			last = option.position();
			roll -= w;
			if (roll < 0.0) return last;
		}
		return last;
	}
}
