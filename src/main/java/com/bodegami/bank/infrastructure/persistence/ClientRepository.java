package com.bodegami.bank.infrastructure.persistence;

import com.bodegami.bank.infrastructure.persistence.dto.ClientModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<ClientModel, Long> {}
