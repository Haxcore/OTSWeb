package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class Type {
	@Id
	public String id;
	public String name;
}
