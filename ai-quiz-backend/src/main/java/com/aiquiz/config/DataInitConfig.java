package com.aiquiz.config;

import com.aiquiz.entity.Exam;
import com.aiquiz.entity.ExamQuestion;
import com.aiquiz.entity.Question;
import com.aiquiz.mapper.ExamMapper;
import com.aiquiz.mapper.ExamQuestionMapper;
import com.aiquiz.mapper.QuestionMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@Order(1)
public class DataInitConfig implements CommandLineRunner {

    private final QuestionMapper questionMapper;
    private final ExamMapper examMapper;
    private final ExamQuestionMapper examQuestionMapper;

    public DataInitConfig(QuestionMapper questionMapper, ExamMapper examMapper,
                          ExamQuestionMapper examQuestionMapper) {
        this.questionMapper = questionMapper;
        this.examMapper = examMapper;
        this.examQuestionMapper = examQuestionMapper;
    }

    @Override
    public void run(String... args) {
        // 已有数据则跳过，避免重复插入
        long count = questionMapper.countAll();
        if (count > 0) {
            return;
        }
        insertQuestions();
        insertExam();
    }

    private void insertQuestions() {
        Question q1 = new Question();
        q1.setType("SINGLE_CHOICE");
        q1.setSubject("计算机网络");
        q1.setDifficulty(1);
        q1.setContent("OSI参考模型有几层？");
        q1.setOptionsJson("[{\"label\":\"A\",\"text\":\"5层\"},{\"label\":\"B\",\"text\":\"7层\"},{\"label\":\"C\",\"text\":\"4层\"},{\"label\":\"D\",\"text\":\"6层\"}]");
        q1.setAnswer("B");
        q1.setAnalysis("OSI模型共7层：物理层、数据链路层、网络层、传输层、会话层、表示层、应用层。");
        q1.setCreatedBy(1L);
        questionMapper.insert(q1);

        Question q2 = new Question();
        q2.setType("TRUE_FALSE");
        q2.setSubject("计算机网络");
        q2.setDifficulty(1);
        q2.setContent("TCP协议是面向连接的可靠传输协议。");
        q2.setOptionsJson(null);
        q2.setAnswer("TRUE");
        q2.setAnalysis("TCP是面向连接的可靠传输协议，提供三次握手建立连接。");
        q2.setCreatedBy(1L);
        questionMapper.insert(q2);

        Question q3 = new Question();
        q3.setType("SINGLE_CHOICE");
        q3.setSubject("数据结构");
        q3.setDifficulty(2);
        q3.setContent("栈的特点是什么？");
        q3.setOptionsJson("[{\"label\":\"A\",\"text\":\"先进先出\"},{\"label\":\"B\",\"text\":\"后进先出\"},{\"label\":\"C\",\"text\":\"随机存取\"},{\"label\":\"D\",\"text\":\"顺序存取\"}]");
        q3.setAnswer("B");
        q3.setAnalysis("栈是后进先出（LIFO）的线性表。");
        q3.setCreatedBy(1L);
        questionMapper.insert(q3);

        Question q4 = new Question();
        q4.setType("SHORT_ANSWER");
        q4.setSubject("数据库");
        q4.setDifficulty(2);
        q4.setContent("请简述数据库事务的ACID特性。");
        q4.setOptionsJson(null);
        q4.setAnswer("原子性(Atomicity)、一致性(Consistency)、隔离性(Isolation)、持久性(Durability)。");
        q4.setAnalysis("ACID是数据库事务的四个基本特性。");
        q4.setCreatedBy(1L);
        questionMapper.insert(q4);

        Question q5 = new Question();
        q5.setType("MULTI_CHOICE");
        q5.setSubject("计算机网络");
        q5.setDifficulty(2);
        q5.setContent("以下哪些是应用层协议？（多选）");
        q5.setOptionsJson("[{\"label\":\"A\",\"text\":\"HTTP\"},{\"label\":\"B\",\"text\":\"TCP\"},{\"label\":\"C\",\"text\":\"DNS\"},{\"label\":\"D\",\"text\":\"FTP\"}]");
        q5.setAnswer("A,C,D");
        q5.setAnalysis("TCP是传输层协议，HTTP/DNS/FTP都是应用层协议。");
        q5.setCreatedBy(1L);
        questionMapper.insert(q5);
    }

    private void insertExam() {
        Exam exam = new Exam();
        exam.setTitle("计算机网络基础知识测试");
        exam.setSubject("计算机网络");
        exam.setTotalScore(100);
        exam.setDuration(30);
        exam.setCreatedBy(1L);
        examMapper.insert(exam);

        ExamQuestion eq1 = new ExamQuestion();
        eq1.setExamId(exam.getId());
        eq1.setQuestionId(1L);
        eq1.setScore(30);
        eq1.setSortOrder(0);

        ExamQuestion eq2 = new ExamQuestion();
        eq2.setExamId(exam.getId());
        eq2.setQuestionId(2L);
        eq2.setScore(20);
        eq2.setSortOrder(1);

        ExamQuestion eq3 = new ExamQuestion();
        eq3.setExamId(exam.getId());
        eq3.setQuestionId(5L);
        eq3.setScore(50);
        eq3.setSortOrder(2);

        examQuestionMapper.batchInsert(Arrays.asList(eq1, eq2, eq3));
    }
}
