package org.hibernate.bugs;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Child {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)
    private Parent parent;

    private String name;

    public Child() {
        // no-args constructor
    }

    public Child(final String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public Parent getParent() {
        return parent;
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
