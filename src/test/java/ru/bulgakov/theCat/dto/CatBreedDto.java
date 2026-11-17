package ru.bulgakov.theCat.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CatBreedDto {
    private String id;
    private String name;
    private String speciesId;
    private String lifeSpan;
    private String temperament;
    private String origin;
    private String countryCode;
    private String description;
    private String bredFor;
    private String perfectFor;
    private String breedGroup;
    private String history;
    private String altNames;
    private String wikipediaUrl;
    private String referenceImageId;

    private List<VenomCode> venomCodes;
    private Image image;

    private Boolean indoor;
    private Boolean lap;

    private Integer adaptability;
    private Integer affectionLevel;
    private Integer childFriendly;
    private Integer catFriendly;
    private Integer dogFriendly;
    private Integer energyLevel;
    private Integer grooming;
    private Integer healthIssues;
    private Integer intelligence;
    private Integer sheddingLevel;
    private Integer socialNeeds;
    private Integer strangerFriendly;
    private Integer vocalisation;

    private Boolean experimental;
    private Boolean hairless;
    private Boolean natural;
    private Boolean rare;
    private Boolean rex;
    private Boolean suppressedTail;
    private Boolean shortLegs;
    private Boolean hypoallergenic;

    private String cfaUrl;
    private String vetstreetUrl;
    private String vcahospitalsUrl;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VenomCode {

        private String code;
        private String name;

        @JsonProperty("is_primary")
        private Boolean primary;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Image {
        private String id;
        private String url;
        private Integer width;
        private Integer height;
    }
}
