package org.hibernate.bugs;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Parent {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.PERSIST)
    private List<Child> children = new ArrayList<>();

    @ManyToOne
    private Child lastChild;

    protected Parent() {
        // no-args constructor
    }

    public Parent(final String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Child> getChildren() {
        return children;
    }

    public Parent addChild(final String childName) {
        return addChild(new Child(childName).setParent(this));
    }

    public Parent addChild(final Child child) {
        children.add(child);
        lastChild = child;
        return this;
    }

    public Child getLastChild() {
        return lastChild;
    }

    @Override
    public String toString() {
        return "Parent{id=%d, name='%s', lastChild='%s'}".formatted(id, name, lastChild != null ? lastChild.getName() : "N/A");
    }
}
