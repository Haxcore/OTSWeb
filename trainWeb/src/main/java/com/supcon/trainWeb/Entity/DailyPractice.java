package com.supcon.trainWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * 每日一题练习
 * @author lijiaxin
 * @date 2024年4月17日
 */
@Entity
@Table
public class DailyPractice extends Practice {
    public DailyPractice() {
        super();
        questionSet = new HashSet<>();
        setPracticeTime(new Date());
    }

    // 每日一题题目，Set集合便于扩展
    @ManyToMany(fetch = FetchType.LAZY)
    private Set<Question> questionSet;

    // 题目日期
    @Column
    private Date practiceTime;

    public Set<Question> getQuestionSet() {
        return questionSet;
    }

    public void setQuestionSet(Set<Question> questionSet) {
        this.questionSet = questionSet;
    }

    public Date getPracticeTime() {
        return practiceTime;
    }

    public void setPracticeTime(Date practiceTime) {
        this.practiceTime = practiceTime;
    }

}
