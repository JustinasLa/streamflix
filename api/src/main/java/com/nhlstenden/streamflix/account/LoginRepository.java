package com.nhlstenden.streamflix.account;

public interface LoginRepository
{
    LoginAccount findLoginAccount(String email);

    void recordSuccessfulLogin(int accountId);

    String recordFailedLogin(int accountId);
}
