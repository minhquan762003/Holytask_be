package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.MassIntention;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MassIntentionRepository extends JpaRepository<MassIntention, Integer> {
    List<MassIntention> findByMass_IdOrderByIntentionTypeAscIdAsc(Integer massId);

    long countByMass_IdIn(Collection<Integer> massIds);

    @Query("SELECT i.mass.id, COUNT(i) FROM MassIntention i WHERE i.mass.id IN :massIds GROUP BY i.mass.id")
    List<Object[]> countGroupedByMass(@Param("massIds") Collection<Integer> massIds);

    @Modifying
    @Query("DELETE FROM MassIntention i WHERE i.mass.id = :massId")
    void deleteByMassId(@Param("massId") Integer massId);
}
