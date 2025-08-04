package com.example.jobms.Job;
import com.example.jobms.DTO.JobDTO;

import java.util.List;

public interface JobServiceInterface {

    List<JobDTO> findAll();
    JobDTO getJobById(Long id);
    void addJob(Job job);
    boolean updateJob(Long id, Job job);
    boolean deleteJob(Long id);

}
