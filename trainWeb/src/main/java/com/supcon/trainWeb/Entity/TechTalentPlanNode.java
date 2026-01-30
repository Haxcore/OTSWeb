package com.supcon.trainWeb.Entity;

import com.supcon.commonResource.Entity.CommTree;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table
public class TechTalentPlanNode extends CommTree {

    public TechTalentPlanNode() {
        super();
        setTechTalentPlanList(new ArrayList<>());
    }

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "TechTalentPlanNode_id")
    private List<TechTalentPlan> techTalentPlanList;

    public List<TechTalentPlan> getTechTalentPlanList() {
        return techTalentPlanList;
    }

    public void setTechTalentPlanList(List<TechTalentPlan> techTalentPlanList) {
        this.techTalentPlanList = techTalentPlanList;
    }

    public boolean preDelValidCheck() {
        if (techTalentPlanList.size() > 0) {
            return false;
        }
        return true;
    }

}
