package com.aiquiz.service.impl;

import com.aiquiz.mapper.ExamMapper;
import com.aiquiz.mapper.ExamRecordMapper;
import com.aiquiz.mapper.QuestionMapper;
import com.aiquiz.mapper.UserMapper;
import com.aiquiz.entity.ExamRecord;
import com.aiquiz.service.StatisticsService;
import com.aiquiz.vo.StatisticsVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final UserMapper userMapper;
    private final QuestionMapper questionMapper;
    private final ExamMapper examMapper;
    private final ExamRecordMapper examRecordMapper;

    public StatisticsServiceImpl(UserMapper userMapper, QuestionMapper questionMapper,
                                  ExamMapper examMapper, ExamRecordMapper examRecordMapper) {
        this.userMapper = userMapper;
        this.questionMapper = questionMapper;
        this.examMapper = examMapper;
        this.examRecordMapper = examRecordMapper;
    }

    @Override
    public StatisticsVO getOverview() {
        StatisticsVO vo = new StatisticsVO();
        vo.setTotalQuestions(questionMapper.countAll());
        vo.setTotalExams(examMapper.countAll());
        vo.setTotalUsers(userMapper.countAll());
        vo.setTotalRecords(examRecordMapper.countAll());
        return vo;
    }

    @Override
    public List<StatisticsVO.ScoreDistribution> getScoreDistribution(Long examId) {
        List<ExamRecord> records = examRecordMapper.findByExamId(examId);
        int[] ranges = new int[5]; // 0-59, 60-69, 70-79, 80-89, 90-100
        for (ExamRecord r : records) {
            if (r.getScore() == null) continue;
            int score = r.getScore().intValue();
            if (score < 60) ranges[0]++;
            else if (score < 70) ranges[1]++;
            else if (score < 80) ranges[2]++;
            else if (score < 90) ranges[3]++;
            else ranges[4]++;
        }
        List<StatisticsVO.ScoreDistribution> list = new ArrayList<>();
        String[] labels = {"0-59分", "60-69分", "70-79分", "80-89分", "90-100分"};
        for (int i = 0; i < 5; i++) {
            StatisticsVO.ScoreDistribution d = new StatisticsVO.ScoreDistribution();
            d.setRange(labels[i]);
            d.setCount(ranges[i]);
            list.add(d);
        }
        return list;
    }

    @Override
    public StatisticsVO.UserProgress getUserProgress(Long userId) {
        List<ExamRecord> records = examRecordMapper.findByUserId(userId, 0, Integer.MAX_VALUE);
        StatisticsVO.UserProgress progress = new StatisticsVO.UserProgress();
        progress.setTotalAttempts(records.size());
        if (records.isEmpty()) {
            progress.setAvgScore(0);
            progress.setMaxScore(0);
            progress.setMinScore(0);
            return progress;
        }
        double avg = records.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(r -> r.getScore().doubleValue())
                .average().orElse(0);
        double max = records.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(r -> r.getScore().doubleValue())
                .max().orElse(0);
        double min = records.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(r -> r.getScore().doubleValue())
                .min().orElse(0);
        progress.setAvgScore(Math.round(avg * 10.0) / 10.0);
        progress.setMaxScore(max);
        progress.setMinScore(min);
        return progress;
    }
}
