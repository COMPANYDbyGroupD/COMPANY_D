package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.LecturerInCharge;
import com.companyd.studentfeedback.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/** Data access for staff users. */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by login name.
     *
     * @param username lower-case login name
     * @return the user if present
     */
    Optional<User> findByUsername(String username);

    /**
     * Whether a login name is taken.
     *
     * @param username lower-case login name
     * @return true if it exists
     */
    boolean existsByUsername(String username);

    /**
     * All lecturers in charge, by name.
     *
     * @return lecturers
     */
    @Query("select l from LecturerInCharge l order by l.fullName")
    List<LecturerInCharge> findAllLecturers();

    /**
     * One lecturer by ID.
     *
     * @param id lecturer ID
     * @return the lecturer if present
     */
    @Query("select l from LecturerInCharge l where l.id = ?1")
    Optional<LecturerInCharge> findLecturerById(Long id);
}
