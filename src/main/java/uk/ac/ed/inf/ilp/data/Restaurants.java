package uk.ac.ed.inf.ilp.data;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Restaurants {

    @JsonProperty("name")
    public String name;
    @JsonProperty("location")
    public Position location;
    @JsonProperty("openingDays")
    public List<String> openingDays;
    @JsonProperty("menu")
    public List<MenuItems> menu;


}
