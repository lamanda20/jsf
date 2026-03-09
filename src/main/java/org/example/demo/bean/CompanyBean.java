package org.example.demo.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.component.UIData;
import jakarta.inject.Named;
import org.example.demo.dao.ProgrammerDAO;
import org.example.demo.model.Programmer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Managed Bean CDI qui fournit la collection de programmeurs.
 * Connecté à la base de données MySQL via JPA.
 */
@Named("company")
@SessionScoped
public class CompanyBean implements Serializable {

    private List<Programmer> programmers;
    private ProgrammerDAO programmerDAO;

    // Champs pour le formulaire d'ajout
    private String newFirstName;
    private String newLastName;
    private String newLevel;
    private String newLanguages;

    // Index de la ligne en cours d'édition (-1 = aucune)
    private int editIndex = -1;

    // Index de la ligne sélectionnée (-1 = aucune)
    private int selectedIndex = -1;

    // Binding avec le composant h:dataTable
    private transient UIData dataTable;

    @PostConstruct
    public void init() {
        programmerDAO = new ProgrammerDAO();

        // Si la base est vide, on insère les données de démo
        if (programmerDAO.count() == 0) {
            programmerDAO.save(new Programmer("Larry", "Ellison", "Junior",
                    List.of("SQL", "Prolog", "OCL", "Datalog")));
            programmerDAO.save(new Programmer("Larry", "Page", "Junior",
                    List.of("Java", "C++", "Python", "Go")));
            programmerDAO.save(new Programmer("Steve", "Balmer", "Intermediate",
                    List.of("Visual Basic", "VB.NET", "C#", "Visual C++", "Assembler")));
            programmerDAO.save(new Programmer("Sam", "Palmisano", "Intermediate",
                    List.of("REXX", "CLIST", "Java", "PL/I", "COBOL")));
            programmerDAO.save(new Programmer("Steve", "Jobs", "Intermediate",
                    List.of("Objective-C", "AppleScript", "Java", "Perl", "Tcl")));
        }

        // Charger les programmeurs depuis la base
        programmers = programmerDAO.findAll();
    }

    /**
     * Recharge la liste depuis la base de données.
     */
    private void reload() {
        programmers = programmerDAO.findAll();
    }

    /**
     * Ajoute un nouveau programmeur à la base.
     */
    public String addProgrammer() {
        List<String> langs = new ArrayList<>();
        if (newLanguages != null && !newLanguages.isBlank()) {
            for (String lang : newLanguages.split(",")) {
                langs.add(lang.trim());
            }
        }
        Programmer p = new Programmer(newFirstName, newLastName, newLevel, langs);
        programmerDAO.save(p);

        newFirstName = null;
        newLastName = null;
        newLevel = null;
        newLanguages = null;

        reload();
        return null;
    }

    /**
     * Sélectionne la ligne cliquée (affiche Modifier/Supprimer).
     */
    public String selectProgrammer() {
        selectedIndex = dataTable.getRowIndex();
        return null;
    }

    /**
     * Annule la sélection.
     */
    public String cancelSelect() {
        selectedIndex = -1;
        return null;
    }

    /**
     * Supprime le programmeur de la ligne cliquée de la base.
     */
    public String removeProgrammer() {
        int index = dataTable.getRowIndex();
        if (index >= 0 && index < programmers.size()) {
            Programmer p = programmers.get(index);
            programmerDAO.delete(p.getId());
            reload();
        }
        selectedIndex = -1;
        editIndex = -1;
        return null;
    }

    /**
     * Active le mode édition pour la ligne cliquée.
     */
    public String editProgrammer() {
        editIndex = dataTable.getRowIndex();
        selectedIndex = -1;
        return null;
    }

    /**
     * Sauvegarde les modifications dans la base.
     */
    public String saveProgrammer() {
        if (editIndex >= 0 && editIndex < programmers.size()) {
            Programmer p = programmers.get(editIndex);
            programmerDAO.update(p);
            reload();
        }
        editIndex = -1;
        return null;
    }

    /**
     * Annule l'édition en cours et recharge depuis la base.
     */
    public String cancelEdit() {
        editIndex = -1;
        reload();
        return null;
    }

    // --- Getters & Setters ---

    public UIData getDataTable() {
        return dataTable;
    }

    public void setDataTable(UIData dataTable) {
        this.dataTable = dataTable;
    }

    public int getEditIndex() {
        return editIndex;
    }

    public void setEditIndex(int editIndex) {
        this.editIndex = editIndex;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int selectedIndex) {
        this.selectedIndex = selectedIndex;
    }

    public List<Programmer> getProgrammers() {
        return programmers;
    }

    public void setProgrammers(List<Programmer> programmers) {
        this.programmers = programmers;
    }

    public String getNewFirstName() {
        return newFirstName;
    }

    public void setNewFirstName(String newFirstName) {
        this.newFirstName = newFirstName;
    }

    public String getNewLastName() {
        return newLastName;
    }

    public void setNewLastName(String newLastName) {
        this.newLastName = newLastName;
    }

    public String getNewLevel() {
        return newLevel;
    }

    public void setNewLevel(String newLevel) {
        this.newLevel = newLevel;
    }

    public String getNewLanguages() {
        return newLanguages;
    }

    public void setNewLanguages(String newLanguages) {
        this.newLanguages = newLanguages;
    }
}

