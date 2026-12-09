package io.lakio.wildcrest.companion.languagemix;

import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.ResourceLocationException;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads the language mix from the enabled resource packs and applies it to the texts the game just loaded
 * (ADR-004). The rules come from the pack that wins {@link #RULES}; every pack that ships {@link #CHOICES}
 * chooses a language for some families, a pack above another winning a family both name.
 */
public final class LanguageMixResources {

    static final ResourceLocation RULES = ResourceLocation.fromNamespaceAndPath("wildcrest_companion", "language_mix/families.json");
    static final ResourceLocation CHOICES = ResourceLocation.fromNamespaceAndPath("wildcrest_companion", "language_mix/choices.json");

    private static final Logger LOG = LoggerFactory.getLogger("Wildcrest Companion");

    private LanguageMixResources() {
    }

    /**
     * @param table the texts the game loaded, by key; changed in place
     * @param languages the languages the game loaded into the table, the shown one last
     * @return the table
     */
    public static Map<String, String> mixed(Map<String, String> table, ResourceManager resources, List<String> languages) {
        Map<String, Choice> choices = choices(resources);
        if (choices.isEmpty()) {
            LOG.info("language mix: no resource pack chooses a language for a family of texts");
            return table;
        }
        Optional<FamilyRules> rules = rules(resources);
        if (rules.isEmpty()) {
            return table;
        }
        Map<String, String> languageByFamily = new LinkedHashMap<>();
        choices.forEach((family, choice) -> {
            if (rules.get().defines(family)) {
                languageByFamily.put(family, choice.language);
            } else {
                LOG.warn("language mix: the pack {} chooses {} for the family \"{}\", which {} does not define: ignored",
                        choice.pack, choice.language, family, RULES);
            }
        });
        String shownLanguage = languages.isEmpty() ? "" : languages.get(languages.size() - 1);
        Map<String, Integer> replaced = LanguageMix.apply(table, rules.get(), languageByFamily, shownLanguage,
                (language, consumer) -> readLanguage(resources, language, consumer));
        replaced.forEach((family, texts) -> {
            if (texts == 0) {
                LOG.warn("language mix: no text of the family \"{}\" exists in {}: it stays in {}",
                        family, languageByFamily.get(family), shownLanguage);
            }
        });
        LOG.info("language mix over {}: {}", shownLanguage, replaced.isEmpty() ? "every chosen family is already in that language"
                : replaced.entrySet().stream()
                        .map(family -> family.getKey() + " in " + languageByFamily.get(family.getKey()) + " (" + family.getValue() + " texts)")
                        .collect(Collectors.joining(", ")));
        return table;
    }

    private static Map<String, Choice> choices(ResourceManager resources) {
        Map<String, Choice> choices = new LinkedHashMap<>();
        // The stack goes from the lowest pack to the highest: a later one replaces an earlier one's choice.
        for (Resource file : resources.getResourceStack(CHOICES)) {
            try (Reader json = file.openAsReader()) {
                LanguageChoices.parse(json).forEach((family, language) -> choices.put(family, new Choice(language, file.sourcePackId())));
            } catch (IOException | IllegalArgumentException unreadable) {
                LOG.warn("language mix: the choices of the pack {} ({}) are ignored: {}", file.sourcePackId(), CHOICES, unreadable.getMessage());
            }
        }
        return choices;
    }

    private static Optional<FamilyRules> rules(ResourceManager resources) {
        Optional<Resource> file = resources.getResource(RULES);
        if (file.isEmpty()) {
            LOG.warn("language mix: packs choose languages but none ships the families ({}): nothing is mixed", RULES);
            return Optional.empty();
        }
        try (Reader json = file.get().openAsReader()) {
            return Optional.of(FamilyRules.parse(json));
        } catch (IOException | IllegalArgumentException unreadable) {
            LOG.error("language mix: the families of the pack {} ({}) cannot be read, nothing is mixed: {}",
                    file.get().sourcePackId(), RULES, unreadable.getMessage());
            return Optional.empty();
        }
    }

    /** Reads a language as the game does: each namespace's file, from every pack that has one, the lowest first. */
    private static void readLanguage(ResourceManager resources, String language, LanguageMix.TextConsumer consumer) {
        for (String namespace : resources.getNamespaces()) {
            List<Resource> files;
            try {
                files = resources.getResourceStack(ResourceLocation.fromNamespaceAndPath(namespace, "lang/" + language + ".json"));
            } catch (ResourceLocationException invalid) {
                // A pack's folder name that is no namespace; the game skips it the same way.
                LOG.warn("language mix: skipped the namespace \"{}\" for {}: {}", namespace, language, invalid.getMessage());
                continue;
            }
            for (Resource file : files) {
                try (InputStream json = file.open()) {
                    Language.loadFromJson(json, (key, text) -> consumer.accept(namespace, key, text));
                } catch (IOException | JsonParseException unreadable) {
                    LOG.warn("language mix: skipped {}:lang/{}.json of the pack {}: {}", namespace, language, file.sourcePackId(), unreadable.getMessage());
                }
            }
        }
    }

    private record Choice(String language, String pack) {
    }
}
