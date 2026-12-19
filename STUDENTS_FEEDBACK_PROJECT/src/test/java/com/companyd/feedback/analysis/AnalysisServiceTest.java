package com.companyd.feedback.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.companyd.feedback.exception.InsufficientResponsesException;
import com.companyd.feedback.fakes.TestWorld;
import com.companyd.feedback.model.QuestionType;
import org.junit.jupiter.api.Test;

/**
 * Tests for AnalysisService (TC-AN-14 to TC-AN-17).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class AnalysisServiceTest {

    private final AnalysisService service = new AnalysisService(5, new CommentAnalyzer());

    @Test
    public void refusesBelowMinimum() throws Exception { // TC-AN-14 (FR15)
        TestWorld w = new TestWorld();
        w.submitResponses(4);
        assertThrows(InsufficientResponsesException.class, () -> service.analyse(
                w.questions.forSession(w.session), w.responseRepo.findBySession(w.session.getId()), 40));
    }

    @Test
    public void perQuestionStatistics() throws Exception { // TC-AN-15 (FR11)
        TestWorld w = new TestWorld();
        w.submitResponses(10); // first rating question gets 1,2,3,4,5,1,2,3,4,5
        AnalysisResult r = service.analyse(w.questions.forSession(w.session),
                w.responseRepo.findBySession(w.session.getId()), 40);
        QuestionResult q1 = r.getQuestions().get(0);
        assertEquals(10, q1.getAnswered());
        assertEquals(3.0, q1.getMean(), 0.001);
        assertEquals(3.0, q1.getMedian(), 0.001);
        assertEquals(5, q1.getMode());
        assertEquals(1.49, q1.getStandardDeviation(), 0.001);
        assertEquals(2, q1.getDistribution()[4]);
    }

    @Test
    public void sectionsOverallAndRate() throws Exception { // TC-AN-16 (FR12)
        TestWorld w = new TestWorld();
        w.submitResponses(10);
        AnalysisResult r = service.analyse(w.questions.forSession(w.session),
                w.responseRepo.findBySession(w.session.getId()), 40);
        assertEquals(2, r.getSections().size());
        assertEquals("A. Teaching", r.getSections().get(0).getSection());
        assertEquals(4.0, r.getSections().get(0).getMean(), 0.001); // (3.0 + 5.0) / 2
        assertEquals(4.0, r.getSections().get(1).getMean(), 0.001);
        assertEquals(4.0, r.getOverallScore(), 0.001);
        assertEquals(25.0, r.getResponseRate(), 0.001);
    }

    @Test
    public void choicesAndComments() throws Exception { // TC-AN-17 (FR13)
        TestWorld w = new TestWorld();
        w.submitResponses(6);
        AnalysisResult r = service.analyse(w.questions.forSession(w.session),
                w.responseRepo.findBySession(w.session.getId()), 40);
        QuestionResult choice = r.getQuestions().get(3);
        assertEquals(QuestionType.MULTIPLE_CHOICE, choice.getType());
        assertEquals(Integer.valueOf(6), choice.getOptionCounts().get("About right"));
        assertEquals(Integer.valueOf(0), choice.getOptionCounts().get("Too heavy"));
        assertEquals(6, r.getCommentSummary().getTotal());
        assertEquals(3, r.getCommentSummary().getPositive());
    }
}
