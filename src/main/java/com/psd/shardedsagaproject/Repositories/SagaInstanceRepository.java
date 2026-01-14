package com.psd.shardedsagaproject.Repositories;

import com.psd.shardedsagaproject.Entities.SagaInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SagaInstanceRepository extends JpaRepository<SagaInstance,Long> {
}
