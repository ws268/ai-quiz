package com.aiquiz.service;

import com.aiquiz.common.PageResult;
import com.aiquiz.dto.SubmitAnswerDTO;
import com.aiquiz.entity.ExamRecord;
import com.aiquiz.vo.ExamResultVO;
import com.aiquiz.vo.ExamRecordVO;

public interface ExamRecordService {
    ExamRecord startExam(Long examId, Long userId);
    ExamResultVO submitExam(Long recordId, SubmitAnswerDTO dto, Long userId);
    ExamResultVO getResult(Long recordId, Long userId);
    PageResult<ExamRecordVO> getMyRecords(Long userId, int page, int size);
}
