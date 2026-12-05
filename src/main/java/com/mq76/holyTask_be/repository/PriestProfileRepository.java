package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.PriestProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriestProfileRepository extends JpaRepository<PriestProfile, Integer> {
    Optional<PriestProfile> findByUser_Id(Integer userId);

    List<PriestProfile> findByParish_Id(Integer parishId);
}
