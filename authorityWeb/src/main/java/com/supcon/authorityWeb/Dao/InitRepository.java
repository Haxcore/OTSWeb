package com.supcon.authorityWeb.Dao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;
import java.io.Serializable;

/**
 * @param <T>  Entity
 * @param <ID> ID
 * Created by lean on 2017/9/18.
 */
@NoRepositoryBean
public interface InitRepository<T,ID extends Serializable>
        extends JpaRepository<T,ID>,JpaSpecificationExecutor<T> {
}