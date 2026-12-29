package Persistencia;

import jakarta.enterprise.context.RequestScoped;
import Modelo.OrganizacionSocial;
import jakarta.persistence.TypedQuery;

import java.util.List;

@RequestScoped
public class OrganizacionSocialDaoImpl extends GenericDaoImpl<OrganizacionSocial> implements OrganizacionSocialDao {

    public OrganizacionSocialDaoImpl() { super(OrganizacionSocial.class); }

    @Override
    public List<OrganizacionSocial> findByBarrioId(Long barrioId) {
        String jpql = "SELECT o FROM OrganizacionSocial o WHERE o.barrio.id = :barrioId";
        TypedQuery<OrganizacionSocial> query = em.createQuery(jpql, OrganizacionSocial.class);
        query.setParameter("barrioId", barrioId);
        return query.getResultList();
    }

    @Override
    public List<OrganizacionSocial> findByName(String partialName) {
        String jpql = "SELECT o FROM OrganizacionSocial o WHERE LOWER(o.nombre) LIKE LOWER(CONCAT('%', :name, '%'))";
        TypedQuery<OrganizacionSocial> query = em.createQuery(jpql, OrganizacionSocial.class);
        query.setParameter("name", partialName);
        return query.getResultList();
    }

    @Override
    public List<OrganizacionSocial> findByAddress(String address) {
        String jpql = "SELECT o FROM OrganizacionSocial o WHERE LOWER(o.domicilio) LIKE LOWER(CONCAT('%', :address, '%'))";
        TypedQuery<OrganizacionSocial> query = em.createQuery(jpql, OrganizacionSocial.class);
        query.setParameter("address", address);
        return query.getResultList();
    }

    @Override
    public Long countOrganizations() {
        String jpql = "SELECT COUNT(o) FROM OrganizacionSocial o";
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        return query.getSingleResult();
    }

}

