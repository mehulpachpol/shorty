package com.shorty.shorty.models;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "url_mappings")
public class UrlMapping {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // Unique identifier for the mapping

	@Lob // Specifies that this should be stored as a Large Object, allowing for very long URLs
	@Column(nullable = false)
	private String longUrl;

	@Column(unique = true)
	private String shortKey;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@OneToMany(mappedBy = "urlMapping", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ClickEvent> clickEvents = new ArrayList<>();

	// This method is called before the entity is first saved to the database.
	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getLongUrl() {
		return longUrl;
	}

	public void setLongUrl(String longUrl) {
		this.longUrl = longUrl;
	}

	public String getShortKey() {
		return shortKey;
	}

	public void setShortKey(String shortKey) {
		this.shortKey = shortKey;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public List<ClickEvent> getClickEvents() {
		return clickEvents;
	}

	public void setClickEvents(List<ClickEvent> clickEvents) {
		this.clickEvents = clickEvents;
	}
}

