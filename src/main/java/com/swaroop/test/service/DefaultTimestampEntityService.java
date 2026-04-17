package com.swaroop.test.service;

import com.swaroop.test.DefaultTimestampEntity;
import com.swaroop.test.repository.DefaultTimestampEntityRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DefaultTimestampEntityService {

	private final DefaultTimestampEntityRepository repository;

	public DefaultTimestampEntityService(DefaultTimestampEntityRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public DefaultTimestampEntity create(String name) {
		DefaultTimestampEntity entity = new DefaultTimestampEntity();
		entity.setName(name);
		return repository.save(entity);
	}

	@Transactional
	public DefaultTimestampEntity update(Long id, String name) {
		DefaultTimestampEntity entity = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found"));
		entity.setName(name);
		return entity;
	}
}
