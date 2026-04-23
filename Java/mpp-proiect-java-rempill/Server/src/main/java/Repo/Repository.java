package Repo;

import Domain.Entity;

import java.util.List;

public interface Repository<ET extends Entity<IDT>, IDT> {
    List<ET> findAll();
    ET findById(IDT id);
    boolean save(ET entity);
    ET delete(IDT id);
    boolean update(ET entity);
}