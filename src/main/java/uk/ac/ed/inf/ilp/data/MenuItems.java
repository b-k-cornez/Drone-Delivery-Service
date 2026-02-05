package uk.ac.ed.inf.ilp.data;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class MenuItems {

    @JsonProperty("name")
    private String itemName;
    @JsonProperty("priceInPence")
    private int price;
}
