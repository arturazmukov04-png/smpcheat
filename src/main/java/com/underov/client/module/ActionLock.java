package com.underov.client.module;

/** Один владелец слота/поворота за раз. */
public final class ActionLock {
    private Module owner;

    public boolean acquire(Module m) {
        if (owner != null && owner != m) return false;
        owner = m;
        return true;
    }

    public void release(Module m) {
        if (owner == m) owner = null;
    }

    public boolean isLocked() { return owner != null; }
}
