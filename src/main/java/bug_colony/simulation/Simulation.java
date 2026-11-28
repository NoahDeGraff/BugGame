package bug_colony.simulation;

import java.util.Objects;
import java.util.Random;

import bug_colony.interaction.CommandQueue;
import bug_colony.interaction.SimulationCommand;
import bug_colony.world.World;

public final class Simulation {
	
	private final World world;
	private final EntityManager entityManager;
	private final SystemManager systemManager;
	private final SimulationContext context;
	private final CommandQueue commandQueue = new CommandQueue();
	
	private long tick;
	private double simulationTimeSeconds;
	private volatile SimulationSnapshot renderSnapshot;
	
	public Simulation(World world, SystemManager systemManager) {
		this.world = Objects.requireNonNull(world);
		this.systemManager = Objects.requireNonNull(systemManager);
		this.entityManager = new EntityManager();
		this.context = new SimulationContext(world, entityManager, new Random(20261127L));
		this.renderSnapshot = SimulationSnapshot.capture(this);
		
	}
	
	public void update(double deltaTime) {
		if(!Double.isFinite(deltaTime) || deltaTime <= 0.0) {
			throw new IllegalArgumentException("Delta time must be a positive finite number.");
		}
		
		// Order matters: player input first, then enviornment changes, 
		// then ants sense the world
		commandQueue.drain(context);
		world.getEnvironment().update(deltaTime);
		systemManager.update(context, deltaTime);
		tick++;
		simulationTimeSeconds += deltaTime;
		renderSnapshot = SimulationSnapshot.capture(this);
	}
	
	// Safe to call from any thread, applies at start of next tick
	public void submitCommand(SimulationCommand command) {
		commandQueue.submit(command);
	}
	
	public void refreshRenderSnapshot() {
		renderSnapshot = SimulationSnapshot.capture(this);
	}
	
	public SimulationSnapshot getRenderSnapshot() {
		return renderSnapshot;
	}
	
	
	public World getWorld() {
		return world;
	}
	
	public EntityManager getEntityManager() {
		return entityManager;
	}

	public SystemManager getSystemManager() {
		return systemManager;
	}
	
    public java.util.Random getContextRandom() {
        return context.getRandom();
    }

	public long getTick() {
		return tick;
	}

	public double getSimulationTimeSeconds() {
		return simulationTimeSeconds;
	}
	

}
