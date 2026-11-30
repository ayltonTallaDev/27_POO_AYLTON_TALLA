package aylton.talla.pachas.farmasystem.model;

public record CatalogOption(int id, String name) {

    @Override
    public String toString() {
        return name;
    }
}
