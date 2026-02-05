package uk.ac.ed.inf.ilp.data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Geometries {

    @JsonProperty("type")
    public String geometryType;
    @JsonProperty("coordinates")
    public List<?> coordinates;

    
}
