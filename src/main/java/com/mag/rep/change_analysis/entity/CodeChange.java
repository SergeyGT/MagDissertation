package com.mag.rep.change_analysis.entity;

import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "code_changes")
public class CodeChange {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @Column(name = "file_path", nullable = false)
    private String filePath;
    @Column(name = "change_type", nullable = false)
    private String changeType;
    @Column(name = "added_lines", nullable = false)
    private int addedLines;
    @Column(name = "deleted_lines", nullable = false)
    private int deletedLines;
    @Column(name = "changed_methods")
    private String changedMethods;
    @Column(name = "changed_classes")
    private String changedClasses;
    @Column(name = "changed_lines", length = 32000)
    private String changedLines;

    protected CodeChange() {
    }

    public CodeChange(Analysis analysis, String filePath, String changeType,
                      int addedLines, int deletedLines, String changedMethods,
                      String changedClasses, String changedLines) {
        this.id = UUID.randomUUID();
        this.analysis = analysis;
        this.filePath = filePath;
        this.changeType = changeType;
        this.addedLines = addedLines;
        this.deletedLines = deletedLines;
        this.changedMethods = changedMethods;
        this.changedClasses = changedClasses;
        this.changedLines = changedLines;
    }

    public UUID getId() { return id; }
    public String getFilePath() { return filePath; }
    public String getChangeType() { return changeType; }
    public int getAddedLines() { return addedLines; }
    public int getDeletedLines() { return deletedLines; }
    public String getChangedMethods() { return changedMethods; }
    public String getChangedClasses() { return changedClasses; }
    public String getChangedLines() { return changedLines; }
}
