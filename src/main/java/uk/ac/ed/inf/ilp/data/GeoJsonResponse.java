package uk.ac.ed.inf.ilp.data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class GeoJsonResponse {

    @JsonProperty("type")
    public String type;
    @JsonProperty("geometries")
    public List<Geometries> geometries;

}
