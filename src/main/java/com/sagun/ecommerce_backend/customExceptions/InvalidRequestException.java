package com.sagun.ecommerce_backend.customExceptions;

public class InvalidRequestException extends RuntimeException{
    public InvalidRequestException(String message){
        super(message);
    }
    public InvalidRequestException(){
        super();
    }
}
