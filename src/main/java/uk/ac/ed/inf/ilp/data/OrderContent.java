package uk.ac.ed.inf.ilp.data;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class OrderContent {

    @JsonProperty("name")
    private String name;
    @JsonProperty("priceInPence")
    private int priceInPence;

}
