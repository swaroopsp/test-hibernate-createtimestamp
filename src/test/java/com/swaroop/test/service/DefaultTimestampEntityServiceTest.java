package com.swaroop.test.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.swaroop.test.DefaultTimestampEntity;
import com.swaroop.test.repository.DefaultTimestampEntityRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@DataJpaTest
@Import(DefaultTimestampEntityService.class)
class DefaultTimestampEntityServiceTest {

	@Autowired
	private DefaultTimestampEntityService service;

	@Autowired
	private DefaultTimestampEntityRepository repository;

	@Test
	void createPersistsEntityAndAssignsCreationTimestamp() {
		DefaultTimestampEntity created = service.create("initial");
		DefaultTimestampEntity reloaded = repository.findById(created.getId()).orElseThrow();

		assertThat(reloaded).isNotNull();
		assertThat(reloaded.getName()).isEqualTo("initial");
		assertThat(reloaded.getCreatedAt()).isNotNull();
	}

	@Test
	void updateChangesNameAndKeepsCreationTimestamp() {
		DefaultTimestampEntity created = service.create("initial");
		Instant insertedTimestamp = created.getCreatedAt();
		Long entityId = created.getId();

		DefaultTimestampEntity updated = service.update(entityId, "updated");
		DefaultTimestampEntity reloaded = repository.findById(entityId).orElseThrow();

		assertThat(updated.getId()).isEqualTo(entityId);
		assertThat(reloaded.getName()).isEqualTo("updated");
		assertThat(reloaded.getCreatedAt()).isEqualTo(insertedTimestamp);
	}

	@Test
	void updateChangesNameAndKeepsCreationTimestamp_Shows@CreationTimestampColumnSetsToNull() {
		DefaultTimestampEntity created = service.create("initial");
		Instant insertedTimestamp = created.getCreatedAt();
		Long entityId = created.getId();

		DefaultTimestampEntity updated = service.update(entityId, "updated");
		DefaultTimestampEntity reloaded = repository.findById(entityId).orElseThrow();

		assertThat(updated.getId()).isEqualTo(entityId);
		assertThat(reloaded.getName()).isEqualTo("updated");
		assertThat(reloaded.getCreatedAt()).isEqualTo(insertedTimestamp);
	}

	@Test
	void updateMissingEntityReturnsNotFound() {
		assertThatThrownBy(() -> service.update(999L, "updated"))
				.isInstanceOf(ResponseStatusException.class)
				.satisfies(error -> assertThat(((ResponseStatusException) error).getStatusCode())
						.isEqualTo(HttpStatus.NOT_FOUND));
	}
}
