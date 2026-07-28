package Helper;

import java.util.ArrayList;

public class Status {
    int Statuscode = 200;
    ArrayList<String> Messages = new ArrayList<>();

    public Status(int Statuscode, String Message) {
        this.Statuscode = Statuscode;
        this.Messages.add(Message);
    }

    public Status(){
        this.Messages = new ArrayList<>();
    }

    public void addErrorMessage(String message) {
        Messages.add(message);
    }

    public void clearErrorMessages() {
        Messages.clear();
    }

    public void setStatuscode(int statuscode) {
        this.Statuscode = statuscode;
    }

    public ArrayList<String> getErrorMessages() {
        return Messages;
    }

    public int getStatuscode() {
        return Statuscode;
    }

    public void clear() {
        Messages.clear();
        Statuscode = 200;
    }
}
