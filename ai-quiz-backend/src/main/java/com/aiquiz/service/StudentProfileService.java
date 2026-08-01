package com.aiquiz.service;

import com.aiquiz.dto.PracticeSubmitDTO;
import com.aiquiz.entity.Question;
import com.aiquiz.vo.StudentProfileVO;
import com.aiquiz.vo.WrongAnswerStatVO;

import java.util.List;

public interface StudentProfileService {
    StudentProfileVO getMyProfile(Long studentId);
    StudentProfileVO getStudentProfile(Long studentId);
    List<Question> getWeakQuestions(Long studentId);
    StudentProfileVO submitPractice(Long studentId, PracticeSubmitDTO dto);
    List<WrongAnswerStatVO> getExamWrongStats(Long examId);
    List<StudentProfileVO> getClassStudentProfiles(Long classId);
}
