package cz.vsb.fei.jat.repositoris;

import cz.vsb.fei.jat.entities.Child;
import jakarta.data.repository.Repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.io.Serializable;
import java.util.List;

//@ApplicationScoped
@Repository
public class ChildRepository implements Serializable {

    @PersistenceContext
    private EntityManager em;

    public Child findById(Long id) {
        return em.find(Child.class, id);
    }

    @Transactional
    public Child save(Child entity) {
        if (entity.getId() == null || entity.getId() == 0) {
            em.persist(entity);
            return entity;
        } else {
            return em.merge(entity);
        }
    }

    public List<Child> findAll() {
        return em.createQuery("select c from Child c", Child.class).getResultList();
    }

    @Transactional
    public void delete(Child entity) {
        em.remove(refresh(entity));

    }

    public Child refresh(Child tricycle) {
        return em.find(Child.class, tricycle.getId());
    }


}
