package com.dsms.dto;

import com.dsms.model.Application;
import lombok.*;

import java.util.List;

/**
 * The admin dashboard application row, including the uploaded document file
 * names so the Verification View can show them for download.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminApplicationRow {

    private ApplicationView application;
    private List<String> documents;

    public static AdminApplicationRow from(Application app, List<String> documents) {
        AdminApplicationRow row = new AdminApplicationRow();
        row.setApplication(ApplicationView.from(app));
        row.setDocuments(documents);
        return row;
    }
}
