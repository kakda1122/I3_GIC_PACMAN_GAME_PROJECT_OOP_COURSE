package mazechase.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import mazechase.entity.Direction;
import mazechase.entity.Enemy;
import mazechase.entity.EnemyType;
import mazechase.entity.Player;
import mazechase.maze.Maze;
import mazechase.maze.SpawnPoint;
import mazechase.quiz.OopQuestions;
import mazechase.quiz.Question;
import mazechase.quiz.QuestionBank;

/**
 * The game rules and state: score, lives, levels, the OOP quiz and what happens when things
 * collide.
 *
 * <p>When a hunter catches the player, the player must answer an OOP question. A right answer
 * saves the life (and earns bonus points); a wrong answer costs a life.
 *
 * <p>This class knows nothing about Swing. {@link mazechase.ui.GamePanel} calls {@link #update()}
 * once per tick and draws whatever state it finds, keeping the model and the view separate.
 */
public final class GameWorld {

    public static final int TICK_MILLIS = 25;
    public static final int TICKS_PER_SECOND = 1000 / TICK_MILLIS;
    public static final int POINTS_PER_PELLET = 10;
    public static final int POINTS_PER_CORRECT_ANSWER = 50;

    private static final int READY_TICKS = 2 * TICKS_PER_SECOND;
    private static final int CAUGHT_TICKS = (int) (0.8 * TICKS_PER_SECOND);
    private static final int LEVEL_CLEAR_TICKS = 2 * TICKS_PER_SECOND;

    private static final double AGGRESSION_INCREASE_PER_LEVEL = 0.05;
    private static final double MAX_AGGRESSION = 0.90;
    /** How close (in pixels, centre to centre) an enemy has to be to catch the player. */
    private static final double CATCH_DISTANCE = Maze.TILE_SIZE * 0.6;

    private final Difficulty difficulty;
    private final GameListener listener;
    private final Random random = new Random();
    private final List<Enemy> enemies = new ArrayList<>();
    private final QuestionBank questionBank = new QuestionBank(OopQuestions.ALL, random);

    private Maze maze;
    private Player player;
    private int score;
    private int lives;
    private int level = 1;

    private GameState state;
    private GameState stateBeforePause;
    private int ticksLeftInState;

    private Question currentQuestion;
    private int chosenAnswer = -1;
    private int questionsAsked;
    private int correctAnswers;

    public GameWorld(Difficulty difficulty, GameListener listener) {
        this.difficulty = difficulty;
        this.listener = listener;
        this.lives = difficulty.getStartingLives();
        loadLevel();
    }

    // ----------------------------------------------------------- level setup

    private void loadLevel() {
        maze = new Maze(difficulty.getMazeLayout());
        player = new Player(maze.getPlayerStart());
        enemies.clear();

        double aggression = Math.min(MAX_AGGRESSION,
                difficulty.getBaseAggression() + AGGRESSION_INCREASE_PER_LEVEL * (level - 1));
        for (SpawnPoint spawn : maze.getEnemySpawns()) {
            EnemyType type = EnemyType.fromMazeSymbol(spawn.symbol())
                    .orElseThrow(() -> new IllegalStateException("No enemy type for maze symbol '" + spawn.symbol() + "'"));
            Enemy enemy = new Enemy(type, spawn.position(), difficulty.getEnemySpeed(), player, random);
            enemy.setAggression(aggression);
            enemies.add(enemy);
        }
        enterState(GameState.READY, READY_TICKS);
    }

    private void enterState(GameState newState, int durationTicks) {
        state = newState;
        ticksLeftInState = durationTicks;
    }

    // ------------------------------------------------------------- game loop

    /** Advances the game by one tick. */
    public void update() {
        switch (state) {
            case READY -> {
                if (ticksLeftInState == READY_TICKS) {
                    listener.onRoundStarted(); // first tick of the countdown
                }
                if (countDown()) {
                    enterState(GameState.PLAYING, 0);
                }
            }
            case PLAYING -> updatePlaying();
            case CAUGHT -> {
                if (countDown()) {
                    askQuestion();
                }
            }
            case LEVEL_CLEAR -> {
                if (countDown()) {
                    level++;
                    loadLevel();
                }
            }
            case PAUSED, QUESTION, ANSWERED, GAME_OVER -> { /* waiting for the player */ }
        }
    }

    /** @return {@code true} when the current state's timer has run out */
    private boolean countDown() {
        ticksLeftInState--;
        return ticksLeftInState <= 0;
    }

    private void updatePlaying() {
        player.update(maze);
        if (maze.eatPelletAt(player.getTilePosition())) {
            score += POINTS_PER_PELLET;
            listener.onPelletEaten();
        }
        if (maze.getRemainingPellets() == 0) {
            enterState(GameState.LEVEL_CLEAR, LEVEL_CLEAR_TICKS);
            listener.onLevelCleared(level);
            return;
        }

        for (Enemy enemy : enemies) {
            enemy.update(maze);
            if (enemy.distanceTo(player) < CATCH_DISTANCE) {
                enterState(GameState.CAUGHT, CAUGHT_TICKS);
                listener.onPlayerCaught();
                return;
            }
        }
    }

    // ------------------------------------------------------------------ quiz

    private void askQuestion() {
        currentQuestion = questionBank.nextQuestion();
        chosenAnswer = -1;
        questionsAsked++;
        enterState(GameState.QUESTION, 0);
        listener.onQuestionAsked(currentQuestion);
    }

    /**
     * Answers the current question. A right answer keeps the life and earns bonus points;
     * a wrong one costs a life. Ignored unless a question is waiting for an answer.
     */
    public void answerQuestion(int choiceIndex) {
        if (state != GameState.QUESTION || choiceIndex < 0 || choiceIndex >= Question.CHOICE_COUNT) {
            return;
        }
        chosenAnswer = choiceIndex;
        boolean correct = currentQuestion.isCorrect(choiceIndex);
        if (correct) {
            correctAnswers++;
            score += POINTS_PER_CORRECT_ANSWER;
        } else {
            lives--;
        }
        enterState(GameState.ANSWERED, 0);
        listener.onQuestionAnswered(correct, lives);
    }

    /** Leaves the answer screen: back to the maze, or game over if no lives are left. */
    public void continueAfterAnswer() {
        if (state != GameState.ANSWERED) {
            return;
        }
        if (lives <= 0) {
            enterState(GameState.GAME_OVER, 0);
            listener.onGameOver(score, level);
            return;
        }
        player.resetToStart();
        enemies.forEach(Enemy::resetToStart);
        enterState(GameState.READY, READY_TICKS);
    }

    // ---------------------------------------------------------- player input

    public void steerPlayer(Direction direction) {
        player.queueDirection(direction);
    }

    /** Pauses during play or the countdown, and resumes if already paused. */
    public void togglePause() {
        if (state == GameState.PAUSED) {
            state = stateBeforePause;
        } else if (state == GameState.PLAYING || state == GameState.READY) {
            stateBeforePause = state;
            state = GameState.PAUSED;
        }
    }

    // --------------------------------------------------------------- queries

    public Maze getMaze() {
        return maze;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public GameState getState() {
        return state;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public int getLevel() {
        return level;
    }

    /** The question on screen, or {@code null} before the first catch. */
    public Question getCurrentQuestion() {
        return currentQuestion;
    }

    /** The choice the player picked for the current question, or -1 if not answered yet. */
    public int getChosenAnswer() {
        return chosenAnswer;
    }

    public boolean wasLastAnswerCorrect() {
        return currentQuestion != null && currentQuestion.isCorrect(chosenAnswer);
    }

    public int getQuestionsAsked() {
        return questionsAsked;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    /** Whole seconds left on the "get ready" countdown, rounded up. */
    public int getCountdownSeconds() {
        return (ticksLeftInState + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
    }

    /** Ticks spent so far in the CAUGHT state, used to make the player blink. */
    public int getTicksIntoCaught() {
        return state == GameState.CAUGHT ? CAUGHT_TICKS - ticksLeftInState : 0;
    }
}
