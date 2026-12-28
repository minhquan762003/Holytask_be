package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Deanery;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeaneryRepository extends JpaRepository<Deanery, Integer> {
    List<Deanery> findByDiocese_IdOrderByNameAsc(Integer dioceseId);

    List<Deanery> findAllByOrderByNameAsc();
}
