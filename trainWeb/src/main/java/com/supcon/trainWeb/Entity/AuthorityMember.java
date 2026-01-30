package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table
public class AuthorityMember extends MemberBasic {

    @Override
    @Transient
    public MemberBasic getCopy() {
        AuthorityMember member = new AuthorityMember();
        member.copyBasic(this);

        return member;
    }
}
