package org.hibernate.bugs;

import jakarta.persistence.Entity;

@Entity
public class Male extends Child {

    public Male() {
        // no-args constructor
    }

    public Male(String name) {
        super(name);
    }

    @Override
    public String toString() {
        return "Male{id=%d, name='%s'}".formatted(getId(), getName());
    }
}
