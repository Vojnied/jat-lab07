package cz.vsb.fei.jat.repositoris;

import cz.vsb.fei.jat.entities.Tricycle;
import jakarta.data.repository.Repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.io.Serializable;
import java.util.List;

//@ApplicationScoped
@Repository
public class TricycleRepository implements Serializable {

    @PersistenceContext
    private EntityManager em;

    public Tricycle findById(Long id) {
        return em.find(Tricycle.class, id);
    }

    @Transactional
    public Tricycle save(Tricycle entity) {
        if (entity.getId() == null || entity.getId() == 0) {
            em.persist(entity);
            return entity;
        } else {
            return em.merge(entity);
        }
    }

    public List<Tricycle> findAll() {
        return em.createQuery("select t from Tricycle t", Tricycle.class).getResultList();
    }

    @Transactional
    public void delete(Tricycle entity) {
        em.remove(refresh(entity));

    }

    public Tricycle refresh(Tricycle tricycle) {
        return em.find(Tricycle.class, tricycle.getId());
    }


}
