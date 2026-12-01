package by.bsuir.phonebook.oop;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Spring Data JPA репозиторий для сущности Contact. */
@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    List<Contact> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

    List<Contact> findByPhoneContainsOrderByNameAsc(String phoneFragment);

    List<Contact> findAllByOrderBySurnameAscNameAsc();
}
