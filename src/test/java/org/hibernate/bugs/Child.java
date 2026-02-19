package org.hibernate.bugs;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.ManyToOne;

@Entity
@Inheritance
public abstract class Child {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)
    private Parent parent;

    private String name;

    protected Child() {
        // no-args constructor
    }

    public Child(final String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    protected Child setParent(final Parent parent) {
        this.parent = parent;
        return this;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Child{id=%d, name='%s'}".formatted(id, name);
    }
}
