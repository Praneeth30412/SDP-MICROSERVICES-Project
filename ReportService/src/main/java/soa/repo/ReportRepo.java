package soa.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Report;

public interface ReportRepo extends JpaRepository<Report, Long> {

    List<Report> findByUserId(Long userId);
}