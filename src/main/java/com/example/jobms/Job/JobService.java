package com.example.jobms.Job;

import com.example.jobms.Clients.CompanyClient;
import com.example.jobms.Clients.ReviewClient;
import com.example.jobms.DTO.JobDTO;
import com.example.jobms.Mapper.JobMapper;
import com.example.jobms.external.Company;
import com.example.jobms.external.Review;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobService implements JobServiceInterface {

    JobsRepositoryInterface JobsRepository;
    @Autowired
    RestTemplate restTemplate;
    int attempts = 0;

    private CompanyClient companyClient;
    private ReviewClient  reviewClient;

    public JobService(JobsRepositoryInterface jobsRepository, CompanyClient companyClient, ReviewClient reviewClient) {
        this.JobsRepository = jobsRepository;
        this.companyClient = companyClient;
        this.reviewClient = reviewClient;
    }

    @Override
    //@CircuitBreaker(name ="companyBreaker", fallbackMethod = "companyBreakerFallback")
    //@Retry(name ="companyBreaker", fallbackMethod = "companyBreakerFallback")
    @RateLimiter(name ="companyBreaker", fallbackMethod = "companyBreakerFallback")
    public List<JobDTO> findAll() {
        //System.out.println("Attempt : " + ++attempts);
        List<Job> jobs = JobsRepository.findAll();

        return jobs.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<String> companyBreakerFallback(Exception e) {
        List<String> list = new ArrayList<>();
        list.add("Something went wrong");
        return list;
    }

    private JobDTO convertToDTO(Job job) {
//        Company company = restTemplate.getForObject("http://COMPANYMS:8081/Companies/" + job.getCompanyId(),
//                Company.class);
//        ResponseEntity<List<Review>> reviewResponse = restTemplate.exchange("http://REVIEWMS:8083/reviews?companyId=" +
//                job.getCompanyId(), HttpMethod.GET, null, new ParameterizedTypeReference<List<Review>>() {});
//        List<Review> reviews = reviewResponse.getBody();

        try{
            Company company = companyClient.getCompany(job.getCompanyId());
            List<Review> reviews = reviewClient.getReviews(job.getCompanyId());
            JobDTO jobDTO = JobMapper.mapJobDTO(job, company, reviews);
            return jobDTO;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    @Override
    public JobDTO getJobById(Long id) {
        Job job = JobsRepository.findById(id).orElse(null);

        return convertToDTO(job);
    }

    @Override
    public void addJob(Job job) {
        JobsRepository.save(job);
    }

    @Override
    public boolean updateJob(Long id, Job job) {
        Optional<Job> jobOptional = JobsRepository.findById(id);
        if (jobOptional.isPresent()) {
            Job jobToUpdate = jobOptional.get();
            jobToUpdate.setTitle(job.getTitle());
            jobToUpdate.setDescription(job.getDescription());
            jobToUpdate.setMinSalary(job.getMinSalary());
            jobToUpdate.setMaxSalary(job.getMaxSalary());
            jobToUpdate.setLocation(job.getLocation());
            JobsRepository.save(jobOptional.get());
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteJob(Long id) {
            if (JobsRepository.existsById(id)) {
                JobsRepository.deleteById(id);
                return true;
            }
        return false;
    }
}
