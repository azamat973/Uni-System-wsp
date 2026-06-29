package main.model.common;
import main.model.user.Employee;
import java.io.Serializable;
import java.util.Date;

/**
 * A formal request that an {@link Employee} submits and a higher-ranking
 * official (dean, rector) must sign. {@link #sign(String)} flips the
 * {@code isSigned} flag and records who signed it.
 */
public class Request implements Serializable {
    private Employee sender;
    private String description;
    private Date date;
    private boolean isSigned;
    private String signedBy;

    public Request() {}
    public Request(Employee sender, String description) {
        this.sender = sender; this.description = description; this.date = new Date(); this.isSigned = false;
    }

    public void sign(String signedBy) {
        this.isSigned = true; this.signedBy = signedBy; System.out.println("Request signed by " + signedBy);
    }

    public boolean isSigned() {
        return isSigned;
    }

    public Employee getSender() {
        return sender;
    }

    public String getDescription() {
        return description;
    }

    public String getSignedBy() {
        return signedBy;
    }

    @Override
    public String toString() {
        return sender.getName() + ": " + description + (isSigned ? " [Signed by " + signedBy + "]" : " [Not signed]");
    }

}
