package com.sagun.ecommerce_backend.customExceptions;

public class ProductDoesNotExist extends  RuntimeException{

    public ProductDoesNotExist(String message){
        super(message);
    }

    public  ProductDoesNotExist(){
        super();
    }

}
