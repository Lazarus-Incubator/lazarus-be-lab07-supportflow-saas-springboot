package com.supportflow.environments.repository;

import com.supportflow.environments.entity.CustomerEnvironment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerEnvironmentRepository extends JpaRepository<CustomerEnvironment, Long> {

    List<CustomerEnvironment> findByCustomerIdOrderByNameAsc(Long customerId);

    @Query("""
            select ce
            from CustomerEnvironment ce
            order by ce.customer.tradeName, ce.name
            """)
    List<CustomerEnvironment> findAllOrdered();
}
