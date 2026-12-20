package mazechase.ui;

import mazechase.audio.SoundEffects;
import mazechase.entity.EnemyType;
import mazechase.game.GameWorld;

/** Explains the goal, the controls and the three kinds of hunter. */
public final class HowToPlayScreen extends MenuScreen {

    private final ScreenNavigator navigator;

    public HowToPlayScreen(ScreenNavigator navigator, SoundEffects sounds) {
        super(sounds);
        this.navigator = navigator;

        addHeading("HOW TO PLAY");
        addSpace(24);
        addLabel(instructionsHtml(), Theme.BODY_FONT, Theme.TEXT);
        addSpace(32);
        addButton("BACK", Theme.BUTTON_GRAY, navigator::showMainMenu);
    }

    private static String instructionsHtml() {
        return "<html><div style='width:380px'>"
                + section("Goal")
                + "Eat every pellet to clear the level. Each pellet is worth "
                + GameWorld.POINTS_PER_PELLET + " points. Each new level makes the hunters smarter."
                + section("Caught? Answer the OOP question!")
                + "Right answer: you keep your life and get +" + GameWorld.POINTS_PER_CORRECT_ANSWER
                + " points. Wrong answer: you lose a life, and you learn the right one."
                + section("Controls")
                + key("Arrow keys / WASD") + " move. Press a turn early and it is remembered.<br>"
                + key("P") + " or " + key("Space") + " pause &nbsp; "
                + key("M") + " sound on/off &nbsp; "
                + key("Esc") + " pause, then back to menu<br>"
                + "Answer questions with " + key("1-4") + ", " + key("Up/Down + Enter") + " or the mouse"
                + section("The hunters")
                + hunter(EnemyType.CHASER, "Chaser", "comes straight for you.")
                + hunter(EnemyType.AMBUSHER, "Ambusher", "tries to cut you off.")
                + hunter(EnemyType.WANDERER, "Wanderer", "roams the maze at random.")
                + section("Tip")
                + "The open edges of the maze are tunnels: leave on one side, come back on the other."
                + "</div></html>";
    }

    private static String section(String title) {
        return "<p style='margin-top:12px; color:#FFD166'><b>" + title.toUpperCase() + "</b></p>";
    }

    private static String key(String name) {
        return "<b>" + name + "</b>";
    }

    private static String hunter(EnemyType type, String name, String behaviour) {
        String hex = String.format("#%06X", type.getColor().getRGB() & 0xFFFFFF);
        return "<span style='color:" + hex + "'><b>&#9632; " + name + "</b></span> " + behaviour + "<br>";
    }

    @Override
    protected void onBack() {
        navigator.showMainMenu();
    }
}
