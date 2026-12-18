package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;

import java.util.HashSet;

@Entity
public class OrganizerProfile {

    @Column(nullable = false)
    private String organisationName;

    @Column(nullable = false, unique = true)
    private String contactEmail;

    @Column(nullable = false)
    private String mission;

    @Id
    @GeneratedValue
    private Integer id;

    @ElementCollection
    private HashSet<String> causes = new HashSet<>();

    public OrganizerProfile() {

    }

    public HashSet<String> getCauses() {
        return causes;
    }

    public void setCauses(HashSet<String> causes) {
        this.causes = causes;
    }

    public void setOrganisationName(String organisationName) {
        this.organisationName = organisationName;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOrganisationName() {
        return organisationName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getMission() {
        return mission;
    }

    public Integer getId() {
        return id;
    }
}
