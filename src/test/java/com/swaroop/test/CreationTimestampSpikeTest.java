package com.swaroop.test;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class CreationTimestampSpikeTest {

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	void creationTimestampIsAssignedOnInsert() {
		DefaultTimestampEntity entity = new DefaultTimestampEntity();
		entity.setName("initial");

		entityManager.persist(entity);
		entityManager.flush();

		assertThat(entity.getCreatedAt()).isNotNull();
	}

	@Test
	void defaultEntityInsertPopulatesCreatedAtAndLaterMergeCanNullItOut() {
		DefaultTimestampEntity created = new DefaultTimestampEntity();
		created.setName("initial");
		entityManager.persist(created);
		entityManager.flush();
		Instant insertedTimestamp = created.getCreatedAt();
		Long entityId = created.getId();
		assertThat(insertedTimestamp).isNotNull();

		entityManager.clear();
		DefaultTimestampEntity afterInsert = entityManager.find(DefaultTimestampEntity.class, entityId);
		assertThat(afterInsert.getCreatedAt()).isNotNull();
		entityManager.clear();

		DefaultTimestampEntity detached = new DefaultTimestampEntity();
		detached.setId(entityId);
		detached.setName("updated");

		entityManager.merge(detached);
		entityManager.flush();
		entityManager.clear();

		DefaultTimestampEntity reloaded = entityManager.find(DefaultTimestampEntity.class, entityId);

		assertThat(reloaded.getCreatedAt()).isNull();
	}

	@Test
	void updatableFalsePreventsNullFromBeingWrittenDuringMerge() {
		ProtectedTimestampEntity created = new ProtectedTimestampEntity();
		created.setName("initial");
		entityManager.persist(created);
		entityManager.flush();
		Instant insertedTimestamp = created.getCreatedAt();
		Long entityId = created.getId();

		entityManager.clear();

		ProtectedTimestampEntity detached = new ProtectedTimestampEntity();
		detached.setId(entityId);
		detached.setName("updated");

		entityManager.merge(detached);
		entityManager.flush();
		entityManager.clear();

		ProtectedTimestampEntity reloaded = entityManager.find(ProtectedTimestampEntity.class, entityId);

		assertThat(insertedTimestamp).isNotNull();
		assertThat(reloaded.getCreatedAt()).isEqualTo(insertedTimestamp);
	}
}
