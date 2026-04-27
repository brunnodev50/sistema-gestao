package com.sistema.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class BotaoArredondado extends JButton {
    private Color corFundo;
    private final int raio;

    public BotaoArredondado(String texto, Color corFundo, Color corHover, int raio) {
        super(texto);
        this.corFundo = corFundo;
        this.raio = raio;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Tema.TEXTO_CLARO);
        setFont(Tema.FONTE_BTN);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            Color original = corFundo;
            @Override public void mouseEntered(MouseEvent e) { BotaoArredondado.this.corFundo = corHover; repaint(); }
            @Override public void mouseExited(MouseEvent e)  { BotaoArredondado.this.corFundo = original; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(corFundo);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), raio, raio));
        super.paintComponent(g2);
        g2.dispose();
    }
}
