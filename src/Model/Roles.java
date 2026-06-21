package Model;

public enum Roles {

    ADMIN("Administrator"),

    USER("User");

    private final String description;

    Roles(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

}
