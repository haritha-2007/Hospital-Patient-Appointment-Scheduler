package com.codenova.hospital;

import com.codenova.hospital.ui.Dashboard;
import com.codenova.hospital.util.AppData;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            Path dataDirectory = args.length > 0
                    ? Path.of(args[0])
                    : Path.of(System.getProperty("user.home"), ".codenova-hospital", "data");
            AppData data = AppData.open(dataDirectory);
            Dashboard.launch(data);
        } catch (IOException exception) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "The application could not open its local data files:\n" + exception.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE));
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
            System.err.println("Could not apply system look and feel: " + exception.getMessage());
        }
    }
}
