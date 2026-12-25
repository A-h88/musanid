package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for the Naive Bayes classifier. Owner: Mohammed Al-Homrani. */
class NaiveBayesClassifierTest {

    private static NaiveBayesClassifier classifier;

    @BeforeAll
    static void train() {
        classifier = new NaiveBayesClassifier(TrainingData.examples());
    }

    @ParameterizedTest
    @CsvSource({
            "printer paper jam again, PRINTER",
            "I forgot my password and cannot log in, ACCOUNT",
            "Outlook is not receiving emails, EMAIL",
            "my laptop screen is cracked, HARDWARE",
            "excel keeps crashing, SOFTWARE",
            "the wifi in the meeting room is down, NETWORK"
    })
    void classifiesCommonProblems(String text, Category expected) {
        assertThat(classifier.classify(text).category()).isEqualTo(expected);
    }

    @Test
    void classifiesArabicText() {
        assertThat(classifier.classify("نسيت كلمة المرور").category()).isEqualTo(Category.ACCOUNT);
    }

    @Test
    void unknownWordsGoToOtherWithZeroConfidence() {
        ClassificationResult r = classifier.classify("hello world xyz");
        assertThat(r.category()).isEqualTo(Category.OTHER);
        assertThat(r.confidence()).isZero();
    }

    @Test
    void confidenceIsBetweenZeroAndOne() {
        double c = classifier.classify("printer jam").confidence();
        assertThat(c).isBetween(0.0, 1.0);
    }

    @Test
    void emptyTrainingDataIsRejected() {
        assertThatThrownBy(() -> new NaiveBayesClassifier(List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
