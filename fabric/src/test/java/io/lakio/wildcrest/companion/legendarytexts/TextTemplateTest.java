package io.lakio.wildcrest.companion.legendarytexts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextTemplateTest {

    @Test
    void aPlainTextIsItsOwnTemplate() {
        check("A Darkrai appears!", null, "A Darkrai appears!");
        check("The flames ignite! ", null, "The flames ignite! ");
    }

    @Test
    void eachNumberIsAValue() {
        check("3/16 soul jars offered", null, "%s/%s soul jars offered", "3", "16");
    }

    @Test
    void thePlayersNameIsAValueEvenWithADigitInIt() {
        check("Don't hold back, dear Lakio42! Let's go!", "Lakio42", "Don't hold back, dear %s! Let's go!", "Lakio42");
    }

    @Test
    void thePlayersNameInsideAWordIsNotAValue() {
        check("My name is Mustard!", "Mus", "My name is Mustard!");
        check("Hello there, Mus! My name is Mustard!", "Mus", "Hello there, %s! My name is Mustard!", "Mus");
        check("Pokémon", "mon", "Pokémon");
    }

    @Test
    void aFormattingCodeIsNotANumber() {
        check("§8§o1h 20m 3s", "Lakio", "§8§o%sh %sm %ss", "1", "20", "3");
        check("the end §", null, "the end §");
    }

    @Test
    void whatFollowsALabelIsATextOfItsOwn() {
        check("Objective: Win Calyrex over.", null, "Objective: %s", TextTemplate.of("Win Calyrex over.", null));
        check(" • Cobalion: 3/5 footprints", null, " • Cobalion: %s", TextTemplate.of("3/5 footprints", null));
        check("You don't have Black Belt", null, "You don't have %s", TextTemplate.of("Black Belt", null));
    }

    @Test
    void aColonInASentenceOrAtTheEndIsNotALabel() {
        check("The Icerend Seal Weakens. Progress: 3/8", null, "The Icerend Seal Weakens. Progress: %s/%s", "3", "8");
        check("Calyrex: ", null, "Calyrex: ");
        check("You don't have any galar particles", null, "You don't have any galar particles");
        check("You don't have ", null, "You don't have ");
    }

    private static void check(String english, String playerName, String template, Object... values) {
        assertEquals(new TextTemplate(template, List.of(values), english), TextTemplate.of(english, playerName));
    }
}
