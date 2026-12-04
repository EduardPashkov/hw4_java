package org.bot.service.Parts.quizPart;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bot.service.Parts.quizPart.data.QuizQuestion;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class QuestionsParser {
  private static final ObjectMapper mapper = new ObjectMapper();

  private volatile List<QuizQuestion> quizQuestions;

  public QuizQuestion getQuizQuestion() throws IOException {
    List<QuizQuestion> questions = quizQuestions;
    if (questions == null) {
      synchronized (this) {
        questions = quizQuestions;

        if (questions == null) {
          questions = parseQuestions();
          quizQuestions = questions;
        }
      }
    }
    if (questions.isEmpty()) {
      throw new IllegalStateException("questions.json пуст или не распарсился");
    }
    int idx = ThreadLocalRandom.current().nextInt(questions.size());
    return questions.get(idx);
  }

  private List<QuizQuestion> parseQuestions() throws IOException {
    List<QuizQuestion> result = new ArrayList<>();
    try (InputStream file = getClass().getResourceAsStream("/questions.json")) {
      if (file == null) {
        throw new IOException("questions.json not found on classpath");
      }

      JsonNode root = mapper.readTree(file);
      for (JsonNode item : root) {
        String question = item.path("question").asText(null);
        String explanation = item.path("explanation").asText("");
        int correctIndex = item.path("correctIndex").asInt(-1);

        JsonNode answersNode = item.get("answers");
        if (question == null || answersNode == null || !answersNode.isArray()) {
          System.err.println("Пропускаю битый вопрос: {}" + item);
          continue;
        }

        List<String> answers = new ArrayList<>();
        for (JsonNode opt : answersNode) {
          answers.add(opt.asText());
        }

        result.add(
            new QuizQuestion(
                question, answers.subList(0, 4).toArray(new String[0]), correctIndex, explanation));
      }
    }
    return result;
  }
}
