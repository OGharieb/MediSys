package medisys.model.enums;

public enum Priority {
    NORMAL(1),
    HIGH(2),
    URGENT(3);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}