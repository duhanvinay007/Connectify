package com.connectify.connectify.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "profiles")
public class ProfileSearchDocument {

    @Id
    private UUID userId;
    private String fullName;
    private String headline;
    private String bio;
    private String location;
    private String company;
    private String skills;
}
