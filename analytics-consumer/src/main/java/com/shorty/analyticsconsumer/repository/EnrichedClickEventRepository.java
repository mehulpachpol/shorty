package com.shorty.analyticsconsumer.repository;

import com.shorty.analyticsconsumer.model.EnrichedClickEvent;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrichedClickEventRepository extends ElasticsearchRepository<EnrichedClickEvent, String> {
}