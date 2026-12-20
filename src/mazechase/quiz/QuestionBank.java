package mazechase.quiz;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Hands out questions like a shuffled deck of cards: no question repeats until all have been
 * asked, then the deck is shuffled again. The answer choices are shuffled every time as well.
 */
public final class QuestionBank {

    private final List<Question> allQuestions;
    private final Random random;
    private final Deque<Question> deck = new ArrayDeque<>();

    public QuestionBank(List<Question> questions, Random random) {
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Question bank is empty");
        }
        this.allQuestions = List.copyOf(questions);
        this.random = random;
    }

    public Question nextQuestion() {
        if (deck.isEmpty()) {
            List<Question> shuffled = new ArrayList<>(allQuestions);
            Collections.shuffle(shuffled, random);
            deck.addAll(shuffled);
        }
        return deck.pop().withShuffledChoices(random);
    }

    public int size() {
        return allQuestions.size();
    }
}
