package org.hibernate.bugs;

import jakarta.persistence.Entity;

@Entity
public class Female extends Child {

    public Female() {
        // no-args constructor
    }

    public Female(String name) {
        super(name);
    }

    @Override
    public String toString() {
        return "Male{id=%d, name='%s'}".formatted(getId(), getName());
    }
}
