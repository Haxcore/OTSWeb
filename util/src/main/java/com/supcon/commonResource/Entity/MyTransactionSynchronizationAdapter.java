package com.supcon.commonResource.Entity;

import org.springframework.transaction.support.TransactionSynchronizationAdapter;

public class MyTransactionSynchronizationAdapter extends TransactionSynchronizationAdapter{
	public MyTransactionSynchronizationAdapter(String strkey, String strError)
	{
		this.key = strkey;
		this.error = strError;
	}
	public String key;
	public String error;
}

