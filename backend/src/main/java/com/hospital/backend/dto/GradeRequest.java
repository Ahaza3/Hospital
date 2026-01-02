package com.hospital.backend.dto;

import java.util.List;

public class GradeRequest {
    private Long submissionId;
    private Integer score;
    private String comment;
    private List<RubricScoreRequest> rubricScores;

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<RubricScoreRequest> getRubricScores() {
        return rubricScores;
    }

    public void setRubricScores(List<RubricScoreRequest> rubricScores) {
        this.rubricScores = rubricScores;
    }
}
