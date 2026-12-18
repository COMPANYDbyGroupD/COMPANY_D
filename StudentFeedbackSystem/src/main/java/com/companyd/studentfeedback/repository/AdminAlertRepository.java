package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.AdminAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Data access for administrator alerts. */
public interface AdminAlertRepository extends JpaRepository<AdminAlert, Long> {

    /**
     * Alerts not yet acknowledged, newest first.
     *
     * @return alerts
     */
    List<AdminAlert> findByAcknowledgedFalseOrderByIdDesc();
}
