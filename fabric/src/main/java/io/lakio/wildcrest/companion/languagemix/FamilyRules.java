package io.lakio.wildcrest.companion.languagemix;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Sorts the game's texts into families (ADR-004): an ordered list of rules, the first one that fits a text
 * gives its family. A rule names namespaces, keys, both or neither; a text no rule fits has no family.
 */
public final class FamilyRules {

    /** A family's id, as the rules and the choices write it. */
    static final Pattern FAMILY = Pattern.compile("[a-z0-9_]+");

    /**
     * The character reads the rules may spend on one text. The patterns come from a resource pack, which a server
     * can supply: one that backtracks without end would freeze the game on its render thread. Wildcrest's rules
     * spend 308 reads on their costliest key (ADR-004).
     */
    static final int READS_PER_TEXT = 100_000;

    private final List<Rule> rules;

    private FamilyRules(List<Rule> rules) {
        this.rules = rules;
    }

    /**
     * @param json {@code {"rules": [{"family": "places", "namespaces": ["..."], "keys": ["..."]}, ...]}}: a namespace
     *     pattern fits the whole namespace of the language file, a key pattern fits anywhere in the key
     * @throws IllegalArgumentException when the text is not that, its message says what is wrong
     */
    public static FamilyRules parse(Reader json) {
        JsonElement root;
        try {
            root = JsonParser.parseReader(json);
        } catch (JsonParseException malformed) {
            throw new IllegalArgumentException("not JSON: " + malformed.getMessage(), malformed);
        }
        if (!root.isJsonObject() || !root.getAsJsonObject().has("rules") || !root.getAsJsonObject().get("rules").isJsonArray()) {
            throw new IllegalArgumentException("no \"rules\" list");
        }
        List<Rule> rules = new ArrayList<>();
        for (JsonElement element : root.getAsJsonObject().getAsJsonArray("rules")) {
            int number = rules.size() + 1;
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("rule " + number + " is not an object");
            }
            JsonObject rule = element.getAsJsonObject();
            String family = string(rule.get("family"), "the family of rule " + number);
            if (!FAMILY.matcher(family).matches()) {
                throw new IllegalArgumentException("the family of rule " + number + ", \"" + family + "\", is not lower case letters, digits and _");
            }
            rules.add(new Rule(family, patterns(rule, "namespaces", number), patterns(rule, "keys", number)));
        }
        return new FamilyRules(List.copyOf(rules));
    }

    /**
     * The family of a text, by the namespace of the language file that holds it and its key.
     *
     * @throws IllegalStateException when a rule's pattern runs away on this text; its message names the rule
     */
    public Optional<String> familyOf(String namespace, String key) {
        Reads reads = new Reads();
        CharSequence countedNamespace = new Counted(namespace, reads);
        CharSequence countedKey = new Counted(key, reads);
        for (int index = 0; index < rules.size(); index++) {
            Rule rule = rules.get(index);
            try {
                if (rule.fits(countedNamespace, countedKey)) {
                    return Optional.of(rule.family);
                }
            } catch (OutOfReads | StackOverflowError runaway) {
                // A pattern can also nest a call per character: on a long key the stack ends before the reads do.
                throw new IllegalStateException("rule " + (index + 1) + " (\"" + rule.family + "\") has a pattern that runs away on the key \""
                        + (key.length() > 80 ? key.substring(0, 80) + "..." : key) + "\" of the namespace \"" + namespace + "\"", runaway);
            }
        }
        return Optional.empty();
    }

    public boolean defines(String family) {
        return rules.stream().anyMatch(rule -> rule.family.equals(family));
    }

    private static List<Pattern> patterns(JsonObject rule, String name, int number) {
        if (!rule.has(name)) {
            return List.of();
        }
        if (!rule.get(name).isJsonArray()) {
            throw new IllegalArgumentException("\"" + name + "\" of rule " + number + " is not a list");
        }
        JsonArray list = rule.getAsJsonArray(name);
        if (list.isEmpty()) {
            // An empty list would read as "any", the opposite of what leaving a list empty suggests.
            throw new IllegalArgumentException("\"" + name + "\" of rule " + number + " is empty: leave it out to fit any");
        }
        List<Pattern> patterns = new ArrayList<>();
        for (JsonElement element : list) {
            String pattern = string(element, "a pattern in \"" + name + "\" of rule " + number);
            try {
                patterns.add(Pattern.compile(pattern));
            } catch (PatternSyntaxException invalid) {
                throw new IllegalArgumentException("the pattern \"" + pattern + "\" in \"" + name + "\" of rule " + number
                        + " is not a regular expression: " + invalid.getDescription(), invalid);
            }
        }
        return List.copyOf(patterns);
    }

    private static String string(JsonElement element, String what) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(what + " is not a text");
        }
        return element.getAsString();
    }

    /** An empty list fits any namespace, or any key. */
    private record Rule(String family, List<Pattern> namespaces, List<Pattern> keys) {

        boolean fits(CharSequence namespace, CharSequence key) {
            return (namespaces.isEmpty() || namespaces.stream().anyMatch(pattern -> pattern.matcher(namespace).matches()))
                    && (keys.isEmpty() || keys.stream().anyMatch(pattern -> pattern.matcher(key).find()));
        }
    }

    /** How many character reads the rules have left for one text. */
    private static final class Reads {
        private int left = READS_PER_TEXT;
    }

    /** A text that counts its reads, so a pattern cannot spend more than {@link #READS_PER_TEXT} on it. */
    private record Counted(String text, Reads reads) implements CharSequence {

        @Override
        public char charAt(int index) {
            if (--reads.left < 0) {
                throw new OutOfReads();
            }
            return text.charAt(index);
        }

        @Override
        public int length() {
            return text.length();
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return new Counted(text.substring(start, end), reads);
        }

        @Override
        public String toString() {
            return text;
        }
    }

    private static final class OutOfReads extends RuntimeException {
    }
}
