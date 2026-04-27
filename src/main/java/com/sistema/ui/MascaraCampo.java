package com.sistema.ui;

import javax.swing.*;
import javax.swing.text.*;

public class MascaraCampo extends DocumentFilter {
    public static final String CPF     = "###.###.###-##";
    public static final String CNPJ    = "##.###.###/####-##";
    public static final String CELULAR = "(##) #####-####";
    public static final String FIXO    = "(##) ####-####";

    private String mascara;
    private final JTextField campo;

    public MascaraCampo(String mascara, JTextField campo) {
        this.mascara = mascara;
        this.campo   = campo;
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(this);
    }

    public void setMascara(String novaMascara) {
        this.mascara = novaMascara;
        try { campo.getDocument().remove(0, campo.getDocument().getLength()); }
        catch (BadLocationException ignored) {}
    }

    public static int maxDigitos(String mask) {
        int n = 0;
        for (char c : mask.toCharArray()) if (c == '#') n++;
        return n;
    }

    private static String soDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    private String formatar(String digitos) {
        StringBuilder sb = new StringBuilder();
        int d = 0;
        for (int i = 0; i < mascara.length() && d < digitos.length(); i++) {
            char m = mascara.charAt(i);
            sb.append(m == '#' ? digitos.charAt(d++) : m);
        }
        return sb.toString();
    }

    private int caretPos(int nDigitosAntes) {
        int n = 0;
        for (int i = 0; i < mascara.length(); i++) {
            if (mascara.charAt(i) == '#' && ++n == nDigitosAntes) return i + 1;
        }
        return formatar("0".repeat(maxDigitos(mascara))).length();
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        String atual    = fb.getDocument().getText(0, fb.getDocument().getLength());
        String antes    = soDigitos(atual.substring(0, offset));
        String inserido = soDigitos(text != null ? text : "");
        String depois   = soDigitos(atual.substring(Math.min(offset + length, atual.length())));

        String todos = antes + inserido + depois;
        int max = maxDigitos(mascara);
        if (todos.length() > max) todos = todos.substring(0, max);

        String formatado = formatar(todos);
        super.replace(fb, 0, atual.length(), formatado, attrs);

        int pos = caretPos(antes.length() + inserido.length());
        SwingUtilities.invokeLater(() ->
            campo.setCaretPosition(Math.min(pos, campo.getText().length())));
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
            throws BadLocationException {
        replace(fb, offset, 0, text, attr);
    }

    @Override
    public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
        replace(fb, offset, length, "", null);
    }
}
