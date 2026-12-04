package unisync;

import java.time.LocalDate;

public class Workshop extends Event {

    private String facilitatorName;
    private double facilitatorFee;
    private double materialCostPerPerson;

    public Workshop(String eventId, String name, LocalDate date, int capacity, 
                    Club organizingClub, Venue venue, Budget budget,
                    String facilitatorName, double facilitatorFee, double materialCostPerPerson) {
        
        super(eventId, name, date, capacity, organizingClub, venue, budget);
        
        this.facilitatorName = facilitatorName;
        this.facilitatorFee = validateNotNegative(facilitatorFee, "Facilitator fee");
        this.materialCostPerPerson = validateNotNegative(materialCostPerPerson, "Material cost per person");
    }

    private static double validateNotNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return value;
    }

    // Getters and Setters
     public String getFacilitatorName() {
        return facilitatorName;
    }

    public void setFacilitatorName(String facilitatorName) {
        this.facilitatorName = facilitatorName;
    }

    public double getFacilitatorFee() {
        return facilitatorFee;
    }

    public void setFacilitatorFee(double facilitatorFee) {
        this.facilitatorFee = validateNotNegative(facilitatorFee, "Facilitator fee");
    }

    public double getMaterialCostPerPerson() {
        return materialCostPerPerson;
    }

    public void setMaterialCostPerPerson(double materialCostPerPerson) {
        this.materialCostPerPerson = validateNotNegative(materialCostPerPerson, "Material cost per person");
    }



    @Override 
    public double calculateCost() {
        return facilitatorFee + (materialCostPerPerson * getRegisteredCount());
    }

}
