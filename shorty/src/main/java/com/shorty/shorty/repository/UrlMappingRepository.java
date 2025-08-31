package com.shorty.shorty.repository;
import com.shorty.shorty.models.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the UrlMapping entity.
 * Provides CRUD operations and custom finders for accessing URL mapping data.
 */
@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

	/**
	 * Finds a UrlMapping entity by its unique short key.
	 * Spring Data JPA automatically implements this method based on its name.
	 *
	 * @param shortKey The short key to search for.
	 * @return An Optional containing the found UrlMapping, or an empty Optional if not found.
	 */
	Optional<UrlMapping> findByShortKey(String shortKey);
}

