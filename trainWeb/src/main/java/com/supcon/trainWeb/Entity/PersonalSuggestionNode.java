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
@Table
public class PersonalSuggestionNode extends CommTree {

    public PersonalSuggestionNode() {
        super();
        setPersonalSuggestionList(new ArrayList<>());
    }

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "PersonalSuggestionNode_id")
    private List<PersonalSuggestion> personalSuggestionList;

    public List<PersonalSuggestion> getPersonalSuggestionList() {
        return personalSuggestionList;
    }

    public void setPersonalSuggestionList(List<PersonalSuggestion> personalSuggestionList) {
        this.personalSuggestionList = personalSuggestionList;
    }

    public boolean preDelValidCheck() {
        if (personalSuggestionList.size() > 0) {
            return false;
        }
        return true;
    }

}
