package com.dp;
 // Make sure to create one and only one object
public class Singleton {
    
    private static Singleton instance;

    public static Singleton getInstance() {
        if (instance == null) instance = new Singleton();
        return instance;
    }
    // Private constructor pevents object creation from outside the class
    private Singleton() { 
        System.out.println("Singleton object created");
    }
}
