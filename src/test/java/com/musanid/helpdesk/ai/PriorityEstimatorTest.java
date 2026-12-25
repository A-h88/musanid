package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Priority;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for priority rules. Owner: Mohammed Al-Homrani. */
class PriorityEstimatorTest {

    private final PriorityEstimator estimator = new PriorityEstimator();

    @Test
    void manyAffectedUsersIsCritical() {
        assertThat(estimator.estimate("Network slow", "slow", 25, Category.NETWORK).priority())
                .isEqualTo(Priority.CRITICAL);
    }

    @Test
    void outageKeywordIsCritical() {
        assertThat(estimator.estimate("Server down", "outage for all users", 1, Category.NETWORK).priority())
                .isEqualTo(Priority.CRITICAL);
    }

    @Test
    void urgentWordIsHigh() {
        assertThat(estimator.estimate("Urgent", "I cannot work", 1, Category.HARDWARE).priority())
                .isEqualTo(Priority.HIGH);
    }

    @Test
    void requestIsLow() {
        assertThat(estimator.estimate("Request", "new software please", 1, Category.SOFTWARE).priority())
                .isEqualTo(Priority.LOW);
    }

    @Test
    void singleUserFaultIsMediumWithReason() {
        PriorityDecision d = estimator.estimate("Printer", "paper jam", 1, Category.PRINTER);
        assertThat(d.priority()).isEqualTo(Priority.MEDIUM);
        assertThat(d.reason()).isNotBlank();
    }
}
