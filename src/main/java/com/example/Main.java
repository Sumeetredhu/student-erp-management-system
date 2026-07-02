// Save as: com/example/Main.java
package com.example;

import com.example.ui.login_Interface;
import com.example.data.DatabaseSetup; // Import the new class
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // 1. Run Database Setup Logic First
        // This will create the DBs if they don't exist
        DatabaseSetup.initialize();

        // 2. Launch the Application UI
        SwingUtilities.invokeLater(login_Interface::new);
    }
}