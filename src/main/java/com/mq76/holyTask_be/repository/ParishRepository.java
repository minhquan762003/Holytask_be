package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.Parish;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ParishRepository extends JpaRepository<Parish, Integer> {
    List<Parish> findByNameContainingIgnoreCase(String name);

    List<Parish> findAllByOrderByNameAsc();

    List<Parish> findByDeanery_IdOrderByNameAsc(Integer deaneryId);

    List<Parish> findByDeanery_Diocese_IdOrderByNameAsc(Integer dioceseId);

    long countByDeanery_Id(Integer deaneryId);

    /** Các giáo xứ chưa được linh mục nào chọn. */
    @Query(value = "SELECT * FROM parishes WHERE is_selected = 0 ORDER BY name", nativeQuery = true)
    List<Parish> findUnselected();
}
