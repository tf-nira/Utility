package io.mosip.reg_status_utility.service;

import io.mosip.reg_status_utility.repository.RegistrationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnonymousProfileJob {

    private static final Logger log = LoggerFactory.getLogger(AnonymousProfileJob.class);

    @Autowired
    private RegistrationRepository registrationRepository;

    @Value("${anonymous.profile.status.code:PROCESSED}")
    private String statusCode;

    @Value("${anonymous.profile.processes:RENEWAL}")
    private List<String> processes;

    @Value("${anonymous.profile.batch.limit:10000}")
    private int batchLimit;

    @Scheduled(cron = "${anonymous.profile.cron.expression}")
    public void run() {
        long start = System.currentTimeMillis();
        try {
            int updated = registrationRepository.updateAnonymousProcess(statusCode, processes, batchLimit);
            log.info("Anonymous profile update: {} rows in {} ms",
                    updated, System.currentTimeMillis() - start);
        } catch (Exception e) {
            log.error("Anonymous profile update failed", e);
        }
    }
}