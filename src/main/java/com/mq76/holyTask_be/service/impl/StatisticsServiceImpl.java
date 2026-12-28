package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.MassSchedule;
import com.mq76.holyTask_be.entity.VisitSchedule;
import com.mq76.holyTask_be.repository.MassIntentionRepository;
import com.mq76.holyTask_be.repository.MassScheduleRepository;
import com.mq76.holyTask_be.repository.ParishionerProfileRepository;
import com.mq76.holyTask_be.repository.SacramentRecordRepository;
import com.mq76.holyTask_be.repository.VisitScheduleRepository;
import com.mq76.holyTask_be.service.StatisticsService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final ParishionerProfileRepository parishionerRepository;
    private final SacramentRecordRepository sacramentRepository;
    private final VisitScheduleRepository visitRepository;
    private final MassScheduleRepository massRepository;
    private final MassIntentionRepository intentionRepository;

    @Override
    @Transactional(readOnly = true)
    public ResponseObject getParishStatistics(Integer parishId, Integer priestId, Integer year) {
        try {
            LocalDate today = LocalDate.now(ParishStatisticsCalculator.VN_ZONE);
            int y = year != null ? year : today.getYear();

            List<MassSchedule> masses = massRepository.findByParish_Id(parishId);
            List<Integer> massIdsInYear = masses
                .stream()
                .filter(m -> m.getDatetime() != null && m.getDatetime().getYear() == y)
                .map(MassSchedule::getId)
                .toList();
            long intentions = massIdsInYear.isEmpty() ? 0 : intentionRepository.countByMass_IdIn(massIdsInYear);
            List<VisitSchedule> visits = priestId != null ? visitRepository.findByPriest_Id(priestId) : List.of();

            return ResponseObject.success(
                ParishStatisticsCalculator.calculate(
                    y,
                    today,
                    parishionerRepository.findByParishId(parishId),
                    sacramentRepository.findActiveByParishId(parishId),
                    visits,
                    masses,
                    intentions
                )
            );
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }
}
