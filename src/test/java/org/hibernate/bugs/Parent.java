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

    @ManyToOne
    private Child preferredChild;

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

    public Parent addChild(final String childName) {
        final Child child = System.currentTimeMillis() % 2 == 0 ? new Female(childName) : new Male(childName);
        return addChild(child.setParent(this));
    }

    public Parent addChild(final Child child) {
        children.add(child);
        lastChild = child;
        // the first child is usually the preferred one, but for this test
        // it just helps me to load the entities in the correct order to
        // trigger the issue
        if (preferredChild == null) {
            preferredChild = child;
        }
        return this;
    }

    @Override
    public String toString() {
        return "Parent{id=%d, name='%s', lastChild='%s', preferredChild='%s'}"
            .formatted(
                id,
                name,
                lastChild != null ? lastChild.getName() : "N/A",
                preferredChild != null ? preferredChild.getName() : "N/A"
            );
    }
}
