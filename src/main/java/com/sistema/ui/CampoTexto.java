package com.sistema.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CampoTexto extends JTextField {
    private final String placeholder;

    public CampoTexto(String placeholder, int colunas) {
        super(colunas);
        this.placeholder = placeholder;
        setFont(Tema.FONTE_CAMPO);
        setForeground(Tema.TEXTO_ESCURO);
        setOpaque(false);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
        super.paintComponent(g2);
        if (getText().isEmpty() && !isFocusOwner()) {
            g2.setClip(null);
            g2.setFont(Tema.FONTE_NORMAL);
            g2.setColor(Tema.TEXTO_MUTED);
            Insets ins = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            int x = getHorizontalAlignment() == CENTER
                    ? (getWidth() - fm.stringWidth(placeholder)) / 2
                    : ins.left + 2;
            g2.drawString(placeholder, x, y);
        }
        g2.dispose();
    }
}
