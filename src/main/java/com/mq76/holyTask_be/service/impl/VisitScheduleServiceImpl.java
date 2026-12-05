package com.mq76.holyTask_be.service.impl;

import com.mq76.holyTask_be.constant.MessageConstants;
import com.mq76.holyTask_be.dto.NotificationDTO;
import com.mq76.holyTask_be.dto.ResponseObject;
import com.mq76.holyTask_be.entity.VisitSchedule;
import com.mq76.holyTask_be.repository.VisitScheduleRepository;
import com.mq76.holyTask_be.service.EmailService;
import com.mq76.holyTask_be.service.ScheduleAckRegistry;
import com.mq76.holyTask_be.service.VisitScheduleService;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitScheduleServiceImpl implements VisitScheduleService {

    private static final long ONE_MINUTE_MS = 60_000L;
    private static final long REMIND_BEFORE_MS = 5 * ONE_MINUTE_MS;
    private static final String REMIND_MESSAGE = "Còn 5 phút nữa đến giờ công việc!";
    private static final String SCHEDULE_TOPIC = "/topic/schedule/";
    private static final String DATE_PATTERN = "dd/MM/yyyy";
    private static final String MINUTE_PATTERN = "yyyyMMddHHmm";

    private final VisitScheduleRepository repository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ScheduleAckRegistry ackRegistry;
    private final EmailService emailService;

    @Override
    public ResponseObject createScheduleVisit(VisitSchedule visit) {
        try {
            Optional<VisitSchedule> overlapping = findOverlapping(visit);
            if (overlapping.isPresent()) {
                return ResponseObject.failure(MessageConstants.TIME_ERROR, overlapping.get());
            }

            visit.setNotes(visit.getNotes().trim());
            visit.setStatus(VisitSchedule.STATUS_PENDING);
            visit.setCreatedAt(new Date());

            VisitSchedule savedVisit = repository.save(visit);
            Date now = new Date();
            // delay ngắn để frontend kịp subscribe
            notifyIfDueSoon(savedVisit, now, 200);
            markInProgressIfStarted(savedVisit, now);

            return ResponseObject.success(visit);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getVisitsByPriestId(Integer priestId) {
        try {
            return ResponseObject.success(repository.findByPriest_Id(priestId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findByDatetimeBetween(Date from, Date to) {
        try {
            return ResponseObject.success(repository.findByDatetimeBetween(from, to));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject updateScheduleVisit(VisitSchedule visit, Integer id) {
        Optional<VisitSchedule> optionalSchedule = repository.findById(id);
        if (optionalSchedule.isEmpty()) {
            return ResponseObject.failure(null);
        }

        VisitSchedule schedule = optionalSchedule.get();
        schedule.setAddress(visit.getAddress());
        schedule.setUpdatedAt(new Date());
        schedule.setCreatedUser(visit.getCreatedUser());
        schedule.setVisitType(visit.getVisitType());
        schedule.setHeadline(visit.getHeadline());
        schedule.setNotes(visit.getNotes());
        schedule.setDatetime(visit.getDatetime());

        VisitSchedule updated = repository.save(schedule);
        Date now = new Date();
        notifyIfDueSoon(updated, now, 1000);
        markInProgressIfStarted(updated, now);

        return ResponseObject.success(updated);
    }

    @Override
    public ResponseObject findById(Integer id) {
        try {
            return ResponseObject.success(repository.findById(id));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject sendEmailNotification(Integer idVisit, String userEmail) {
        VisitSchedule visit = repository.findById(idVisit).orElseThrow();
        String formatted = new SimpleDateFormat("HH:mm dd/MM/yyyy").format(visit.getDatetime());

        String subject = "⏰ Sắp đến giờ: " + visit.getHeadline();
        String body =
            "Bạn có công việc \"" + visit.getHeadline() + "\" vào lúc " + formatted + " tại " + visit.getAddress();
        try {
            emailService.send(userEmail, subject, body);
            return ResponseObject.success(null);
        } catch (Exception e) {
            log.error("Gửi email thất bại cho lịch {}", idVisit, e);
            return ResponseObject.failure(e);
        }
    }

    @Override
    public ResponseObject deleteScheduleVisit(Integer id) {
        try {
            repository.deleteById(id);
            return ResponseObject.success(id);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject getVisitByScheduleId(Integer scheduleId) {
        try {
            return ResponseObject.success(repository.findById(scheduleId).orElseThrow());
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject setStatusByScheduleId(Integer scheduleId) {
        try {
            Optional<VisitSchedule> visitOpt = repository.findById(scheduleId);
            if (visitOpt.isEmpty()) {
                return ResponseObject.failure(MessageConstants.NOT_FOUND_VISIT, null);
            }
            VisitSchedule foundVisit = visitOpt.get();
            foundVisit.setStatus(VisitSchedule.STATUS_DONE);
            repository.save(foundVisit);
            return ResponseObject.success(foundVisit);
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    @Override
    public ResponseObject findVisitByPriestIdAndDate(String strDate, Integer priestId) {
        try {
            return ResponseObject.success(repository.findVisitByPriestIdAndDate(strDate, priestId));
        } catch (Exception e) {
            return ResponseObject.failure(null);
        }
    }

    /** Chạy mỗi phút: nhắc lịch sắp đến (trước 5 phút) và chuyển trạng thái lịch đã đến giờ. */
    @Scheduled(fixedRate = ONE_MINUTE_MS)
    public void checkAndNotifyUpcomingSchedules() {
        Date now = new Date();
        log.debug("Bắt đầu kiểm tra lịch");
        String today = new SimpleDateFormat(DATE_PATTERN).format(now);

        for (VisitSchedule schedule : repository.findVisitByDate(today)) {
            if (!ackRegistry.isAcknowledged(schedule.getId())) {
                notifyIfDueSoon(schedule, now, 1000);
            }
            markInProgressIfStarted(schedule, now);
        }
    }

    private Optional<VisitSchedule> findOverlapping(VisitSchedule visit) {
        Date newStart = visit.getDatetime();
        Date newEnd = endOf(visit);

        List<VisitSchedule> activeSchedules = repository.findAllVisitSchedulesActive();
        return activeSchedules
            .stream()
            .filter(existing -> newStart.before(endOf(existing)) && newEnd.after(existing.getDatetime()))
            .findFirst();
    }

    private static Date endOf(VisitSchedule schedule) {
        return new Date(schedule.getDatetime().getTime() + schedule.getDurationMinutes() * ONE_MINUTE_MS);
    }

    /** Gửi thông báo qua WebSocket nếu lịch còn chờ và sẽ bắt đầu trong vòng 5 phút tới. */
    private void notifyIfDueSoon(VisitSchedule schedule, Date now, long delayMs) {
        Date scheduleTime = schedule.getDatetime();
        Date remindFrom = new Date(scheduleTime.getTime() - REMIND_BEFORE_MS);
        boolean dueSoon = now.after(remindFrom) && now.before(scheduleTime);

        if (!dueSoon || schedule.getStatus() != VisitSchedule.STATUS_PENDING) {
            return;
        }

        Integer scheduleId = schedule.getId();
        Integer priestId = schedule.getPriest().getId();
        String headline = schedule.getHeadline();

        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(delayMs); // delay cho frontend subscribe
                sendScheduleNotification(scheduleId, priestId, headline);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /** Lịch đến đúng phút bắt đầu => chuyển sang trạng thái "đang diễn ra". */
    private void markInProgressIfStarted(VisitSchedule schedule, Date now) {
        SimpleDateFormat minuteFormat = new SimpleDateFormat(MINUTE_PATTERN);
        boolean sameMinute = minuteFormat.format(now).equals(minuteFormat.format(schedule.getDatetime()));
        int status = schedule.getStatus();

        if (sameMinute && status != VisitSchedule.STATUS_IN_PROGRESS && status != VisitSchedule.STATUS_DONE) {
            log.info("Lịch {} đã đến giờ, chuyển trạng thái", schedule.getId());
            schedule.setStatus(VisitSchedule.STATUS_IN_PROGRESS);
            repository.save(schedule);
        }
    }

    private void sendScheduleNotification(Integer scheduleId, Integer priestId, String headline) {
        NotificationDTO notification = new NotificationDTO(headline, REMIND_MESSAGE, scheduleId);
        log.info("Gửi thông báo lịch {} tới {}{}", scheduleId, SCHEDULE_TOPIC, priestId);
        messagingTemplate.convertAndSend(SCHEDULE_TOPIC + priestId, notification);
    }
}
