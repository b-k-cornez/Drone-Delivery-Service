package uk.ac.ed.inf.ilp.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Angle {

    @JsonProperty("ang")
    private double ang;
}
