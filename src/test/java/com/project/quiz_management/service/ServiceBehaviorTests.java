package com.project.quiz_management.service;

import com.project.quiz_management.dao.QuestionDao;
import com.project.quiz_management.dao.QuizDao;
import com.project.quiz_management.model.Question;
import com.project.quiz_management.model.Quiz;
import com.project.quiz_management.model.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock
    private QuestionDao questionDao;

    @InjectMocks
    private QuestionService questionService;

    @Test
    void getAllQuestionsReturnsQuestionsFromDao() {
        List<Question> questions = List.of(new Question());
        when(questionDao.findAll()).thenReturn(questions);

        var result = questionService.getAllQuestions();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(questions, result.getBody());
    }

    @Test
    void addQuestionSavesQuestionAndReturnsCreated() {
        Question question = new Question();
        when(questionDao.save(question)).thenReturn(question);

        var result = questionService.addQuestion(question);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(question, result.getBody());
        verify(questionDao).save(question);
    }
}

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizDao quizDao;

    @Mock
    private QuestionDao questionDao;

    @InjectMocks
    private QuizService quizService;

    @Test
    void calculateResultCountsCorrectAnswers() {
        Question firstQuestion = questionWithAnswer("Paris");
        Question secondQuestion = questionWithAnswer("Tokyo");
        Quiz quiz = new Quiz();
        quiz.setQuestions(List.of(firstQuestion, secondQuestion));
        when(quizDao.findById(7)).thenReturn(Optional.of(quiz));

        Response firstResponse = response(1, "Paris");
        Response secondResponse = response(2, "London");

        var result = quizService.calculateResult(7, List.of(firstResponse, secondResponse));

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(1, result.getBody());
    }

    private Question questionWithAnswer(String answer) {
        Question question = new Question();
        question.setRightAnswer(answer);
        return question;
    }

    private Response response(int questionId, String answer) {
        Response response = new Response();
        response.setId(questionId);
        response.setResponse(answer);
        return response;
    }
}
