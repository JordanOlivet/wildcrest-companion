package io.lakio.wildcrest.companion.languagemix;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Mixes languages by family (ADR-004): in the game's table of texts, the texts of each chosen family are
 * replaced by those of the family's language. A text that language does not have keeps the game's.
 */
public final class LanguageMix {

    /** Every text a language has, whatever resource pack or mod it comes from, a pack above after a pack below. */
    @FunctionalInterface
    public interface Texts {
        void forEach(String language, TextConsumer consumer);
    }

    @FunctionalInterface
    public interface TextConsumer {
        void accept(String namespace, String key, String text);
    }

    private LanguageMix() {
    }

    /**
     * @param table the game's texts by key, in the shown language; changed in place, and only once every
     *     language was read: a failure on the way leaves it as it was
     * @param languageByFamily the language chosen for each family
     * @param shownLanguage the game's language: a family that chooses it is already in it, and is left out
     * @return the number of texts replaced, for each family read in another language
     * @throws IllegalStateException when a rule's pattern runs away on a text
     */
    public static Map<String, Integer> apply(Map<String, String> table, FamilyRules rules, Map<String, String> languageByFamily,
                                             String shownLanguage, Texts texts) {
        Map<String, Integer> replaced = new LinkedHashMap<>();
        Set<String> languages = new LinkedHashSet<>();
        languageByFamily.forEach((family, language) -> {
            if (!language.equals(shownLanguage)) {
                replaced.put(family, 0);
                languages.add(language);
            }
        });
        Map<String, String> mixed = new HashMap<>();
        for (String language : languages) {
            texts.forEach(language, (namespace, key, text) -> {
                Optional<String> family = rules.familyOf(namespace, key);
                // The same key comes once per pack that has it: the last one wins, and it counts once.
                if (family.isPresent() && language.equals(languageByFamily.get(family.get())) && mixed.put(key, text) == null) {
                    replaced.merge(family.get(), 1, Integer::sum);
                }
            });
        }
        table.putAll(mixed);
        return replaced;
    }
}
