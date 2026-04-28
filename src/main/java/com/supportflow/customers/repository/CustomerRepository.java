package com.supportflow.customers.repository;

import com.supportflow.customers.entity.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByRucOrTaxId(String rucOrTaxId);

    @Query("""
            select distinct c
            from Customer c
            join Ticket t on t.customer = c
            where t.assignedTo.id = :agentId
            order by c.tradeName
            """)
    List<Customer> findDistinctByAssignedAgentId(Long agentId);

    @Query("""
            select count(t) > 0
            from Ticket t
            where t.customer.id = :customerId
              and t.assignedTo.id = :agentId
            """)
    boolean existsAssignedCustomerForAgent(Long customerId, Long agentId);
}
