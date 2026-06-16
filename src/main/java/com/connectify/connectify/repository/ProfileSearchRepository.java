package com.connectify.connectify.repository;

import com.connectify.connectify.entity.ProfileSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;
import java.util.UUID;

public interface ProfileSearchRepository extends ElasticsearchRepository<ProfileSearchDocument, UUID> {
    List<ProfileSearchDocument> findByFullNameContainingOrHeadlineContainingOrSkillsContaining(String fullName, String headline, String skills);
}
