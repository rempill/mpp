package Domain;

import java.io.Serializable;

public abstract class Entity<T> implements Serializable {
    private T id;

    public Entity(T id) {
        this.id = id;
    }

    public Entity() {
        this.id = null;
    }

    public T getId() {
        return id;
    }

    public void setId(T id) {
        this.id = id;
    }
}
