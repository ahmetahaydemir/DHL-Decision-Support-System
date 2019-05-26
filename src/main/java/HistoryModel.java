/**
 * @(#)HistoryModel.java
 *
 *
 * @ST
 * @version 1.00 2019/2/10
 */
import java.util.ArrayList;
import java.util.Date;

public class HistoryModel {

	ArrayList<Action> actionsList;

    public HistoryModel(ArrayList<Action> actionsList) {
    	this.actionsList = new ArrayList<Action>(actionsList);
    }

    public HistoryModel clone() {
    	return new HistoryModel(actionsList);
    }

    public String summarizeDay(Date day) {
    	String ret = "Date: " + tools.dcv(day) + "\n";
    	for(int i = 0; i<actionsList.size(); i++) {
    		if(tools.sameDay(day, actionsList.get(i).aDate)) ret += actionsList.get(i).str + "\n";
    	}
    	return ret;
    }
}