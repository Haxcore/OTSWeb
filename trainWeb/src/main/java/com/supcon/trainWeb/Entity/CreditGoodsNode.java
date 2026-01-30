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
@Table(name="CreditGoodsNode")
public class CreditGoodsNode extends CommTree {

    public CreditGoodsNode() {
        super();
        setCreditGoodsList(new ArrayList<>());
    }

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "creditGoodsNode_id")
    private List<CreditGoods> creditGoodsList;

    public List<CreditGoods> getCreditGoodsList() {
        return creditGoodsList;
    }

    public void setCreditGoodsList(List<CreditGoods> creditGoodsList) {
        this.creditGoodsList = creditGoodsList;
    }

    public boolean preDelValidCheck() {
        if (creditGoodsList.size() > 0) {
            return false;
        }
        return true;
    }
}
