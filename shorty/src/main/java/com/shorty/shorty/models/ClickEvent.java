package com.shorty.shorty.models;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "click_events")
public class ClickEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// This creates a "many-to-one" relationship.
	// Many click events can belong to one UrlMapping.
	// The 'url_mapping_id' column will be created in this table
	// to link back to the url_mappings table.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "url_mapping_id", nullable = false)
	private UrlMapping urlMapping;

	@Column(name = "click_timestamp", nullable = false)
	private LocalDateTime clickTimestamp;

	// Constructors
	public ClickEvent() {
	}

	// Getters and Setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public UrlMapping getUrlMapping() {
		return urlMapping;
	}

	public void setUrlMapping(UrlMapping urlMapping) {
		this.urlMapping = urlMapping;
	}

	public LocalDateTime getClickTimestamp() {
		return clickTimestamp;
	}

	public void setClickTimestamp(LocalDateTime clickTimestamp) {
		this.clickTimestamp = clickTimestamp;
	}
}

