package com.example.service;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BackupHelpingServ {

    // Database credentials
    private static final String DB_USER = "root";
    private static final String DB_PASS = "vasu@iiit2028";
    private static final String DB_NAME = "Student"; // We backup the ERP DB

    /**
     * Creates a SQL backup file of the Student database.
     */
    public String backupDatabase() throws IOException, InterruptedException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "backup_" + timeStamp + ".sql";
        // Save to user's home directory
        String filePath = System.getProperty("user.home") + File.separator + fileName;


        ProcessBuilder pb = new ProcessBuilder(
                "mysqldump",
                "-u" + DB_USER,
                "-p" + DB_PASS,
                DB_NAME,
                "-r",
                filePath
        );

        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode == 0) {
            return "Backup success! File saved to:\n" + filePath;
        } else {
            throw new IOException("Backup failed. Exit code: " + exitCode);
        }
    }

    /**
     * Restores the database from a specific SQL file.
     */
    public String restoreDatabase(File sqlFile) throws IOException, InterruptedException {


        String[] command = new String[]{
                "/bin/sh",
                "-c",
                "mysql -u " + DB_USER + " -p'" + DB_PASS + "' " + DB_NAME + " < \"" + sqlFile.getAbsolutePath() + "\""
        };

        ProcessBuilder pb = new ProcessBuilder(command);

        Process process = pb.start();
        int exitCode = process.waitFor();

        if (exitCode == 0) {
            return "Restore success! Database reverted.";
        } else {
            throw new IOException("Restore failed. Exit code: " + exitCode);
        }
    }
}