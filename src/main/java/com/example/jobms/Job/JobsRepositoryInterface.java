package com.example.jobms.Job;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobsRepositoryInterface extends JpaRepository<Job, Long> {
}
