
public class Contact {

    private int contactId;
    private String name;
    private String phone;
    private String relationship;

    public Contact(int contactId, String name, String phone, String relationship) {
        this.contactId = contactId;
        this.name = name;
        this.phone = phone;
        this.relationship = relationship;
    }

    public int getContactId() {
        return contactId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getRelationship() {
        return relationship;
    }
}
