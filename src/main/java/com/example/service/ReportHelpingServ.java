// Save as: com/example/service/ReportService.java
package com.example.service;

import com.example.data.ReportDBCon;
import com.example.domain.TranscriptEntryGetSet;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * The "brain" for generating reports like transcripts.
 */
public class ReportHelpingServ {

    private ReportDBCon reportDao;

    public ReportHelpingServ() {
        this.reportDao = new ReportDBCon();
    }

    /**
     * Fetches the transcript data from the DAO.
     */
    public List<TranscriptEntryGetSet> getTranscript(String studentId) throws SQLException {
        return reportDao.getTranscriptData(studentId);
    }

    /**
     * Writes the transcript data to a CSV file.
     */
    public void writeTranscriptToCsv(List<TranscriptEntryGetSet> transcript, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {

            writer.write(TranscriptEntryGetSet.getCsvHeader());

            // write each data row
            for (TranscriptEntryGetSet entry : transcript) {
                writer.write(entry.toCsvRow());
            }
        }
    }
}