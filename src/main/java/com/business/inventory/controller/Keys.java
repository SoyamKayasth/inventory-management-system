package com.business.inventory.controller;
@org.springframework.stereotype.Component
public class Keys {
    public String next(){return java.util.UUID.randomUUID().toString();}
}
