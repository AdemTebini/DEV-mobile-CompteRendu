package com.example.spotytn;

// Un lieu à découvrir en Tunisie (une ligne de la table PLACES)
public class Place {

    private int id;
    private String name;
    private String category;
    private String region;
    private String description;
    private boolean favorite;
    private String image;   // nom du fichier photo (stockage interne), ou null

    public Place(int id, String name, String category, String region,
                 String description, boolean favorite, String image) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.region = region;
        this.description = description;
        this.favorite = favorite;
        this.image = image;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getRegion() {
        return region;
    }

    public String getDescription() {
        return description;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public String getImage() {
        return image;
    }

    // Texte simple du lieu (utile pour les tests / logs)
    @Override
    public String toString() {
        String star = favorite ? "★ " : "";
        return star + name + "  (" + category + " - " + region + ")";
    }
}
