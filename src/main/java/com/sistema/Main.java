package com.sistema;

import com.sistema.api.ApiServer;
import com.sistema.db.Banco;
import com.sistema.ui.TelaLogin;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Banco.inicializar();
        new Thread(ApiServer::iniciar, "api-server").start();
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
