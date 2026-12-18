package edu.sst.volunteershifthub.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.HashMap;

@Entity
public class VolunteerShift {
    private String shiftTitle;
    private HashMap<String, String> description;

    @Id
    private Integer id;
}
