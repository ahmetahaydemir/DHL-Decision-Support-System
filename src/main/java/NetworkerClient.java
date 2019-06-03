/**
 * @(#)NetworkerClient.java
 *
 *
 * @ST
 * @version 1.00 2019/5/19
 */
import sun.nio.ch.Net;

import java.net.ServerSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class NetworkerClient {

    int port;
    ServerSocket ss;
    final int TIMEOUT = 5000;
    String workingDir;
    ArrayList<String> openIPs;
    String selfIP;

    public NetworkerClient(String workingDir) {
        this(workingDir, 2905);
    }

    public NetworkerClient(String workingDir, int port) {
        this.workingDir = workingDir;
        this.port = port;
        try {
            selfIP = InetAddress.getLocalHost().getHostAddress();
            startWorking();
        } catch (UnknownHostException e) {
            //the computer isn't connected to a network, initiate testing method:
            System.out.println("Will wait for network...");
            Thread th = new Thread(() -> waitForNetwork());
            th.start();
        }
    }

    public void waitForNetwork() {
        //this should be called on a separate thread
        try {
            Thread.sleep(TIMEOUT);
            selfIP = InetAddress.getLocalHost().getHostAddress();
            startWorking();
        } catch (UnknownHostException e) {
            waitForNetwork();
        } catch (InterruptedException e) {
            //program is closed, do nothing
        }
    }

    public void startWorking() {
        try {
            //open up the port to accept ftp requests:
            ss = new ServerSocket(port);
            //get the available ip's in the network:
            openIPs = searchForActiveHosts(selfIP);
            //try to connect with each one
        } catch(Exception e) {
        }

    }

    public ArrayList<String> searchForActiveHosts(String subnet) {
        ArrayList<String> ret = new ArrayList<String>();
        //determine the localhost ip:
        int local = getLocalSubnet();
        ArrayList<Callable<Boolean>> calls = new ArrayList<Callable<Boolean>>();
        for(int i = 1; i < 255; i++){
            if(i == local) continue;
            String host = subnet + "." + i;
            calls.add(new pingHostCallable(host, TIMEOUT));
        }
        try {
            ExecutorService exec = Executors.newFixedThreadPool(255);
            List<Future<Boolean>> futs = exec.invokeAll(calls);
            int curr = 1;
            for(int i = 0; i<futs.size(); i++) {
                if(futs.get(i).get()) {
                    ret.add(subnet + "." + curr);
                }
                curr++;
                if(curr == local) curr++;
            }
            exec.shutdownNow();
        } catch(Exception e) {
            LG.writeToConsole("Error while searching for hosts, " + e.toString());
            e.printStackTrace();
        }
        return ret;
    }

    public int getLocalSubnet() {
        String hostIP = getLocalHostIP();
        if(hostIP.compareTo("") == 0) return -1;
        return Integer.parseInt(hostIP.substring(hostIP.lastIndexOf(".")+1));
    }

    public String getLocalHostIP() {
        String ret = "";
        try {
            ret = InetAddress.getLocalHost().toString();
            ret = ret.substring(ret.indexOf("/")+1);
        } catch(Exception e) {
            LG.writeToConsole("Error while determining local host's ip, " + e.toString());
            e.printStackTrace();
        }
        return ret;
    }

    private class pingHostCallable implements Callable<Boolean> {

        private String host;
        private int tout;

        public pingHostCallable(String host, int tout) {
            this.host = host;
            this.tout = tout;
        }

        public Boolean call() {
            try {
                return InetAddress.getByName(host).isReachable(tout);
            } catch(Exception e) {
                return false;
            }
        }
    }
}