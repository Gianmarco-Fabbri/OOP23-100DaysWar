package it.unibo.the100dayswar.view.style;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JToolTip;
import javax.swing.KeyStroke;

/**
 * Class that models the wooden button of the game.
 * It is lighter under the pointer, darker when it is pressed and grey when it cannot be used.
 */
public class PixelButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final int FONT_GRID = 8;
    private static final int GAP = 8;
    private static final int TIP_BORDER = 6;
    private static final int COIN = PixelPictures.ICON_SIDE;
    private static final float DISABLED_OPACITY = 0.45f;
    private static final Color DISABLED_TEXT = new Color(0xB8AFA6);

    private final int times;
    private String price;
    private boolean focusVisible;

    /**
     * Constructor of a button with a text.
     *
     * @param text the text
     * @param times the size of the font, in multiples of 8 pixels
     * @param size the size
     */
    public PixelButton(final String text, final int times, final Dimension size) {
        this(text, times, size, null);
    }

    /**
     * Constructor of a button with a text and an icon.
     *
     * @param text the text
     * @param times the size of the font, in multiples of 8 pixels
     * @param size the size
     * @param icon the icon
     */
    public PixelButton(final String text, final int times, final Dimension size, final Icon icon) {
        super(text, icon);
        this.times = times;
        super.setFont(PixelStyle.font(times));
        super.setPreferredSize(size);
        super.setMinimumSize(size);
        super.setContentAreaFilled(false);
        super.setBorderPainted(false);
        super.setFocusPainted(false);
        super.setRolloverEnabled(true);
        super.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        super.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "pressed");
        super.getInputMap().put(KeyStroke.getKeyStroke("released ENTER"), "released");
    }

    /**
     * Sets the price written under the text.
     *
     * @param price the price
     */
    public final void setPrice(final String price) {
        this.price = price;
        repaint();
    }

    /**
     * Shows a golden border when the button is the one that the keyboard would press.
     *
     * @param visible true to show the border
     */
    public final void setFocusVisible(final boolean visible) {
        this.focusVisible = visible;
    }

    /**
     * Enables the button, or disables it explaining the reason to who moves the pointer over it.
     *
     * @param reason the reason for which the button cannot be used, empty if it can
     */
    public final void setUsable(final String reason) {
        setEnabled(reason.isEmpty());
        setToolTipText(reason.isEmpty() ? null : reason);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEnabled(final boolean enabled) {
        super.setEnabled(enabled);
        setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public JToolTip createToolTip() {
        final JToolTip tip = super.createToolTip();
        tip.setFont(PixelStyle.font(1));
        tip.setForeground(PixelStyle.INK);
        tip.setBackground(PixelStyle.PAPER);
        tip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PixelStyle.INK, PixelStyle.SQUARE),
            BorderFactory.createEmptyBorder(TIP_BORDER, TIP_BORDER, TIP_BORDER, TIP_BORDER)));
        return tip;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void paintComponent(final Graphics graphics) {
        final PixelPainter.Look look = getLook();
        PixelPainter.wood(graphics, 0, 0, getWidth(), getHeight(), look);
        if (focusVisible && isFocusOwner()) {
            graphics.setColor(PixelStyle.GOLD);
            for (int i = 0; i < PixelStyle.SQUARE; i++) {
                final int side = GAP + i;
                graphics.drawRect(side, side, getWidth() - 2 * side - 1, getHeight() - 2 * side - 1);
            }
        }
        final Graphics2D content = (Graphics2D) graphics.create();
        if (look == PixelPainter.Look.PRESSED) {
            content.translate(0, PixelStyle.SQUARE);
        }
        final int textWidth = getText().isEmpty() ? 0 : PixelPainter.textWidth(graphics, getText(), times);
        final int iconWidth = getIcon() == null ? 0 : getIcon().getIconWidth();
        final int gap = textWidth == 0 || iconWidth == 0 ? 0 : GAP;
        final int left = price == null ? (getWidth() - iconWidth - gap - textWidth) / 2 : GAP;
        paintIcon(content, left);
        paintTexts(content, left + iconWidth + gap);
        content.dispose();
    }

    private PixelPainter.Look getLook() {
        if (!isEnabled()) {
            return PixelPainter.Look.DISABLED;
        } else if (getModel().isArmed() && getModel().isPressed()) {
            return PixelPainter.Look.PRESSED;
        }
        return getModel().isRollover() ? PixelPainter.Look.HOVER : PixelPainter.Look.NORMAL;
    }

    private void paintIcon(final Graphics2D graphics, final int x) {
        if (getIcon() != null) {
            final Graphics2D faded = (Graphics2D) graphics.create();
            if (!isEnabled()) {
                faded.setComposite(AlphaComposite.SrcOver.derive(DISABLED_OPACITY));
            }
            getIcon().paintIcon(this, faded, x, (getHeight() - getIcon().getIconHeight()) / 2);
            faded.dispose();
        }
    }

    private void paintTexts(final Graphics2D graphics, final int x) {
        final int height = FONT_GRID * times;
        final Color textColor = isEnabled() ? Color.WHITE : DISABLED_TEXT;
        if (price == null) {
            PixelPainter.shadowedText(graphics, getText(), x, (getHeight() - height) / 2 + 1, times, textColor);
            return;
        }
        final int top = (getHeight() - height - GAP - COIN) / 2 + 1;
        final boolean number = !price.isEmpty() && Character.isDigit(price.charAt(0));
        PixelPainter.shadowedText(graphics, getText(), x, top, times, textColor);
        Optional.of(PixelPictures.icon("coin", 1)).filter(coin -> number && isEnabled())
            .ifPresent(coin -> coin.paintIcon(this, graphics, x, top + height + GAP));
        PixelPainter.shadowedText(graphics, price, number && isEnabled() ? x + COIN + 4 : x, top + height + GAP, 2,
            isEnabled() ? PixelStyle.YELLOW : DISABLED_TEXT);
    }
}
