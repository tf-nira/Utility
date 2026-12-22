package io.mosip.reg_status_utility.repository;

import io.mosip.reg_status_utility.dto.StatusCodeCountProjection;
import io.mosip.reg_status_utility.entity.RegistrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
public interface RegistrationRepository extends JpaRepository<RegistrationEntity, String> {

    @Modifying
    @Transactional
    @Query(value = "UPDATE regprc.registration SET status_code = 'PROCESSING' WHERE status_code = 'RESUMABLE' AND reg_stage_name IN ('MVSStage','ManualAdjudicationStage')", nativeQuery = true)
    void updateStatusCodes ();

    @Modifying
    @Transactional
    @Query(value = "WITH batch AS ( " +
            "    SELECT reg_id " +
            "    FROM regprc.registration " +
            "    WHERE status_code = :statusCode " +
            "      AND process IN (:processes) " +
            "      AND pause_rule_ids IS NULL " +
            "    LIMIT :batchLimit " +
            ") " +
            "UPDATE regprc.registration AS r " +
            "SET pause_rule_ids = 'AVAILABLE', " +
            "    is_anonymous_profile_added = FALSE " +
            "FROM batch " +
            "WHERE r.reg_id = batch.reg_id",
            nativeQuery = true)
    int updateAnonymousProcess(@Param("statusCode") String statusCode,
                               @Param("processes") List<String> processes,
                               @Param("batchLimit") int batchLimit);

    @Modifying
    @Transactional
    @Query(value = "UPDATE regprc.registration " +
            "SET status_code = 'RESUMABLE', " +
            "latest_trn_status_code = 'REPROCESS', " +
            "upd_dtimes = '2025-07-20 04:00:04.732181', " +
            "trn_retry_count = 0, " +
            "reg_process_retry_count = 0 " +
            "WHERE reg_stage_name = 'PacketValidatorStage' " +
            "AND process IN ('CRVS_NEW', 'DEACTIVATED') " +
            "AND status_code IN ('PROCESSING', 'REPROCESS')",
            nativeQuery = true)
    int updateOpenCrvs();

    @Query(value = "SELECT r.status_code AS statusCode, COUNT(*) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime FROM regprc.registration r GROUP BY r.status_code", nativeQuery = true)
    List<StatusCodeCountProjection> getStatusCodeCount ();

    @Query(value = "SELECT t.label AS statusCode, COUNT(*) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime FROM (SELECT CASE WHEN process = 'NEW' AND INSTR(reg_id, '-') > 0 THEN 'CRVS_NEW' WHEN applicant_type = 'Alien New Registration' AND process = 'BIOMETRIC_CORRECTION' THEN 'BIOMETRIC_CORRECTION' ELSE COALESCE(applicant_type, process) END AS label FROM regprc.registration) t GROUP BY t.label ORDER BY t.label", nativeQuery = true)
    List<StatusCodeCountProjection> getProcessTypeCountCumulative ();

    @Query(value = "SELECT t.label AS statusCode, COUNT(*) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime FROM (SELECT CASE WHEN process = 'NEW' AND INSTR(reg_id, '-') > 0 THEN 'CRVS_NEW' WHEN applicant_type = 'Alien New Registration' AND process = 'BIOMETRIC_CORRECTION' THEN 'BIOMETRIC_CORRECTION' ELSE COALESCE(applicant_type, process) END AS label FROM regprc.registration WHERE cr_dtimes LIKE :datePattern) t GROUP BY t.label ORDER BY t.label", nativeQuery = true)
    List<StatusCodeCountProjection> getProcessTypeCountByDate(@Param("datePattern") String datePattern);

    @Query(value = "SELECT t.label AS statusCode, COUNT(*) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime FROM (SELECT CASE WHEN process = 'NEW' AND INSTR(reg_id, '-') > 0 THEN 'CRVS_NEW' WHEN applicant_type = 'Alien New Registration' AND process = 'BIOMETRIC_CORRECTION' THEN 'BIOMETRIC_CORRECTION' ELSE COALESCE(applicant_type, process) END AS label FROM regprc.registration WHERE status_code = 'PROCESSED') t GROUP BY t.label ORDER BY t.label", nativeQuery = true)
    List<StatusCodeCountProjection> getProcessedCountCumulative();

    @Query(value = "SELECT t.label AS statusCode, COUNT(*) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime FROM (SELECT CASE WHEN process = 'NEW' AND INSTR(reg_id, '-') > 0 THEN 'CRVS_NEW' WHEN applicant_type = 'Alien New Registration' AND process = 'BIOMETRIC_CORRECTION' THEN 'BIOMETRIC_CORRECTION' ELSE COALESCE(applicant_type, process) END AS label FROM regprc.registration WHERE status_code = 'PROCESSED' AND upd_dtimes LIKE :datePattern) t GROUP BY t.label ORDER BY t.label", nativeQuery = true)
    List<StatusCodeCountProjection> getProcessedCountByDate(@Param("datePattern") String datePattern);

    @Query(value = "SELECT COUNT(DISTINCT reg_id) FROM regprc.registration WHERE reg_id LIKE '%-%' AND process IN ('NEW','CRVS_NEW') AND upd_dtimes <= :date AND status_code = 'PROCESSED'", nativeQuery = true)
    long getCrvsNewProcessedCumulative(@Param("date") String date);

    @Query(value = "SELECT COUNT(DISTINCT reg_id) FROM regprc.registration WHERE reg_id LIKE '%-%' AND process IN ('NEW','CRVS_NEW') AND cr_dtimes <= :date", nativeQuery = true)
    long getCrvsNewServiceTypeCumulative(@Param("date") String date);

    @Query(value = "SELECT r.status_code AS statusCode, COUNT(DISTINCT r.reg_id) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime FROM regprc.reg_manual_verification r WHERE r.cr_dtimes LIKE :datePattern AND r.status_code != 'PENDING' GROUP BY r.status_code", nativeQuery = true)
    List<StatusCodeCountProjection> getMAStatsByDate(@Param("datePattern") String datePattern);

    @Query(value = "SELECT 'INQUEUE' AS statusCode, COUNT(DISTINCT r.reg_id) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime " +
            "FROM regprc.reg_manual_verification r WHERE r.status_code = 'INQUEUE'", nativeQuery = true)
    List<StatusCodeCountProjection> getMAStatsTotal();

    @Query(value = "SELECT r.status_code AS statusCode, COUNT(*) AS count, CURRENT_DATE AS currentDate, CURRENT_TIME AS currentTime " +
            "FROM regprc.registration r WHERE r.status_code IN ('FAILED','ON_HOLD') AND r.upd_dtimes LIKE :datePattern GROUP BY r.status_code", nativeQuery = true)
    List<StatusCodeCountProjection> getHoldAndFailedByDate(@Param("datePattern") String datePattern);
}
