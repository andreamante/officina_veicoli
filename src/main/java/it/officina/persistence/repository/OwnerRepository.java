package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.officina.persistence.entity.Owner;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OwnerRepository implements PanacheRepository<Owner> {
}
