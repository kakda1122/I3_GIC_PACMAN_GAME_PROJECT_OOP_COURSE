package mazechase.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.NoninvertibleTransformException;
import java.awt.geom.Point2D;

import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import mazechase.audio.SoundEffects;
import mazechase.audio.SoundEffects.Sound;
import mazechase.entity.Direction;
import mazechase.entity.Entity;
import mazechase.entity.Player;
import mazechase.game.Difficulty;
import mazechase.game.GameListener;
import mazechase.game.GameResult;
import mazechase.game.GameState;
import mazechase.game.GameWorld;
import mazechase.maze.Maze;
import mazechase.quiz.Question;
import mazechase.storage.HighScoreStore;

/**
 * The in-game screen. It drives the {@link GameWorld} with a timer, turns key presses and
 * clicks into commands, and draws the HUD, the maze and the overlays (countdown, pause, the
 * OOP question card, and so on).
 *
 * <p>Everything is drawn at a fixed "logical" size and scaled to fit the panel, so the game
 * still fits on small or high-DPI screens and when the window is resized.
 */
public final class GamePanel extends JPanel {

    public static final int HUD_HEIGHT = 52;
    public static final int FOOTER_HEIGHT = 26;

    private static final int GAME_OVER_SCREEN_DELAY_MILLIS = 1800;
    private static final int HUD_LIFE_ICON_SIZE = 20;
    private static final Color HUD_BACKGROUND = new Color(0x110F2B);

    private final ScreenNavigator navigator;
    private final SoundEffects sounds;
    private final HighScoreStore highScores;
    private final GameWorld world;
    private final Timer gameLoop;
    private final int bestScoreBeforeGame;
    private final int logicalWidth;
    private final int logicalHeight;
    private final QuizOverlay quizOverlay = new QuizOverlay();

    private int selectedAnswer;
    private Timer gameOverDelay;
    private GameResult finalResult;
    private long animationFrame;

    public GamePanel(Difficulty difficulty, ScreenNavigator navigator, SoundEffects sounds, HighScoreStore highScores) {
        this.navigator = navigator;
        this.sounds = sounds;
        this.highScores = highScores;
        this.bestScoreBeforeGame = highScores.getBestScore(difficulty);
        this.world = new GameWorld(difficulty, new WorldEvents());

        Dimension size = screenSizeFor(world.getMaze());
        this.logicalWidth = size.width;
        this.logicalHeight = size.height;
        setPreferredSize(size);
        setBackground(Theme.BACKGROUND_BOTTOM);

        gameLoop = new Timer(GameWorld.TICK_MILLIS, event -> tick());
        installKeyBindings();
        installMouseSupport();
    }

    /** The size needed to show a maze with its HUD and footer at 100 % scale. */
    public static Dimension screenSizeFor(Maze maze) {
        return new Dimension(maze.getWidthInPixels(), HUD_HEIGHT + maze.getHeightInPixels() + FOOTER_HEIGHT);
    }

    private void tick() {
        world.update();
        if (world.getState() != GameState.PAUSED) {
            animationFrame++;
        }
        repaint();
    }

    // Swing calls these when the panel is shown or removed, so the timers can never leak.
    @Override
    public void addNotify() {
        super.addNotify();
        gameLoop.start();
    }

    @Override
    public void removeNotify() {
        gameLoop.stop();
        if (gameOverDelay != null) {
            gameOverDelay.stop();
        }
        super.removeNotify();
    }

    // ------------------------------------------------------------- keyboard

    private void installKeyBindings() {
        bind(() -> handleVerticalKey(Direction.UP, -1), "UP", "W");
        bind(() -> handleVerticalKey(Direction.DOWN, 1), "DOWN", "S");
        bind(() -> world.steerPlayer(Direction.LEFT), "LEFT", "A");
        bind(() -> world.steerPlayer(Direction.RIGHT), "RIGHT", "D");
        bind(world::togglePause, "P");
        bind(this::handleSpace, "SPACE");
        bind(this::handleEscape, "ESCAPE");
        bind(this::handleEnter, "ENTER");
        bind(sounds::toggle, "M");
        for (int i = 0; i < Question.CHOICE_COUNT; i++) {
            int choice = i;
            bind(() -> world.answerQuestion(choice), String.valueOf(i + 1), "NUMPAD" + (i + 1));
        }
    }

    /** Key bindings (unlike a KeyListener) work even when the panel doesn't have keyboard focus. */
    private void bind(Runnable command, String... keys) {
        InputMap inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        String actionName = "command-" + keys[0];
        for (String key : keys) {
            inputMap.put(KeyStroke.getKeyStroke(key), actionName);
        }
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                command.run();
            }
        });
    }

    /** Esc pauses the game; pressing it again while paused goes back to the main menu. */
    private void handleEscape() {
        switch (world.getState()) {
            case PAUSED -> navigator.showMainMenu();
            case GAME_OVER -> showGameOverScreenNow();
            default -> world.togglePause();
        }
    }

    /** Up/Down steer the player, or move the highlight while a question is on screen. */
    private void handleVerticalKey(Direction direction, int selectionStep) {
        if (world.getState() == GameState.QUESTION) {
            selectedAnswer = Math.floorMod(selectedAnswer + selectionStep, Question.CHOICE_COUNT);
            repaint();
        } else {
            world.steerPlayer(direction);
        }
    }

    private void handleEnter() {
        switch (world.getState()) {
            case QUESTION -> world.answerQuestion(selectedAnswer);
            case ANSWERED -> world.continueAfterAnswer();
            case GAME_OVER -> showGameOverScreenNow();
            default -> { /* nothing to confirm */ }
        }
    }

    private void handleSpace() {
        switch (world.getState()) {
            case QUESTION, ANSWERED, GAME_OVER -> handleEnter();
            default -> world.togglePause();
        }
    }

    // ---------------------------------------------------------------- mouse

    /** The mouse is only used to answer questions: hover highlights, click answers. */
    private void installMouseSupport() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                if (world.getState() != GameState.QUESTION) {
                    return;
                }
                int option = optionUnderMouse(event);
                if (option >= 0 && option != selectedAnswer) {
                    selectedAnswer = option;
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                switch (world.getState()) {
                    case QUESTION -> world.answerQuestion(optionUnderMouse(event));
                    case ANSWERED -> world.continueAfterAnswer();
                    default -> { /* clicks do nothing during play */ }
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /** Converts a mouse position on the (scaled) panel to a quiz option index. */
    private int optionUnderMouse(MouseEvent event) {
        try {
            Point2D logical = viewTransform().inverseTransform(event.getPoint(), null);
            return quizOverlay.optionAt(logical.getX(), logical.getY() - HUD_HEIGHT);
        } catch (NoninvertibleTransformException e) {
            return -1;
        }
    }

    /** Maps the fixed logical drawing size onto the panel's real size, centred. */
    private AffineTransform viewTransform() {
        double scale = Math.min(getWidth() / (double) logicalWidth, getHeight() / (double) logicalHeight);
        AffineTransform transform = new AffineTransform();
        transform.translate((getWidth() - logicalWidth * scale) / 2, (getHeight() - logicalHeight * scale) / 2);
        transform.scale(scale, scale);
        return transform;
    }

    private void showGameOverScreenNow() {
        if (finalResult != null) {
            gameOverDelay.stop();
            navigator.showGameOver(finalResult);
        }
    }

    // ---------------------------------------------------------- game events

    /** Turns game events into sound effects and, at the end, the game-over screen. */
    private final class WorldEvents implements GameListener {

        @Override
        public void onRoundStarted() {
            sounds.play(Sound.ROUND_START);
        }

        @Override
        public void onPelletEaten() {
            sounds.play(Sound.PELLET);
        }

        @Override
        public void onPlayerCaught() {
            sounds.play(Sound.CAUGHT);
        }

        @Override
        public void onQuestionAsked(Question question) {
            selectedAnswer = 0;
        }

        @Override
        public void onQuestionAnswered(boolean correct, int livesLeft) {
            sounds.play(correct ? Sound.CORRECT_ANSWER : Sound.LIFE_LOST);
        }

        @Override
        public void onLevelCleared(int level) {
            sounds.play(Sound.LEVEL_CLEAR);
        }

        @Override
        public void onGameOver(int finalScore, int levelReached) {
            sounds.play(Sound.GAME_OVER);
            gameLoop.stop();
            Difficulty difficulty = world.getDifficulty();
            boolean isNewBest = highScores.submitScore(difficulty, finalScore);
            finalResult = new GameResult(difficulty, finalScore, levelReached, isNewBest,
                    world.getCorrectAnswers(), world.getQuestionsAsked());

            gameOverDelay = new Timer(GAME_OVER_SCREEN_DELAY_MILLIS, event -> showGameOverScreenNow());
            gameOverDelay.setRepeats(false);
            gameOverDelay.start();
            repaint();
        }
    }

    // ------------------------------------------------------------- painting

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        Theme.enableSmoothRendering(g);

        g.transform(viewTransform());

        drawHud(g);
        drawBoard(g);
        drawFooter(g);
        g.dispose();
    }

    private void drawHud(Graphics2D g) {
        g.setColor(HUD_BACKGROUND);
        g.fillRect(0, 0, logicalWidth, HUD_HEIGHT);

        int columnWidth = logicalWidth / 4;
        drawHudValue(g, "SCORE", String.valueOf(world.getScore()), 16);
        drawHudValue(g, "BEST", String.valueOf(Math.max(bestScoreBeforeGame, world.getScore())), 16 + columnWidth);
        drawHudValue(g, "LEVEL", String.valueOf(world.getLevel()), 16 + columnWidth * 2);
        drawHudLabel(g, "LIVES", 16 + columnWidth * 3);

        for (int i = 0; i < world.getLives(); i++) {
            Graphics2D icon = (Graphics2D) g.create();
            icon.translate(16 + columnWidth * 3 + i * (HUD_LIFE_ICON_SIZE + 2), 24);
            Player.drawIcon(icon, HUD_LIFE_ICON_SIZE, Direction.RIGHT, 0);
            icon.dispose();
        }
    }

    private void drawHudValue(Graphics2D g, String label, String value, int x) {
        drawHudLabel(g, label, x);
        g.setFont(Theme.HUD_VALUE_FONT);
        g.setColor(Theme.TEXT);
        g.drawString(value, x, 42);
    }

    private void drawHudLabel(Graphics2D g, String label, int x) {
        g.setFont(Theme.HUD_LABEL_FONT);
        g.setColor(Theme.MUTED_TEXT);
        g.drawString(label, x, 18);
    }

    private void drawFooter(Graphics2D g) {
        int top = logicalHeight - FOOTER_HEIGHT;
        g.setColor(HUD_BACKGROUND);
        g.fillRect(0, top, logicalWidth, FOOTER_HEIGHT);

        g.setFont(Theme.HUD_LABEL_FONT);
        int baseline = top + 17;
        g.setColor(Theme.HIGHLIGHT);
        g.drawString(world.getDifficulty().getDisplayName().toUpperCase(), 12, baseline);

        String hints = "MOVE Arrows/WASD    PAUSE P    SOUND (M) " + (sounds.isEnabled() ? "ON" : "OFF") + "    MENU Esc";
        g.setColor(Theme.MUTED_TEXT);
        g.drawString(hints, logicalWidth - g.getFontMetrics().stringWidth(hints) - 12, baseline);
    }

    private void drawBoard(Graphics2D g) {
        Maze maze = world.getMaze();
        // create(x, y, w, h) moves the origin to the board and clips drawing to it
        Graphics2D board = (Graphics2D) g.create(0, HUD_HEIGHT, maze.getWidthInPixels(), maze.getHeightInPixels());

        maze.draw(board);
        world.getEnemies().forEach(enemy -> drawWrapped(board, enemy));
        if (isPlayerVisible()) {
            drawWrapped(board, world.getPlayer());
        }
        drawOverlay(board, maze.getWidthInPixels(), maze.getHeightInPixels());
        board.dispose();
    }

    /** The player blinks after being caught. */
    private boolean isPlayerVisible() {
        return world.getState() != GameState.CAUGHT || (world.getTicksIntoCaught() / 4) % 2 == 0;
    }

    /** Draws an entity, plus a second copy on the far side while it passes through a tunnel. */
    private void drawWrapped(Graphics2D g, Entity entity) {
        int mazeWidth = world.getMaze().getWidthInPixels();
        drawEntityAt(g, entity, entity.getX());
        if (entity.getX() < 0) {
            drawEntityAt(g, entity, entity.getX() + mazeWidth);
        } else if (entity.getX() + Maze.TILE_SIZE > mazeWidth) {
            drawEntityAt(g, entity, entity.getX() - mazeWidth);
        }
    }

    private void drawEntityAt(Graphics2D g, Entity entity, int x) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.translate(x, entity.getY());
        entity.draw(copy, animationFrame);
        copy.dispose();
    }

    private void drawOverlay(Graphics2D g, int width, int height) {
        switch (world.getState()) {
            case READY -> drawBanner(g, width, height, "GET READY  " + world.getCountdownSeconds(),
                    "Level " + world.getLevel(), Theme.TITLE);
            case PAUSED -> {
                g.setColor(Theme.OVERLAY);
                g.fillRect(0, 0, width, height);
                drawBanner(g, width, height, "PAUSED", "P to resume  \u00B7  Esc to quit to menu", Theme.TEXT);
            }
            case CAUGHT -> drawBanner(g, width, height, "CAUGHT!",
                    "Answer an OOP question to save your life...", Theme.BUTTON_RED);
            case QUESTION, ANSWERED -> quizOverlay.draw(g, width, height, world.getCurrentQuestion(),
                    selectedAnswer, world.getChosenAnswer(), world.getLives());
            case LEVEL_CLEAR -> drawBanner(g, width, height, "LEVEL " + world.getLevel() + " CLEAR!",
                    "The hunters get smarter...", Theme.HIGHLIGHT);
            case GAME_OVER -> {
                g.setColor(Theme.OVERLAY);
                g.fillRect(0, 0, width, height);
                drawBanner(g, width, height, "GAME OVER", "Press Enter to continue", Theme.BUTTON_RED);
            }
            case PLAYING -> { /* no overlay */ }
        }
    }

    private void drawBanner(Graphics2D g, int width, int height, String title, String subtitle, Color titleColor) {
        int bannerHeight = 92;
        int top = (height - bannerHeight) / 2;
        g.setColor(Theme.OVERLAY);
        g.fillRect(0, top, width, bannerHeight);

        drawCentered(g, title, Theme.OVERLAY_FONT, titleColor, width, top + 44);
        drawCentered(g, subtitle, Theme.BODY_FONT, Theme.MUTED_TEXT, width, top + 74);
    }

    private static void drawCentered(Graphics2D g, String text, Font font, Color color, int width, int baseline) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, (width - metrics.stringWidth(text)) / 2, baseline);
    }
}
