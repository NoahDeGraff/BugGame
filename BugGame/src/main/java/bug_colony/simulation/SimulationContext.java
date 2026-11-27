package bug_colony.simulation;

import java.util.Objects;
import java.util.Random;

import bug_colony.world.World;

public final class SimulationContext {
	
	private final World world;
	private final EntityManager entityManager;
	private final Random random;
	
	public SimulationContext(World world, EntityManager entityManager, Random random) {
		this.world = Objects.requireNonNull(world);
		this.entityManager = Objects.requireNonNull(entityManager);
		this.random = random;
	}
	
	public World getWorld() {
		return world;
	}
	
	public EntityManager getEntityManager() {
		return entityManager;
	}
	
	public Random getRandom() {
		return random;
	}
	
}
