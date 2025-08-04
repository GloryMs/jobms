package com.example.jobms.Clients;

import com.example.jobms.external.Company;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="companyms", url="${company-service.url}")
public interface CompanyClient {
    @GetMapping("/Companies/{id}")
    Company getCompany(@PathVariable Long id);
}

