package com.agileproduit.agilprojet.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)

public class ProductBacklog {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, unique = true)
        private String name;

        private String description;

        private LocalDateTime createdAt;

        @PrePersist
        protected void onCreate() {
                this.createdAt = LocalDateTime.now();
        }



        @OneToMany(mappedBy = "productBacklog", cascade = CascadeType.ALL)
        private List<Epic> epics = new ArrayList<>();

        @OneToOne
        @JoinColumn(name = "project_id")
        private Project project;

}
