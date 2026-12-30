package org.lld.state;

public class OutOfServiceState implements ATMState{
    @Override
    public ATMState getState() {
        return this;
    }
}
