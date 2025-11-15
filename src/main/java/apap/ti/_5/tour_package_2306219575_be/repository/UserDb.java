package apap.ti._5.tour_package_2306219575_be.repository;

import apap.ti._5.tour_package_2306219575_be.model.EndUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository untuk EndUser dan semua subclass-nya
 */
@Repository
public interface UserDb extends JpaRepository<EndUser, UUID> {

    /**
     * Find user by username
     */
    EndUser findByUsername(String username);

    List<EndUser> findByNameContainingIgnoreCase(String name);

    /**
     * Find user by email
     */
    Optional<EndUser> findByEmail(String email);

    /**
     * Find user by username and not deleted
     */
    @Query("SELECT u FROM EndUser u WHERE u.username = :username AND u.isDeleted = false")
    Optional<EndUser> findByUsernameNotDeleted(@Param("username") String username);

    /**
     * Find user by email and not deleted
     */
    @Query("SELECT u FROM EndUser u WHERE u.email = :email AND u.isDeleted = false")
    Optional<EndUser> findByEmailNotDeleted(@Param("email") String email);

    /**
     * Find user by ID and not deleted
     */
    @Query("SELECT u FROM EndUser u WHERE u.id = :id AND u.isDeleted = false")
    Optional<EndUser> findByIdNotDeleted(@Param("id") UUID id);

    /**
     * Find all users that are not deleted
     */
    @Query("SELECT u FROM EndUser u WHERE u.isDeleted = false")
    List<EndUser> findAllNotDeleted();

    /**
     * Find all users by role (using discriminator)
     */
    @Query("SELECT u FROM EndUser u WHERE TYPE(u) = :userType AND u.isDeleted = false")
    <T extends EndUser> List<T> findAllByUserType(@Param("userType") Class<T> userType);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Check if username exists and not deleted
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM EndUser u WHERE u.username = :username AND u.isDeleted = false")
    boolean existsByUsernameNotDeleted(@Param("username") String username);

    /**
     * Check if email exists and not deleted
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM EndUser u WHERE u.email = :email AND u.isDeleted = false")
    boolean existsByEmailNotDeleted(@Param("email") String email);

    /**
     * Count all users by type
     */
    @Query("SELECT COUNT(u) FROM EndUser u WHERE TYPE(u) = :userType AND u.isDeleted = false")
    <T extends EndUser> Long countByUserType(@Param("userType") Class<T> userType);

    /**
     * Find all users by name containing (search)
     */
    @Query("SELECT u FROM EndUser u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%')) AND u.isDeleted = false")
    List<EndUser> findByNameContainingIgnoreCaseNotDeleted(@Param("name") String name);

    /**
     * Find all verified users of specific type
     */
    @Query("SELECT u FROM EndUser u WHERE TYPE(u) = :userType AND u.isDeleted = false")
    <T extends EndUser> List<T> findAllVerifiedByUserType(@Param("userType") Class<T> userType);
}
