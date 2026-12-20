package mazechase.quiz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A multiple-choice question with exactly one correct answer and a short explanation that is
 * shown afterwards, so the player learns something even when they get it wrong.
 */
public record Question(String text, List<String> choices, int correctIndex, String explanation) {

    public static final int CHOICE_COUNT = 4;

    public Question {
        choices = List.copyOf(choices);
        if (choices.size() != CHOICE_COUNT) {
            throw new IllegalArgumentException("A question needs " + CHOICE_COUNT + " choices: " + text);
        }
        if (correctIndex < 0 || correctIndex >= CHOICE_COUNT) {
            throw new IllegalArgumentException("Correct answer index out of range: " + text);
        }
    }

    public boolean isCorrect(int choiceIndex) {
        return choiceIndex == correctIndex;
    }

    public String correctChoice() {
        return choices.get(correctIndex);
    }

    /** Returns the same question with its choices in a random order. */
    public Question withShuffledChoices(Random random) {
        List<String> shuffled = new ArrayList<>(choices);
        Collections.shuffle(shuffled, random);
        return new Question(text, shuffled, shuffled.indexOf(correctChoice()), explanation);
    }
}
