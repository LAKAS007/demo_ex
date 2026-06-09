package com.store.model;

public class Ref {
    private final int id;
    private final String name;

    public Ref(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override public String toString() { return name; }

    @Override public boolean equals(Object o) {
        return o instanceof Ref r && r.id == this.id;
    }
    @Override public int hashCode() { return Integer.hashCode(id); }
}
