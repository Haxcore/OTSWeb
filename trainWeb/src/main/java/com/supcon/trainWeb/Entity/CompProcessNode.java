package com.supcon.trainWeb.Entity;

import com.supcon.commonResource.Entity.CommTree;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="CompProcessNode")
public class CompProcessNode extends CommTree {

    public CompProcessNode() {
        super();
        setCompProcessList(new ArrayList<>());
    }

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "compProcessNode_id")
    private List<CompProcess> compProcessList;

    public List<CompProcess> getCompProcessList() {
        return compProcessList;
    }

    public void setCompProcessList(List<CompProcess> compProcessList) {
        this.compProcessList = compProcessList;
    }

    public boolean preDelValidCheck() {
        if (compProcessList.size() > 0) {
            return false;
        }
        return true;
    }
}
