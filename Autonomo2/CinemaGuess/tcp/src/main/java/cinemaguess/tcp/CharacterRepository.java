
package cinemaguess.tcp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CharacterRepository {

    public static List<MovieCharacter> loadCharacters() {

        List<MovieCharacter> characters = new ArrayList<>();

        characters.add(new MovieCharacter(
            "Harry Potter",
            "Harry Potter",
            "img/personajes/harry.png",
            List.of(
                "Expecto Patronum!",
                "Expelliarmus!",
                "Lumos!",
                "I solemnly swear that I am up to no good."
            ),
            List.of("Harry", "Harry Potter")
        ));

        characters.add(new MovieCharacter(
            "Darth Vader",
            "Star Wars",
            "img/personajes/vader.png",
            List.of(
                "No, I am your father.",
                "I find your lack of faith disturbing.",
                "The Force is strong with this one.",
                "You underestimate the power of the dark side."
            ),
            List.of("Vader", "Anakin", "Anakin Skywalker")
        ));

        characters.add(new MovieCharacter(
            "Shrek",
            "Shrek",
            "img/personajes/shrek.png",
            List.of(
                "Ogres are like onions.",
                "This is the part where you run away.",
                "What are you doing in my swamp?",
                "That'll do, Donkey. That'll do."
            ),
            List.of("Shrek")
        ));

        characters.add(new MovieCharacter(
            "Jack Sparrow",
            "Piratas del Caribe",
            "img/personajes/jack.png",
            List.of(
                "Savvy?",
                "But why is the rum gone?",
                "Bring me that horizon.",
                "Not all treasure is silver and gold, mate."
            ),
            List.of("Jack", "Capitan Jack Sparrow")
        ));

        characters.add(new MovieCharacter(
            "Tony Stark",
            "Iron Man",
            "img/personajes/ironman.png",
            List.of(
                "I am Iron Man.",
                "Genius, billionaire, playboy, philanthropist.",
                "Sometimes you gotta run before you can walk.",
                "Part of the journey is the end."
            ),
            List.of("Iron Man", "Ironman", "Tony")
        ));

        return characters;
    }

    public static List<MovieCharacter> shuffledCharacters() {

        List<MovieCharacter> characters = loadCharacters();

        Collections.shuffle(characters);

        return characters;
    }
}
