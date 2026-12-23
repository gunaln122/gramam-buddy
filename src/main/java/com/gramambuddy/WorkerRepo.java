package com.gramambuddy;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WorkerRepo extends JpaRepository<Worker, Long> {}