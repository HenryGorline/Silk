package com.mrusername.silkapi.module;

public class ModuleState {
    private boolean registered;
    private boolean enabled;

    public ModuleState(boolean registered){
        this.registered = registered;
        this.enabled = true;
    }
    public boolean isRegistered(){
        return this.registered;
    }
    public void setRegistered(boolean registered) {
        this.registered = registered;
    }
    public boolean isEnabled(){
        return this.enabled;
    }
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
