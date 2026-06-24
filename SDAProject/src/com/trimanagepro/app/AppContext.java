package com.trimanagepro.app;



public class AppContext {

    // Global access to Category Repository
   

    public static SystemController system() {
        return Main.systemController;
    }
}
