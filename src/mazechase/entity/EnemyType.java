package mazechase.entity;

import java.awt.Color;
import java.util.Arrays;
import java.util.Optional;

import mazechase.entity.ai.AmbushBehavior;
import mazechase.entity.ai.ChaseBehavior;
import mazechase.entity.ai.EnemyBehavior;
import mazechase.entity.ai.WanderBehavior;

/**
 * The kinds of enemy, each with its maze symbol, colour and behaviour.
 */
public enum EnemyType {
    CHASER('C', new Color(0xFF5D73), new ChaseBehavior()),
    AMBUSHER('A', new Color(0xB388FF), new AmbushBehavior()),
    WANDERER('W', new Color(0x4DABF7), new WanderBehavior());

    private final char mazeSymbol;
    private final Color color;
    private final EnemyBehavior behavior;

    EnemyType(char mazeSymbol, Color color, EnemyBehavior behavior) {
        this.mazeSymbol = mazeSymbol;
        this.color = color;
        this.behavior = behavior;
    }

    public static Optional<EnemyType> fromMazeSymbol(char symbol) {
        return Arrays.stream(values())
                .filter(type -> type.mazeSymbol == symbol)
                .findFirst();
    }

    public Color getColor() {
        return color;
    }

    public EnemyBehavior getBehavior() {
        return behavior;
    }
}
