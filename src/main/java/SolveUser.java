public class SolveUser {
    private String userName,userContact;
    private UserStatus userStatus;
    public enum UserStatus{
        Available, Busy, Running
    }
    SolveUser(String name,UserStatus status,String contact){
        userName=name;
        userStatus=status;
        userContact=contact;
    }

    private void SetName(String nameChange){
        userName=nameChange;
    }

    @Override
    public String toString() {
        System.gc();
        StringBuilder userCell = new StringBuilder();
        userCell.append("User Name: ");
        userCell.append(userName);
        userCell.append("       Status: ");
        userCell.append(userStatus);
        userCell.append("     Available Processors(Cores): ");
        userCell.append(Runtime.getRuntime().availableProcessors());
        userCell.append("     Free Memory(Bytes): ");
        userCell.append(Runtime.getRuntime().freeMemory());
        userCell.append("     Contact: ");
        userCell.append(userContact);
        return userCell.toString();
    }
}

