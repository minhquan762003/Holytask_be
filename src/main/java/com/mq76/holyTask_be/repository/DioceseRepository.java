package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Diocese;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DioceseRepository extends JpaRepository<Diocese, Integer> {
    List<Diocese> findAllByOrderByNameAsc();
}
