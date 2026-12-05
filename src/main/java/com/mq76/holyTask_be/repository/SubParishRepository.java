package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.SubParish;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SubParishRepository extends JpaRepository<SubParish, Integer> {
    List<SubParish> findByParish_Id(Integer parishId);

    @Query(value = "SELECT * FROM sub_parishes ORDER BY parish_id", nativeQuery = true)
    List<SubParish> findAllOrderByParishId();
}
