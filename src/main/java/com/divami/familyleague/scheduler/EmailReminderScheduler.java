package com.divami.familyleague.scheduler;

import com.divami.familyleague.entity.Match;
import com.divami.familyleague.entity.Season;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.repository.MatchRepository;
import com.divami.familyleague.repository.SeasonRepository;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.service.interfaces.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sends prediction reminder emails:
 * 1. Match-level — every 30 minutes, for matches locking soon.
 *    Uses targeted query: only users without a prediction for that match.
 * 2. League-level — every hour, for seasons whose league lock window is approaching.
 *    Only users without any league prediction for that season.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailReminderScheduler {

    private final MatchRepository matchRepository;
    private final SeasonRepository seasonRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.scheduler.reminder-before-lock-minutes:120}")
    private int reminderBeforeLockMinutes;

    // ── Match-level reminders ──────────────────────────────────────────────────

    @Scheduled(cron = "0 */30 * * * *")
    @Transactional(readOnly = true)
    public void sendMatchPredictionReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowEnd = now.plusMinutes(reminderBeforeLockMinutes);

        List<Match> upcomingLocks = matchRepository
                .findByStatusAndLockTimeBetweenAndIsDeletedFalse("SCHEDULED", now, windowEnd);

        if (upcomingLocks.isEmpty()) return;

        for (Match match : upcomingLocks) {
            List<User> unpredicted = userRepository.findUsersWithoutPredictionForMatch(match.getId());

            if (unpredicted.isEmpty()) {
                log.debug("All users predicted for matchId={}", match.getId());
                continue;
            }

            for (User user : unpredicted) {
                emailService.send(user.getId(), user.getEmail(),
                        "Reminder: Submit your prediction before it's too late!",
                        "Hi " + displayName(user) + ",\n\n" +
                        "Prediction window closing soon for:\n" +
                        match.getHomeTeam().getTeam().getName() + " vs " +
                        match.getAwayTeam().getTeam().getName() + "\n" +
                        "Scheduled: " + match.getScheduledTime() + "\n" +
                        "Locks at: " + match.getLockTime(),
                        "MATCH_REMINDER");
            }

            log.info("Match reminders sent: matchId={}, recipients={}", match.getId(), unpredicted.size());
        }
    }

    // ── League-level reminders ─────────────────────────────────────────────────

    @Scheduled(cron = "0 0 * * * *")
    @Transactional(readOnly = true)
    public void sendLeaguePredictionReminders() {
        LocalDateTime now = LocalDateTime.now();

        for (Season season : seasonRepository.findByIsDeletedFalse()) {
            String code = season.getStatus().getCode();
            if ("CLOSED".equals(code) || "COMPLETED".equals(code)) continue;

            matchRepository.findFirstBySeasonIdAndIsDeletedFalseOrderByScheduledTimeAsc(season.getId())
                    .ifPresent(firstMatch -> {
                        LocalDateTime leagueLockTime = firstMatch.getScheduledTime()
                                .minusMinutes(season.getLeagueLockOffsetMinutes());

                        boolean windowOpen = now.isBefore(leagueLockTime);
                        boolean approachingLock = now.isAfter(
                                leagueLockTime.minusMinutes(reminderBeforeLockMinutes));

                        if (!windowOpen || !approachingLock) return;

                        List<User> unpredicted = userRepository
                                .findUsersWithoutLeaguePredictionForSeason(season.getId());

                        for (User user : unpredicted) {
                            emailService.send(user.getId(), user.getEmail(),
                                    "Reminder: Submit your league predictions for " + season.getName(),
                                    "Hi " + displayName(user) + ",\n\n" +
                                    "The league prediction window for " + season.getName() +
                                    " closes at " + leagueLockTime + ".\n" +
                                    "Predict the final team standings before it locks!",
                                    "MATCH_REMINDER");
                        }

                        if (!unpredicted.isEmpty()) {
                            log.info("League reminders sent: seasonId={}, recipients={}",
                                    season.getId(), unpredicted.size());
                        }
                    });
        }
    }

    private String displayName(User user) {
        return user.getAvatarName() != null ? user.getAvatarName() : user.getUsername();
    }
}
