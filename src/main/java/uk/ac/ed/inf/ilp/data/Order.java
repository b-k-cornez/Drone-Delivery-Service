package uk.ac.ed.inf.ilp.data;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter

public class Order {
    @JsonProperty("orderNo")
    public String orderNo;
    @JsonProperty("orderDate")
    public LocalDate orderDate;
    @JsonProperty("orderStatus")
    public String orderStatus;
    @JsonProperty("orderValidationCode")
    public String orderValidationCode;
    @JsonProperty("priceTotalInPence")
    public int priceTotalInPence;
    @JsonProperty("pizzasInOrder")
    public List<OrderContent> pizzasInOrder;
    @JsonProperty("creditCardInformation")
    public CreditCardInformation creditCardInformation;
}
