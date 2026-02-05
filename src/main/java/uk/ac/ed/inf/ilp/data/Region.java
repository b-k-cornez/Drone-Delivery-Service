package uk.ac.ed.inf.ilp.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class Region {

    @JsonProperty("name")
    private String name;
    @JsonProperty("vertices")
    private List<Position> vertices;




}