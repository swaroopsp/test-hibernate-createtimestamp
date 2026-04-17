package com.swaroop.test.controller;

import com.swaroop.test.DefaultTimestampEntity;
import com.swaroop.test.service.DefaultTimestampEntityService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/default-entities")
public class DefaultTimestampEntityController {

	private final DefaultTimestampEntityService service;

	public DefaultTimestampEntityController(DefaultTimestampEntityService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	EntityResponse create(@RequestBody EntityRequest request) {
		return EntityResponse.from(service.create(request.name()));
	}

	@PutMapping("/{id}")
	EntityResponse update(@PathVariable Long id, @RequestBody EntityRequest request) {
		return EntityResponse.from(service.update(id, request.name()));
	}

	public record EntityRequest(String name) {
	}

	public record EntityResponse(Long id, String name, java.time.Instant createdAt) {
		static EntityResponse from(DefaultTimestampEntity entity) {
			return new EntityResponse(entity.getId(), entity.getName(), entity.getCreatedAt());
		}
	}
}
