package org.example.demoapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "storage_object")
public class StorageObjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "dimensions", length = 100)
    private String dimensions;

    protected StorageObjectEntity() {
    }

    public StorageObjectEntity(String name, String dimensions) {
        this.name = name;
        this.dimensions = dimensions;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public int calculateCubicMetre() {
        if (dimensions == null || dimensions.isBlank()) {
            return 0;
        }
        String[] parts = dimensions.split(",");
        if (parts.length != 3) {
            return 0;
        }
        try {
            return Integer.parseInt(parts[0].trim())
                    * Integer.parseInt(parts[1].trim())
                    * Integer.parseInt(parts[2].trim()); //width,height,depth
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
