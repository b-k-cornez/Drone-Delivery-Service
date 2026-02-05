package uk.ac.ed.inf.ilp.data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class AngRequest {
    
    @JsonProperty("angle")
    public double angle;
    @JsonProperty("start")
    public Position start;
}
