package com.swaroop.test.repository;

import com.swaroop.test.DefaultTimestampEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DefaultTimestampEntityRepository extends JpaRepository<DefaultTimestampEntity, Long> {
}
