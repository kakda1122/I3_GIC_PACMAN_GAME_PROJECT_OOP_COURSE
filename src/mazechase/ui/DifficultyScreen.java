package mazechase.ui;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;

import mazechase.audio.SoundEffects;
import mazechase.game.Difficulty;

/** Lets the player pick a difficulty, with a short description of the one in focus. */
public final class DifficultyScreen extends MenuScreen {

    private final ScreenNavigator navigator;
    private final JLabel descriptionLabel = new JLabel();

    public DifficultyScreen(ScreenNavigator navigator, SoundEffects sounds) {
        super(sounds);
        this.navigator = navigator;

        addHeading("SELECT DIFFICULTY");
        addSpace(32);
        addDifficultyButton(Difficulty.EASY, Theme.BUTTON_GREEN);
        addDifficultyButton(Difficulty.MEDIUM, Theme.BUTTON_YELLOW);
        addDifficultyButton(Difficulty.HARD, Theme.BUTTON_RED);
        addSpace(20);
        descriptionLabel.setText(Difficulty.EASY.getDescription());
        descriptionLabel.setFont(Theme.BODY_FONT);
        descriptionLabel.setForeground(Theme.MUTED_TEXT);
        addComponent(descriptionLabel);
        addSpace(28);
        addButton("BACK", Theme.BUTTON_GRAY, navigator::showMainMenu);
    }

    private void addDifficultyButton(Difficulty difficulty, Color color) {
        RoundedButton button = addButton(difficulty.getDisplayName().toUpperCase(), color,
                () -> navigator.startGame(difficulty));

        Runnable describe = () -> descriptionLabel.setText(difficulty.getDescription());
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                describe.run();
            }
        });
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                describe.run();
            }
        });
    }

    @Override
    protected void onBack() {
        navigator.showMainMenu();
    }
}
