package org.example.demo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle représentant un programmeur.
 */
public class Programmer implements Serializable {

    private Long id;
    private String firstName;
    private String lastName;
    private String level;
    private List<String> languages;

    public Programmer() {
    }

    public Programmer(String firstName, String lastName, String level, List<String> languages) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.level = level;
        this.languages = languages;
    }

    // --- Getters & Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    /**
     * Retourne la liste des langages sous forme de chaîne séparée par des virgules.
     * Utilisé par le dataTable via #{programmer.languageList}.
     */
    public String getLanguageList() {
        if (languages == null || languages.isEmpty()) {
            return "";
        }
        return String.join(", ", languages);
    }

    /**
     * Permet à JSF de mettre à jour les langages depuis une chaîne séparée par des virgules.
     */
    public void setLanguageList(String languageList) {
        if (languageList == null || languageList.isBlank()) {
            this.languages = new ArrayList<>();
        } else {
            this.languages = new ArrayList<>();
            for (String lang : languageList.split(",")) {
                this.languages.add(lang.trim());
            }
        }
    }
}

