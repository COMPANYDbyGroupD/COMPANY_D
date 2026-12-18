package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.EmailDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for email delivery records. */
public interface EmailDeliveryRepository extends JpaRepository<EmailDelivery, Long> {

    /**
     * All deliveries, newest first.
     *
     * @return deliveries
     */
    List<EmailDelivery> findAllByOrderByIdDesc();

    /**
     * Deliveries of one report.
     *
     * @param reportId report ID
     * @return deliveries
     */
    List<EmailDelivery> findByReportId(Long reportId);
}
