package com.manuals.framework.entity;

public enum Action {
    READ,
    WRITE,
    MANAGE;

    public boolean covers(Action requested) {
        if (this == MANAGE) {
            return true;
        }
        return this == requested;
    }
}
