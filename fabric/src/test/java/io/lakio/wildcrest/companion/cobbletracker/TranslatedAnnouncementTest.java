package io.lakio.wildcrest.companion.cobbletracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.junit.jupiter.api.Test;

class TranslatedAnnouncementTest {

    private static final String TEMPLATE = "<purple>⚡ <tr:wildcrest.cobbletracker.galarian.chat:white:green></purple><gray>.</gray>";

    /** Parses as CobbleTracker's MiniMsg does: an empty root, one styled literal per run of text. */
    private static final Function<String, MutableComponent> TWO_RUNS = filled -> {
        int close = filled.indexOf("</purple>");
        String purple = filled.substring("<purple>".length(), close);
        return Component.empty()
                .append(Component.literal(purple).withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal(".").withStyle(ChatFormatting.GRAY));
    };

    @Test
    void aTemplateWithoutTokenIsParsedAsItIs() {
        MutableComponent parsed = Component.literal("A wild Meowth");
        MutableComponent result = TranslatedAnnouncement.parse("<white>A wild Meowth</white>", filled -> parsed,
                "cobblemon:meowth", "Meowth", "minecraft:plains");
        assertSame(parsed, result);
    }

    @Test
    void theSentenceTakesTheTokensPlaceAndStyle() {
        MutableComponent result = TranslatedAnnouncement.parse(TEMPLATE, TWO_RUNS, "cobblemon:meowth", "Meowth", "minecraft:plains");

        List<String> texts = new ArrayList<>();
        List<Component> sentences = new ArrayList<>();
        List<Style> sentenceParents = new ArrayList<>();
        walk(result, Style.EMPTY, texts, sentences, sentenceParents);

        assertEquals(List.of("⚡ ", "[sentence]", "."), texts);
        assertEquals(1, sentences.size());
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.LIGHT_PURPLE), sentenceParents.get(0).getColor());

        TranslatableContents sentence = (TranslatableContents) sentences.get(0).getContents();
        assertEquals("wildcrest.cobbletracker.galarian.chat", sentence.getKey());
        Component species = (Component) sentence.getArgs()[0];
        Component biome = (Component) sentence.getArgs()[1];
        assertEquals("cobblemon.species.meowth.name", ((TranslatableContents) species.getContents()).getKey());
        assertEquals("Meowth", ((TranslatableContents) species.getContents()).getFallback());
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.WHITE), species.getStyle().getColor());
        assertEquals("biome.minecraft.plains", ((TranslatableContents) biome.getContents()).getKey());
        assertEquals("Plains", ((TranslatableContents) biome.getContents()).getFallback());
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.GREEN), biome.getStyle().getColor());
    }

    @Test
    void aGradientKeepsTheMarkerWhole() {
        Function<String, MutableComponent> perCharacter = filled -> {
            MutableComponent root = Component.empty();
            filled.codePoints().forEach(point -> root.append(Component.literal(Character.toString(point))));
            return root;
        };
        MutableComponent result = TranslatedAnnouncement.parse("ab<tr:k>c", perCharacter, "cobblemon:meowth", "Meowth", "minecraft:plains");
        List<String> texts = new ArrayList<>();
        walk(result, Style.EMPTY, texts, new ArrayList<>(), new ArrayList<>());
        assertEquals(List.of("a", "b", "[sentence]", "c"), texts);
    }

    @Test
    void textAfterTheMarkerAndTheNodesChildrenKeepTheirPlace() {
        Function<String, MutableComponent> oneRunWithChild = filled -> Component.empty()
                .append(Component.literal(filled).withStyle(ChatFormatting.LIGHT_PURPLE)
                        .append(Component.literal(" child")));
        MutableComponent result = TranslatedAnnouncement.parse("<tr:k>!", oneRunWithChild, "cobblemon:meowth", "Meowth", "minecraft:plains");
        List<String> texts = new ArrayList<>();
        List<Style> sentenceParents = new ArrayList<>();
        walk(result, Style.EMPTY, texts, new ArrayList<>(), sentenceParents);
        assertEquals(List.of("[sentence]", "!", " child"), texts);
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.LIGHT_PURPLE), sentenceParents.get(0).getColor());
    }

    @Test
    void aSecondTokenIsLeftToCobbleTracker() {
        List<String> parsed = new ArrayList<>();
        TranslatedAnnouncement.parse("<tr:k> and <tr:other>", filled -> {
            parsed.add(filled);
            return Component.literal(filled);
        }, "cobblemon:meowth", "Meowth", "minecraft:plains");
        assertEquals(List.of(TranslatedAnnouncement.MARKER + " and <tr:other>"), parsed);
    }

    @Test
    void aWrongColorLeavesTheSentencesOwn() {
        MutableComponent result = TranslatedAnnouncement.parse("<tr:k:notacolor>", filled -> Component.literal(filled),
                "cobblemon:meowth", "Meowth", "minecraft:plains");
        List<Component> sentences = new ArrayList<>();
        walk(result, Style.EMPTY, new ArrayList<>(), sentences, new ArrayList<>());
        Component species = (Component) ((TranslatableContents) sentences.get(0).getContents()).getArgs()[0];
        assertNull(species.getStyle().getColor());
    }

    @Test
    void aMissingSpeciesIdShowsTheEnglishName() {
        MutableComponent result = TranslatedAnnouncement.parse("<tr:k>", filled -> Component.literal(filled), "", "Meowth", "minecraft:plains");
        List<Component> sentences = new ArrayList<>();
        walk(result, Style.EMPTY, new ArrayList<>(), sentences, new ArrayList<>());
        Component species = (Component) ((TranslatableContents) sentences.get(0).getContents()).getArgs()[0];
        assertEquals("Meowth", ((PlainTextContents) species.getContents()).text());
    }

    @Test
    void aParserThatDropsTheMarkerGetsTheTemplateBack() {
        List<String> parsed = new ArrayList<>();
        TranslatedAnnouncement.parse("<tr:k>", filled -> {
            parsed.add(filled);
            return Component.literal("dropped");
        }, "cobblemon:meowth", "Meowth", "minecraft:plains");
        assertEquals(List.of(TranslatedAnnouncement.MARKER, "<tr:k>"), parsed);
    }

    /** Lists, in reading order, each non-empty literal text and "[sentence]" for each translated sentence. */
    private static void walk(Component node, Style parent, List<String> texts, List<Component> sentences, List<Style> sentenceParents) {
        if (node.getContents() instanceof TranslatableContents translatable && translatable.getKey().startsWith("wildcrest.")
                || node.getContents() instanceof TranslatableContents bare && bare.getKey().equals("k")) {
            texts.add("[sentence]");
            sentences.add(node);
            sentenceParents.add(parent);
            return;
        }
        if (node.getContents() instanceof PlainTextContents plain && !plain.text().isEmpty()) {
            texts.add(plain.text());
        }
        Style style = node.getStyle().applyTo(parent);
        for (Component sibling : node.getSiblings()) {
            walk(sibling, style, texts, sentences, sentenceParents);
        }
    }
}
