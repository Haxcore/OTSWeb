package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * 闯关答题
 * @author lijiaxin
 * @date 2024年4月18日
 */
@Entity
@Table
public class ChallengePractice extends Practice {

    public ChallengePractice() {
        super();
        challengeInfoList = new ArrayList<ChallengeInfo>();
    }

    // 闯关答题信息
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name="challengePractice_id")
	@OrderColumn(name="challengeInfo_index")
    private List<ChallengeInfo> challengeInfoList;

    public List<ChallengeInfo> getChallengeInfoList() {
        return challengeInfoList;
    }

    public void setChallengeInfoList(List<ChallengeInfo> challengeInfoList) {
        this.challengeInfoList = challengeInfoList;
    }
    
}
