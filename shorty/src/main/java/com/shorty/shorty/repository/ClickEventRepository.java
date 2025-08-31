package com.shorty.shorty.repository;

import com.shorty.shorty.models.ClickEvent;
import com.shorty.shorty.models.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

	/**
	 * Counts the number of click events for a given UrlMapping.
	 * This is a derived query method; Spring Data JPA implements it automatically.
	 *
	 * @param urlMapping The UrlMapping entity to count clicks for.
	 * @return The total number of clicks.
	 */
	long countByUrlMapping(UrlMapping urlMapping);

}
