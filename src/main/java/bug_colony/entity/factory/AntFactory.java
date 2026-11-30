package bug_colony.entity.factory;

import java.util.Objects;
import java.util.random.RandomGenerator;

import bug_colony.entity.Entity;
import bug_colony.entity.component.AntComponent;
import bug_colony.entity.component.DecisionComponent;
import bug_colony.entity.component.DiggingComponent;
import bug_colony.entity.component.EnergyComponent;
import bug_colony.entity.component.HungerComponent;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.entity.component.SurfaceMovementComponent;
import bug_colony.entity.component.WallClimbingComponent;
import bug_colony.simulation.EntityManager;
import bug_colony.world.Position;

public final class AntFactory {
	private final EntityManager entityManager;
	
	public AntFactory(EntityManager entityManager) {
		this.entityManager = Objects.requireNonNull(entityManager);
	}
	
	public Entity createWorker(Position position) {
		Entity ant = entityManager.createEntity();
		ant.addComponent(new AntComponent(AntComponent.Caste.WORKER, 0));
		ant.addComponent(new PositionComponent(position));
		ant.addComponent(new MovementComponent(2.0));
		ant.addComponent(new SurfaceMovementComponent());
		ant.addComponent(new WallClimbingComponent());
		ant.addComponent(new HungerComponent(100.0, 100.0));
		ant.addComponent(new EnergyComponent(100.0, 100.0));
		ant.addComponent(new DecisionComponent());
		ant.addComponent(new DiggingComponent());
		
		return ant;
	}
	
	public void createWorkers(int count, Position topLeft, int width, int height, RandomGenerator random) {
		if (count <= 0 || width <=0 || height <=0) {
			throw new IllegalArgumentException("Invalid worker spawn area or count.");
		}
		Objects.requireNonNull(topLeft);
		Objects.requireNonNull(random);
		for (int i =0; i < count; i++) {
			int x = topLeft.x() + random.nextInt(width);
			int y = topLeft.y() + random.nextInt(height);
			createWorker(new Position(x, y));
		}
	}
}
