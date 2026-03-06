package com.josetin.bankingproject.exception;

public class DuplicateAccountException extends RuntimeException{

    public DuplicateAccountException(String message){
        super(message);
    }
}
