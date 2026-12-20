package mazechase.quiz;

import java.util.ArrayList;
import java.util.List;

/**
 * The Object-Oriented Programming questions asked when a hunter catches the player.
 *
 * <p>To add a question, add one more {@code question(...)} line. The first choice you write is
 * always the correct one; choices are shuffled before they are shown.
 */
public final class OopQuestions {

    public static final List<Question> ALL = List.of(
            question("Which keyword makes a class inherit from another class?",
                    "A class uses 'extends' to inherit from one superclass. 'implements' is for interfaces.",
                    "extends", "implements", "inherits", "super"),

            question("Making fields private and changing them only through methods is called...",
                    "Encapsulation protects an object's state by hiding its data behind methods.",
                    "Encapsulation", "Inheritance", "Polymorphism", "Abstraction"),

            question("Which of these can NOT be created with 'new'?",
                    "An abstract class is incomplete on purpose. You create objects of its concrete subclasses.",
                    "An abstract class", "A final class", "A subclass", "A class with private fields"),

            question("One method call behaving differently depending on the object's real type is...",
                    "Polymorphism: e.g. entity.update() runs Player's or Enemy's version at runtime.",
                    "Polymorphism", "Encapsulation", "Overloading", "Composition"),

            question("How many classes can a Java class extend directly?",
                    "Java has single inheritance for classes, but a class can implement many interfaces.",
                    "Only one", "Two", "As many as needed", "None"),

            question("Which call runs the parent class constructor?",
                    "super(...) must be the first statement in a constructor when you use it.",
                    "super()", "this()", "parent()", "base()"),

            question("Same method name, different parameter lists, in one class. This is...",
                    "Overloading is decided at compile time from the argument types.",
                    "Overloading", "Overriding", "Hiding", "Inheritance"),

            question("A subclass giving its own version of an inherited method is...",
                    "Overriding. Mark it with @Override so the compiler checks the method signature.",
                    "Overriding", "Overloading", "Encapsulation", "Casting"),

            question("Which access modifier makes a member visible only inside its own class?",
                    "private is the most restrictive modifier: only code in the same class can use it.",
                    "private", "protected", "public", "no modifier (package)"),

            question("What does 'final' mean on a class?",
                    "A final class cannot be extended. Many classes in this game are final.",
                    "It cannot be extended", "It cannot be instantiated",
                    "All its fields are static", "All its methods are abstract"),

            question("A 'static' field belongs to...",
                    "A static field is shared by every object of the class; there is only one copy.",
                    "The class (shared by all objects)", "Each object separately",
                    "Only the main method", "Only subclasses"),

            question("Which statement about abstract methods is true?",
                    "An abstract method has no body; every concrete subclass must implement it.",
                    "They have no body", "They must be private", "They must be static",
                    "They can only be in interfaces"),

            question("What must a constructor's name be?",
                    "A constructor has the same name as its class and no return type.",
                    "The same as the class", "constructor", "init", "Any name you like"),

            question("Inside a method, what does 'this' refer to?",
                    "'this' is a reference to the object whose method is running.",
                    "The current object", "The parent class", "The main class", "The last object created"),

            question("\"A Car has an Engine\" describes which relationship?",
                    "Has-a is composition: one object holds another as a field.",
                    "Composition (has-a)", "Inheritance (is-a)", "Overloading", "Polymorphism"),

            question("\"A Dog is an Animal\" describes which relationship?",
                    "Is-a is inheritance: class Dog extends Animal.",
                    "Inheritance (is-a)", "Composition (has-a)", "Encapsulation", "Overloading"),

            question("Which keyword does a class use to adopt an interface?",
                    "class Robot implements Movable { ... }. A class may implement many interfaces.",
                    "implements", "extends", "uses", "interface"),

            question("In this game, Player and Enemy both extend which class?",
                    "Entity is abstract and holds the shared movement code; each subclass overrides chooseDirectionAtTile().",
                    "Entity", "Maze", "GameWorld", "JPanel"),

            question("Chase, Ambush and Wander behaviours behind one EnemyBehavior interface is which pattern?",
                    "Strategy: the algorithm is swapped by plugging in a different object.",
                    "Strategy", "Singleton", "Factory", "Builder"),

            question("Which class is the root of every class in Java?",
                    "Every class extends java.lang.Object, directly or indirectly.",
                    "Object", "Class", "Main", "System"),

            question("Showing only the essential features and hiding the details is called...",
                    "Abstraction: you use what an object does without knowing how it does it.",
                    "Abstraction", "Inheritance", "Overloading", "Compilation"),

            question("What is an object?",
                    "A class is the blueprint; an object is one instance of it, created with 'new'.",
                    "An instance of a class", "A blueprint for classes", "A Java keyword", "A kind of loop"),

            question("What is the default value of an int field that was never assigned?",
                    "Fields get default values (0, false, null). Local variables do not and must be assigned.",
                    "0", "null", "-1", "A random number"),

            question("How should you compare the text of two String objects?",
                    "== compares references (same object?), equals() compares the characters.",
                    "a.equals(b)", "a == b", "a = b", "a instanceof b"),

            question("Which operator checks whether an object is of a given type?",
                    "obj instanceof Dog is true when obj is a Dog or a subclass of Dog.",
                    "instanceof", "typeof", "isA", "sizeof"),

            question("Animal a = new Dog(); a.speak(); Dog overrides speak(). Which version runs?",
                    "Dynamic binding: the object's real type (Dog) decides at runtime, not the variable type.",
                    "Dog's speak()", "Animal's speak()", "Both, one after the other", "It does not compile"));

    private OopQuestions() {
    }

    /** The first choice is the correct answer. */
    private static Question question(String text, String explanation, String correct, String... wrong) {
        List<String> choices = new ArrayList<>();
        choices.add(correct);
        choices.addAll(List.of(wrong));
        return new Question(text, choices, 0, explanation);
    }
}
