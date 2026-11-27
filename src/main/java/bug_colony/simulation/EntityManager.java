package bug_colony.simulation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import bug_colony.entity.Entity;

public final class EntityManager {
	
	private final Map<Integer, Entity> entities = new LinkedHashMap<Integer, Entity>();
	private int nextId = 1;
	
	public Entity createEntity() {
		Entity entity = new Entity(nextId++);
		entities.put(entity.getId(), entity);
		return entity;
	}
	
	public Optional<Entity> getEntity(int id){
		return Optional.ofNullable(entities.get(id));
	}
	
	public boolean removeEntity(int id) {
		return entities.remove(id) != null;
	}
	
	public Collection<Entity> getAllEntities(){
		return Collections.unmodifiableCollection(new ArrayList<>(entities.values()));
	}
	
	public List<Entity> getEntitiesWith(Class<?>... componentTypes){
		List<Entity> matches = new ArrayList<Entity>();
		
		for(Entity entity : entities.values()) {
			boolean matchesAll = true;
			
			for (Class<?> componentType : componentTypes) {
				if (!entity.hasComponent(componentType)) {
					matchesAll = false;
					break;
				}
			}
			
			if (matchesAll) {
				matches.add(entity);
			}
		}
		
		return matches;
	}
	
	public int getEntityCount() {
		return entities.size();
	}
	
	public void clear() {
		entities.clear();
		nextId = 1;
	}
	
}
