package com.divami.familyleague.scheduler;

import com.divami.familyleague.entity.Match;
import com.divami.familyleague.repository.MatchRepository;
import com.divami.familyleague.service.interfaces.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Locks match predictions at the configured lock_time.
 * Runs every minute and auto-transitions SCHEDULED → LOCKED for due matches.
 * This fulfils the requirement that lock enforcement is scheduler-driven, not manual.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PredictionLockScheduler {

    private final MatchRepository matchRepository;
    private final EmailService emailService;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void lockDueMatches() {
        List<Match> duMatches = matchRepository.findMatchesDueForLocking(LocalDateTime.now());
        if (duMatches.isEmpty()) return;

        for (Match match : duMatches) {
            match.setStatus("LOCKED");
            matchRepository.save(match);
            log.info("Match locked by scheduler: matchId={}, lockTime={}", match.getId(), match.getLockTime());

            // Alert admins to enter result after match completes
            emailService.sendToAdmins(
                    "Match Locked — Please Enter Result",
                    "Match " + match.getId() + " (" +
                            match.getHomeTeam().getTeam().getName() + " vs " +
                            match.getAwayTeam().getTeam().getName() + ") " +
                            "has been locked for predictions. Remember to enter the result after the match.",
                    "RESULT_ALERT");
        }

        log.info("Locked {} match(es) via scheduler", duMatches.size());
    }
}
