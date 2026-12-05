package com.mq76.holyTask_be.repository;

import com.mq76.holyTask_be.entity.ParishionerProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParishionerProfileRepository extends JpaRepository<ParishionerProfile, Integer> {
    String IN_PARISH = "sub_parish_id IN (SELECT id FROM sub_parishes WHERE parish_id = :parishId)";
    String NAME_LIKE = "LOWER(full_name) LIKE LOWER(CONCAT('%', :name, '%'))";

    List<ParishionerProfile> findBySubParish_Id(Integer subParishId);

    Optional<ParishionerProfile> findByPhoneNumber(String phoneNumber);

    @Query(
        value = "SELECT * FROM parishioner_profiles WHERE " + IN_PARISH + " ORDER BY sub_parish_id",
        nativeQuery = true
    )
    List<ParishionerProfile> findByParishId(@Param("parishId") Integer parishId);

    @Query(
        value = "SELECT * FROM parishioner_profiles WHERE " +
            IN_PARISH +
            " AND parish_group_id = :groupId ORDER BY created_at",
        nativeQuery = true
    )
    List<ParishionerProfile> findByParishIdAndGroupId(
        @Param("parishId") Integer parishId,
        @Param("groupId") Integer groupId
    );

    @Query(
        value = "SELECT * FROM parishioner_profiles WHERE " + IN_PARISH + " AND " + NAME_LIKE + " ORDER BY created_at",
        nativeQuery = true
    )
    List<ParishionerProfile> findByNameAndParishId(@Param("parishId") Integer parishId, @Param("name") String name);

    @Query(
        value = "SELECT * FROM parishioner_profiles WHERE " +
            IN_PARISH +
            " AND parish_group_id = :groupId AND " +
            NAME_LIKE +
            " ORDER BY created_at",
        nativeQuery = true
    )
    List<ParishionerProfile> searchByParishIdAndGroupIdAndName(
        @Param("parishId") Integer parishId,
        @Param("groupId") Integer groupId,
        @Param("name") String name
    );

    @Query(
        value = "SELECT * FROM parishioner_profiles WHERE " + IN_PARISH + " ORDER BY view_date DESC",
        nativeQuery = true
    )
    List<ParishionerProfile> findByParishIdOrderByViewDateDesc(@Param("parishId") Integer parishId);
}
