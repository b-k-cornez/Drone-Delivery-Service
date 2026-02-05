package uk.ac.ed.inf.ilp.data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Areas {

    @JsonProperty("name")
    private String name;
    @JsonProperty("vertices")
    private List<Position> vertices;

}
