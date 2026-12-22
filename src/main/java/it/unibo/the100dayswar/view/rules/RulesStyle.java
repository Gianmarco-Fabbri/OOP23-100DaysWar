package it.unibo.the100dayswar.view.rules;

import java.awt.Color;
import java.awt.Font;

import javax.swing.text.AttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Enum that models the ways in which the lines of the rules are written.
 */
enum RulesStyle {
    /** The title of a chapter: it is the only line without spaces before it. */
    TITLE(24, new Color(0x8C4A12), 0, 26, 8),

    /** The name of an action, that begins with its number. */
    SECTION(16, Side.HUMAN.getColor(), 0, 14, 4),

    /** An element of a list. */
    ELEMENT(16, PixelStyle.INK, 32, 6, 2),

    /** Any other line. */
    TEXT(16, PixelStyle.INK, 0, 6, 2);

    private static final int FONT_GRID = 8;
    private static final float LINE_SPACING = 0.35f;
    private static final String SECTION_START = "\\d+\\..*";
    private static final String ELEMENT_START = "\u2022";

    private final int size;
    private final Color color;
    private final int indent;
    private final int spaceAbove;
    private final int spaceBelow;

    /**
     * Constructor of the style.
     *
     * @param size the size of the font
     * @param color the color of the text
     * @param indent the space before the lines after the first one
     * @param spaceAbove the space above the paragraph
     * @param spaceBelow the space below the paragraph
     */
    RulesStyle(final int size, final Color color, final int indent, final int spaceAbove, final int spaceBelow) {
        this.size = size;
        this.color = color;
        this.indent = indent;
        this.spaceAbove = spaceAbove;
        this.spaceBelow = spaceBelow;
    }

    /**
     * Recognizes the style of a line.
     *
     * @param line the line, as it is written in the file
     * @return the style
     */
    static RulesStyle of(final String line) {
        final String content = line.strip();
        if (!Character.isWhitespace(line.charAt(0))) {
            return TITLE;
        } else if (content.matches(SECTION_START)) {
            return SECTION;
        }
        return content.startsWith(ELEMENT_START) ? ELEMENT : TEXT;
    }

    /**
     * Returns the font of a text.
     *
     * @param attributes the attributes of the text
     * @return the font of the game with the right size
     */
    static Font getFont(final AttributeSet attributes) {
        return PixelStyle.font(Math.max(1, StyleConstants.getFontSize(attributes) / FONT_GRID));
    }

    /**
     * Returns the attributes of the text.
     *
     * @return the attributes
     */
    SimpleAttributeSet getAttributes() {
        final SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setFontSize(attributes, size);
        StyleConstants.setForeground(attributes, color);
        StyleConstants.setLineSpacing(attributes, LINE_SPACING);
        StyleConstants.setSpaceAbove(attributes, spaceAbove);
        StyleConstants.setSpaceBelow(attributes, spaceBelow);
        StyleConstants.setLeftIndent(attributes, indent);
        StyleConstants.setFirstLineIndent(attributes, -indent);
        return attributes;
    }
}
